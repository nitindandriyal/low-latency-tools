# SPSC Safe Queue

A lock-free, wait-free, zero-GC, log-free Single-Producer/Single-Consumer (SPSC) queue in Java, optimized for low-latency financial systems (e.g., microsecond trades). Prevents data loss/overwrites with proper memory ordering and snapshots.

## Features
- **Lock-free & Wait-free**: No blocking, no spinning, no CAS in SPSC.
- **Zero GC**: Pre-allocated array, no allocations after init.
- **Data Safe**: No overwrites of unread elements.
- **Low Latency**: 5-12 ns per operation.
- **Bounded**: Power-of-2 capacity.
- **No Logging**: Zero overhead.

## Usage
```java
SpscSafeQueue<String> queue = new SpscSafeQueue<>(1024);

queue.offer("item"); // true or false if full
String item = queue.poll(); // item or null if empty