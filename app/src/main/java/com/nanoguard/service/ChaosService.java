package com.nanoguard.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ChaosService {

    private final AtomicLong latencyMs = new AtomicLong(0);
    private final AtomicReference<Double> errorRate = new AtomicReference<>(0.0);
    private final AtomicLong dbDelayMs = new AtomicLong(0);
    private final AtomicInteger memoryMb = new AtomicInteger(0);
    private final List<byte[]> memoryHog = new ArrayList<>();

    public long getLatencyMs() {
        return latencyMs.get();
    }

    public void setLatencyMs(long value) {
        latencyMs.set(Math.max(value, 0));
    }

    public double getErrorRate() {
        return errorRate.get();
    }

    public void setErrorRate(double value) {
        if (value < 0 || value > 1) {
            throw new IllegalArgumentException("errorRate must be between 0 and 1");
        }
        errorRate.set(value);
    }

    public long getDbDelayMs() {
        return dbDelayMs.get();
    }

    public void setDbDelayMs(long value) {
        dbDelayMs.set(Math.max(value, 0));
    }

    public synchronized int applyMemoryLoad(int targetMb) {
        int boundedTarget = Math.max(targetMb, 0);
        int current = memoryMb.get();

        while (current < boundedTarget) {
            memoryHog.add(new byte[1024 * 1024]);
            current++;
        }

        while (current > boundedTarget && !memoryHog.isEmpty()) {
            memoryHog.remove(memoryHog.size() - 1);
            current--;
        }

        memoryMb.set(current);
        return current;
    }

    public int getMemoryMb() {
        return memoryMb.get();
    }

    public synchronized void reset() {
        latencyMs.set(0);
        errorRate.set(0.0);
        dbDelayMs.set(0);
        memoryHog.clear();
        memoryMb.set(0);
        System.gc();
    }
}
