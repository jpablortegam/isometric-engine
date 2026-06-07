package com.example.engine.profiler;

public final class MemoryProfiler {

    public long usedBytes() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    public long usedMegabytes() {
        return usedBytes() / (1024L * 1024L);
    }
}
