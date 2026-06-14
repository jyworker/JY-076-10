package com.iyzipay.disposalcenter.config;

import com.iyzipay.disposalcenter.enums.RetryStrategy;
import com.iyzipay.disposalcenter.enums.ExceptionCategory;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.HashMap;
import java.util.Map;

public class RetryConfig {

    private RetryStrategy defaultStrategy;
    private int maxRetryAttempts;
    private long initialDelayMs;
    private long maxDelayMs;
    private double backoffMultiplier;
    private Map<ExceptionCategory, RetryStrategy> categoryStrategies;
    private boolean retryOnTimeout;
    private boolean retryOnNetworkError;
    private int batchSize;

    public RetryConfig() {
        this.defaultStrategy = RetryStrategy.EXPONENTIAL_BACKOFF;
        this.maxRetryAttempts = 5;
        this.initialDelayMs = 1000;
        this.maxDelayMs = 60000;
        this.backoffMultiplier = 2.0;
        this.categoryStrategies = new HashMap<ExceptionCategory, RetryStrategy>();
        this.retryOnTimeout = true;
        this.retryOnNetworkError = true;
        this.batchSize = 100;
    }

    public RetryStrategy getStrategyForCategory(ExceptionCategory category) {
        if (categoryStrategies.containsKey(category)) {
            return categoryStrategies.get(category);
        }
        return defaultStrategy;
    }

    public RetryStrategy getDefaultStrategy() {
        return defaultStrategy;
    }

    public void setDefaultStrategy(RetryStrategy defaultStrategy) {
        this.defaultStrategy = defaultStrategy;
    }

    public int getMaxRetryAttempts() {
        return maxRetryAttempts;
    }

    public void setMaxRetryAttempts(int maxRetryAttempts) {
        this.maxRetryAttempts = maxRetryAttempts;
    }

    public long getInitialDelayMs() {
        return initialDelayMs;
    }

    public void setInitialDelayMs(long initialDelayMs) {
        this.initialDelayMs = initialDelayMs;
    }

    public long getMaxDelayMs() {
        return maxDelayMs;
    }

    public void setMaxDelayMs(long maxDelayMs) {
        this.maxDelayMs = maxDelayMs;
    }

    public double getBackoffMultiplier() {
        return backoffMultiplier;
    }

    public void setBackoffMultiplier(double backoffMultiplier) {
        this.backoffMultiplier = backoffMultiplier;
    }

    public Map<ExceptionCategory, RetryStrategy> getCategoryStrategies() {
        return categoryStrategies;
    }

    public void setCategoryStrategies(Map<ExceptionCategory, RetryStrategy> categoryStrategies) {
        this.categoryStrategies = categoryStrategies;
    }

    public boolean isRetryOnTimeout() {
        return retryOnTimeout;
    }

    public void setRetryOnTimeout(boolean retryOnTimeout) {
        this.retryOnTimeout = retryOnTimeout;
    }

    public boolean isRetryOnNetworkError() {
        return retryOnNetworkError;
    }

    public void setRetryOnNetworkError(boolean retryOnNetworkError) {
        this.retryOnNetworkError = retryOnNetworkError;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
    }
}
