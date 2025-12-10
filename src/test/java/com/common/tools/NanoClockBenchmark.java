package com.common.tools;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 10, time = 1)
@Measurement(iterations = 15, time = 1)
@Fork(3)
@State(Scope.Benchmark)
public class NanoClockBenchmark {

    private static final CachedNanoClock fastClock = new CachedNanoClock();

    @Benchmark
    public long a_System_nanoTime() {
        return System.nanoTime();
    }

    @Benchmark
    public long b_CachedNanoClock() {
        return fastClock.nanoTime();
    }

    @Benchmark
    public long c_direct_rdtsc() {
        return CachedNanoClock.nativeRdtsc();  // raw TSC call, no calibration
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(NanoClockBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }
}