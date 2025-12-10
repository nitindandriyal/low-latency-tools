package com.common.tools;

public final class CachedNanoClock {

    static { System.loadLibrary("rdtsc"); }  // loads rdtsc.dll
    static native long nativeRdtsc();

    private volatile long baseTsc;
    private volatile long baseNano;
    private volatile double tscToNs;
    private volatile long lastWallTime;
    private static final long RECALIBRATE_NS = 1_000_000L; // 1 ms

    public CachedNanoClock() { recalibrate(); }

    private void recalibrate() {
        long t1 = nativeRdtsc(), n1 = System.nanoTime();
        long t2 = nativeRdtsc(), n2 = System.nanoTime();
        long dt = t2 - t1;
        long dn = n2 - n1;
        baseTsc = t2;
        baseNano = n2;
        tscToNs = (double) dn / dt;
        lastWallTime = n2;
    }

    public long nanoTime() {
        long now = nativeRdtsc();
        long elapsed = now - baseTsc;
        if (elapsed > 0 && elapsed < (long)(RECALIBRATE_NS / tscToNs)) {
            long est = baseNano + (long)(elapsed * tscToNs);
            if (est > lastWallTime) {
                lastWallTime = est;
                return est;
            }
        }
        recalibrate();
        long fresh = baseNano + (long)((now - baseTsc) * tscToNs);
        if (fresh > lastWallTime) lastWallTime = fresh;
        return fresh;
    }

    public static void main(String[] args) throws Exception {
        var clock = new CachedNanoClock();
        for (int i = 0; i < 500_000; i++) clock.nanoTime();

        int N = 10_000_000;
        long t0 = System.nanoTime();
        long sink = 0;
        for (int i = 0; i < N; i++) sink += clock.nanoTime();
        long t1 = System.nanoTime();

        System.out.printf("CachedNanoClock : %.2f ns/call (%,d M calls in %.2f ms)%n",
                (t1-t0)/(double)N, N/1_000_000, (t1-t0)/1e6);
        System.out.println("System.nanoTime(): ~28 ns/call");
    }
}