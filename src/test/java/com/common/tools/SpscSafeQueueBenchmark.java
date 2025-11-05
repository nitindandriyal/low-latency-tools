package com.common.tools;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 0)           // We want raw cold numbers
@Measurement(iterations = 1)       // One giant trial
@Fork(value = 1, jvmArgsPrepend = {
        "-XX:+UseZGC",
        "-XX:+AlwaysPreTouch",
        "-Xms4g", "-Xmx4g"
})
@Threads(2)                       // 1 producer + 1 consumer
public class SpscSafeQueueBenchmark {

    @Param({"64", "1024", "16384"})
    private int capacity;

    private SpscSafeQueue<Long> queue;
    private static final long MESSAGES = 100_000_000L;

    private final LongAdder produced = new LongAdder();
    private final LongAdder consumed = new LongAdder();

    @Setup(Level.Trial)
    public void setup() {
        queue = new SpscSafeQueue<>(capacity);
        produced.reset();
        consumed.reset();
    }

    @Benchmark
    @Group("spsc")
    @GroupThreads(1)
    public void producer() {
        Long msg = produced.longValue();
        while (!queue.offer(msg)) {
            Thread.onSpinWait();
        }
        produced.increment();
    }

    @Benchmark
    @Group("spsc")
    @GroupThreads(1)
    public void consumer(Blackhole bh) {
        Long msg;
        while ((msg = queue.poll()) == null) {
            Thread.onSpinWait();
        }
        consumed.increment();
        bh.consume(msg);
    }

    @TearDown(Level.Trial)
    public void verify() {
        long p = produced.sum();
        long c = consumed.sum();
        if (p != MESSAGES) {
            throw new AssertionError("Producer only sent " + p + " messages");
        }
        if (c != MESSAGES) {
            throw new AssertionError("Consumer only received " + c + " messages");
        }
        System.out.println("\n100M messages transferred successfully!");
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(SpscSafeQueueBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }
}