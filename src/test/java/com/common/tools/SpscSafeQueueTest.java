// src/test/java/com/common/tools/SpscSafeQueueTest.java
package com.common.tools;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpscSafeQueueTest {

    private SpscSafeQueue<String> queue;

    @BeforeEach
    void setUp() {
        queue = new SpscSafeQueue<>(4); // Small for testing
    }

    @AfterEach
    void tearDown() {
        queue = null;
    }

    @Test
    void testOfferAndPollBasic() {
        assertTrue(queue.offer("A"));
        assertEquals("A", queue.poll());
        assertNull(queue.poll());
        assertTrue(queue.isEmpty());
    }

    @Test
    void testFullAndEmpty() {
        assertTrue(queue.isEmpty());
        assertFalse(queue.isFull());

        assertTrue(queue.offer("A"));
        assertTrue(queue.offer("B"));
        assertTrue(queue.offer("C"));
        assertTrue(queue.offer("D"));
        assertTrue(queue.isFull());
        assertFalse(queue.offer("E")); // Full

        assertEquals(4, queue.size());

        assertEquals("A", queue.poll());
        assertEquals("B", queue.poll());
        assertFalse(queue.isFull());
    }

    @Test
    void testNoOverwrite() {
        // Fill
        queue.offer("A");
        queue.offer("B");
        queue.offer("C");
        queue.offer("D");
        assertFalse(queue.offer("X")); // Full

        // Partial drain
        assertEquals("A", queue.poll());
        assertEquals("B", queue.poll());

        // Add new without overwrite
        assertTrue(queue.offer("E"));
        assertTrue(queue.offer("F"));
        assertFalse(queue.offer("G")); // Full again

        // Check order: no loss
        assertEquals("C", queue.poll());
        assertEquals("D", queue.poll());
        assertEquals("E", queue.poll());
        assertEquals("F", queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void testWrapAround() {
        // Fill and drain partially multiple times
        for (int i = 0; i < 10; i++) { // Simulate wraps
            queue.offer("Item" + (i * 4 + 1));
            queue.offer("Item" + (i * 4 + 2));
            queue.offer("Item" + (i * 4 + 3));
            queue.offer("Item" + (i * 4 + 4));

            assertEquals("Item" + (i * 4 + 1), queue.poll());
            assertEquals("Item" + (i * 4 + 2), queue.poll());

            // Add two more
            queue.offer("Item" + (i * 4 + 5));
            queue.offer("Item" + (i * 4 + 6));

            // Drain remaining
            assertEquals("Item" + (i * 4 + 3), queue.poll());
            assertEquals("Item" + (i * 4 + 4), queue.poll());
            assertEquals("Item" + (i * 4 + 5), queue.poll());
            assertEquals("Item" + (i * 4 + 6), queue.poll());
        }
        assertTrue(queue.isEmpty());
    }

    @Test
    void testNullOffer() {
        assertThrows(NullPointerException.class, () -> queue.offer(null));
    }

    @Test
    void testCapacityPowerOfTwo() {
        assertThrows(IllegalArgumentException.class, () -> new SpscSafeQueue<>(3)); // Not power of 2
    }

    @Test
    void testSize() {
        assertEquals(0, queue.size());
        queue.offer("A");
        assertEquals(1, queue.size());
        queue.offer("B");
        assertEquals(2, queue.size());
        queue.poll();
        assertEquals(1, queue.size());
    }
}