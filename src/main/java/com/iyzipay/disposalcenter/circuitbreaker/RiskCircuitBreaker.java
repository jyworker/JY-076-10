package com.iyzipay.disposalcenter.circuitbreaker;

import com.iyzipay.disposalcenter.config.CircuitBreakerConfig;
import com.iyzipay.disposalcenter.enums.CircuitBreakerStatus;
import com.iyzipay.disposalcenter.enums.ExceptionCategory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class RiskCircuitBreaker {

    private final CircuitBreakerConfig config;
    private final AtomicReference<CircuitBreakerStatus> status;
    private final AtomicInteger failureCount;
    private final AtomicInteger successCount;
    private final AtomicInteger slowCallCount;
    private final AtomicInteger totalCallCount;
    private final AtomicLong lastFailureTime;
    private final AtomicLong lastStateChangeTime;
    private final AtomicInteger halfOpenSuccessCount;
    private final AtomicInteger halfOpenFailureCount;
    private final List<Long> failureTimestamps;
    private final String name;
    private final ExceptionCategory category;

    public RiskCircuitBreaker(String name, ExceptionCategory category) {
        this(name, category, new CircuitBreakerConfig());
    }

    public RiskCircuitBreaker(String name, ExceptionCategory category, CircuitBreakerConfig config) {
        this.name = name;
        this.category = category;
        this.config = config;
        this.status = new AtomicReference<CircuitBreakerStatus>(CircuitBreakerStatus.CLOSED);
        this.failureCount = new AtomicInteger(0);
        this.successCount = new AtomicInteger(0);
        this.slowCallCount = new AtomicInteger(0);
        this.totalCallCount = new AtomicInteger(0);
        this.lastFailureTime = new AtomicLong(0);
        this.lastStateChangeTime = new AtomicLong(System.currentTimeMillis());
        this.halfOpenSuccessCount = new AtomicInteger(0);
        this.halfOpenFailureCount = new AtomicInteger(0);
        this.failureTimestamps = new ArrayList<Long>();
    }

    public boolean allowRequest() {
        CircuitBreakerStatus currentStatus = status.get();

        switch (currentStatus) {
            case CLOSED:
                return true;
            case OPEN:
                if (isWaitDurationElapsed()) {
                    if (status.compareAndSet(CircuitBreakerStatus.OPEN, CircuitBreakerStatus.HALF_OPEN)) {
                        transitionToHalfOpen();
                    }
                    return false;
                }
                return false;
            case HALF_OPEN:
                return halfOpenSuccessCount.get() + halfOpenFailureCount.get() < config.getHalfOpenPermittedCalls();
            default:
                return true;
        }
    }

    public void recordSuccess(long durationMs) {
        totalCallCount.incrementAndGet();
        successCount.incrementAndGet();

        if (status.get() == CircuitBreakerStatus.HALF_OPEN) {
            halfOpenSuccessCount.incrementAndGet();
            if (halfOpenSuccessCount.get() >= config.getHalfOpenPermittedCalls()) {
                transitionToClosed();
            }
        }

        if (durationMs > config.getSlowCallDurationMs()) {
            slowCallCount.incrementAndGet();
        }
    }

    public void recordFailure(long durationMs, ExceptionCategory failureCategory) {
        totalCallCount.incrementAndGet();
        failureCount.incrementAndGet();
        lastFailureTime.set(System.currentTimeMillis());
        addFailureTimestamp(System.currentTimeMillis());

        if (status.get() == CircuitBreakerStatus.HALF_OPEN) {
            halfOpenFailureCount.incrementAndGet();
            transitionToOpen();
            return;
        }

        if (shouldTripCircuit()) {
            transitionToOpen();
        }
    }

    private boolean shouldTripCircuit() {
        int minCalls = config.getMinimumNumberOfCalls();
        int total = totalCallCount.get();

        if (total < minCalls) {
            return false;
        }

        int threshold = config.getThresholdForCategory(category);
        int failures = getRecentFailureCount();

        if (failures >= threshold) {
            return true;
        }

        double failureRate = (double) failures / total * 100;
        return failureRate >= config.getFailureRateThreshold();
    }

    private int getRecentFailureCount() {
        long windowStart = System.currentTimeMillis() - config.getSlidingWindowSizeMs();
        int count = 0;
        synchronized (failureTimestamps) {
            for (long timestamp : failureTimestamps) {
                if (timestamp >= windowStart) {
                    count++;
                }
            }
        }
        return count;
    }

    private void addFailureTimestamp(long timestamp) {
        synchronized (failureTimestamps) {
            failureTimestamps.add(timestamp);
            long windowStart = timestamp - config.getSlidingWindowSizeMs();
            while (!failureTimestamps.isEmpty() && failureTimestamps.get(0) < windowStart) {
                failureTimestamps.remove(0);
            }
        }
    }

    private boolean isWaitDurationElapsed() {
        return System.currentTimeMillis() - lastStateChangeTime.get() >= config.getWaitDurationInOpenStateMs();
    }

    private void transitionToOpen() {
        status.set(CircuitBreakerStatus.OPEN);
        lastStateChangeTime.set(System.currentTimeMillis());
        resetCounters();
    }

    private void transitionToClosed() {
        status.set(CircuitBreakerStatus.CLOSED);
        lastStateChangeTime.set(System.currentTimeMillis());
        resetCounters();
    }

    private void transitionToHalfOpen() {
        lastStateChangeTime.set(System.currentTimeMillis());
        halfOpenSuccessCount.set(0);
        halfOpenFailureCount.set(0);
    }

    private void resetCounters() {
        failureCount.set(0);
        successCount.set(0);
        slowCallCount.set(0);
        totalCallCount.set(0);
        synchronized (failureTimestamps) {
            failureTimestamps.clear();
        }
    }

    public CircuitBreakerStatus getStatus() {
        return status.get();
    }

    public int getFailureCount() {
        return failureCount.get();
    }

    public int getSuccessCount() {
        return successCount.get();
    }

    public int getSlowCallCount() {
        return slowCallCount.get();
    }

    public int getTotalCallCount() {
        return totalCallCount.get();
    }

    public long getLastFailureTime() {
        return lastFailureTime.get();
    }

    public String getName() {
        return name;
    }

    public ExceptionCategory getCategory() {
        return category;
    }

    public double getFailureRate() {
        int total = totalCallCount.get();
        if (total == 0) {
            return 0.0;
        }
        return (double) failureCount.get() / total * 100;
    }

    public CircuitBreakerConfig getConfig() {
        return config;
    }
}
