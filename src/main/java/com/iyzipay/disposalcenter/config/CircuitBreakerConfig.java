package com.iyzipay.disposalcenter.config;

import com.iyzipay.disposalcenter.enums.ExceptionCategory;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.HashMap;
import java.util.Map;

public class CircuitBreakerConfig {

    private int failureThreshold;
    private int slowCallThreshold;
    private long slowCallDurationMs;
    private long waitDurationInOpenStateMs;
    private int halfOpenPermittedCalls;
    private double failureRateThreshold;
    private Map<ExceptionCategory, Integer> categoryThresholds;
    private long slidingWindowSizeMs;
    private int minimumNumberOfCalls;

    public CircuitBreakerConfig() {
        this.failureThreshold = 20;
        this.slowCallThreshold = 10;
        this.slowCallDurationMs = 5000;
        this.waitDurationInOpenStateMs = 60000;
        this.halfOpenPermittedCalls = 5;
        this.failureRateThreshold = 50.0;
        this.categoryThresholds = new HashMap<ExceptionCategory, Integer>();
        this.slidingWindowSizeMs = 60000;
        this.minimumNumberOfCalls = 10;
    }

    public int getThresholdForCategory(ExceptionCategory category) {
        if (categoryThresholds.containsKey(category)) {
            return categoryThresholds.get(category);
        }
        return failureThreshold;
    }

    public int getFailureThreshold() {
        return failureThreshold;
    }

    public void setFailureThreshold(int failureThreshold) {
        this.failureThreshold = failureThreshold;
    }

    public int getSlowCallThreshold() {
        return slowCallThreshold;
    }

    public void setSlowCallThreshold(int slowCallThreshold) {
        this.slowCallThreshold = slowCallThreshold;
    }

    public long getSlowCallDurationMs() {
        return slowCallDurationMs;
    }

    public void setSlowCallDurationMs(long slowCallDurationMs) {
        this.slowCallDurationMs = slowCallDurationMs;
    }

    public long getWaitDurationInOpenStateMs() {
        return waitDurationInOpenStateMs;
    }

    public void setWaitDurationInOpenStateMs(long waitDurationInOpenStateMs) {
        this.waitDurationInOpenStateMs = waitDurationInOpenStateMs;
    }

    public int getHalfOpenPermittedCalls() {
        return halfOpenPermittedCalls;
    }

    public void setHalfOpenPermittedCalls(int halfOpenPermittedCalls) {
        this.halfOpenPermittedCalls = halfOpenPermittedCalls;
    }

    public double getFailureRateThreshold() {
        return failureRateThreshold;
    }

    public void setFailureRateThreshold(double failureRateThreshold) {
        this.failureRateThreshold = failureRateThreshold;
    }

    public Map<ExceptionCategory, Integer> getCategoryThresholds() {
        return categoryThresholds;
    }

    public void setCategoryThresholds(Map<ExceptionCategory, Integer> categoryThresholds) {
        this.categoryThresholds = categoryThresholds;
    }

    public long getSlidingWindowSizeMs() {
        return slidingWindowSizeMs;
    }

    public void setSlidingWindowSizeMs(long slidingWindowSizeMs) {
        this.slidingWindowSizeMs = slidingWindowSizeMs;
    }

    public int getMinimumNumberOfCalls() {
        return minimumNumberOfCalls;
    }

    public void setMinimumNumberOfCalls(int minimumNumberOfCalls) {
        this.minimumNumberOfCalls = minimumNumberOfCalls;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
    }
}
