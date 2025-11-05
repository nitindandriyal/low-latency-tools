package com.common.tools;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

public final class SpscSafeQueue<E> {
    private static final VarHandle HEAD_HANDLE;
    private static final VarHandle TAIL_HANDLE;
    private static final VarHandle ARRAY_HANDLE;

    static {
        try {
            var lookup = MethodHandles.lookup();
            HEAD_HANDLE = lookup.findVarHandle(SpscSafeQueue.class, "head", long.class);
            TAIL_HANDLE = lookup.findVarHandle(SpscSafeQueue.class, "tail", long.class);
            ARRAY_HANDLE = MethodHandles.arrayElementVarHandle(Object[].class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private final int capacity;
    private final int mask;
    private final E[] buffer;

    // Cache-line padded
    private long p0, p1, p2, p3, p4, p5, p6, p7;
    private volatile long head = 0;  // Consumer
    private long p8, p9, p10, p11, p12, p13, p14, p15;
    private volatile long tail = 0;  // Producer
    private long p16, p17, p18, p19, p20, p21, p22, p23;

    @SuppressWarnings("unchecked")
    public SpscSafeQueue(int capacity) {
        if (Integer.bitCount(capacity) != 1) {
            throw new IllegalArgumentException("Capacity must be power of 2");
        }
        this.capacity = capacity;
        this.mask = capacity - 1;
        this.buffer = (E[]) new Object[capacity];
    }

    /**
     * Producer: offer item
     * @return true if success, false if full (no overwrite)
     */
    public boolean offer(E item) {
        if (item == null) throw new NullPointerException();

        final long currentTail = (long) TAIL_HANDLE.getVolatile(this);
        final long currentHead = (long) HEAD_HANDLE.getVolatile(this);
        final long nextTail = currentTail + 1;

        // **Critical: check BEFORE writing**
        if (nextTail - currentHead > capacity) {
            return false; // full — DO NOT OVERWRITE
        }

        final int index = (int) (currentTail & mask);

        // **Write data BEFORE updating tail** with release semantics
        ARRAY_HANDLE.setRelease(buffer, index, item);

        // **Ordered store: makes write visible after this**
        TAIL_HANDLE.setRelease(this, nextTail);

        return true;
    }

    /**
     * Consumer: poll item
     * @return item or null if empty
     */
    public E poll() {
        final long currentHead = (long) HEAD_HANDLE.getVolatile(this);
        final long currentTail = (long) TAIL_HANDLE.getVolatile(this);

        if (currentHead >= currentTail) {
            return null; // empty
        }

        final int index = (int) (currentHead & mask);

        // **Read with acquire semantics**
        @SuppressWarnings("unchecked")
        E item = (E) ARRAY_HANDLE.getAcquire(buffer, index);

        // **Optional: clear reference (help GC, prevent leaks)**
        ARRAY_HANDLE.setRelease(buffer, index, null);

        // **Advance head**
        HEAD_HANDLE.setRelease(this, currentHead + 1);

        return item;
    }

    public boolean isEmpty() { return head >= tail; }
    public boolean isFull()  { return tail - head >= capacity; }
    public int size()        { return (int) (tail - head); }
    public int capacity()    { return capacity; }
}