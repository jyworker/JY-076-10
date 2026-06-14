package com.iyzipay.disposalcenter.strategy;

import com.iyzipay.disposalcenter.config.RetryConfig;
import com.iyzipay.disposalcenter.enums.ExceptionCategory;
import com.iyzipay.disposalcenter.enums.RetryStrategy;
import com.iyzipay.disposalcenter.model.TransactionExceptionEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BatchRetryStrategy {

    private final RetryConfig config;

    public BatchRetryStrategy() {
        this(new RetryConfig());
    }

    public BatchRetryStrategy(RetryConfig config) {
        this.config = config;
    }

    public long calculateNextRetryDelay(TransactionExceptionEvent event, int attempt) {
        if (event == null || attempt <= 0) {
            return 0;
        }

        RetryStrategy strategy = config.getStrategyForCategory(event.getCategory());
        long initialDelay = config.getInitialDelayMs();
        long maxDelay = config.getMaxDelayMs();
        double multiplier = config.getBackoffMultiplier();

        switch (strategy) {
            case IMMEDIATE:
                return 0;
            case FIXED_INTERVAL:
                return initialDelay;
            case LINEAR_BACKOFF:
                return Math.min(initialDelay * attempt, maxDelay);
            case EXPONENTIAL_BACKOFF:
                double delay = initialDelay * Math.pow(multiplier, attempt - 1);
                return (long) Math.min(delay, maxDelay);
            default:
                return initialDelay;
        }
    }

    public boolean canRetry(TransactionExceptionEvent event) {
        if (event == null) {
            return false;
        }

        ExceptionCategory category = event.getCategory();
        int currentRetryCount = event.getRetryCount();
        int maxRetries = config.getMaxRetryAttempts();

        if (currentRetryCount >= maxRetries) {
            return false;
        }

        if (!config.isRetryOnTimeout() && category == ExceptionCategory.CALLBACK_TIMEOUT) {
            return false;
        }

        if (category == ExceptionCategory.CHANNEL_CHARGEBACK) {
            return false;
        }

        if (category == ExceptionCategory.SIGNATURE_VERIFICATION_FAILED) {
            return currentRetryCount < 2;
        }

        return true;
    }

    public List<List<TransactionExceptionEvent>> partitionByBatch(List<TransactionExceptionEvent> events) {
        if (events == null || events.isEmpty()) {
            return Collections.emptyList();
        }

        List<List<TransactionExceptionEvent>> batches = new ArrayList<List<TransactionExceptionEvent>>();
        int batchSize = config.getBatchSize();
        int totalEvents = events.size();

        for (int i = 0; i < totalEvents; i += batchSize) {
            int end = Math.min(i + batchSize, totalEvents);
            batches.add(new ArrayList<TransactionExceptionEvent>(events.subList(i, end)));
        }

        return batches;
    }

    public List<List<TransactionExceptionEvent>> partitionByCategory(List<TransactionExceptionEvent> events) {
        if (events == null || events.isEmpty()) {
            return Collections.emptyList();
        }

        List<TransactionExceptionEvent> signatureList = new ArrayList<TransactionExceptionEvent>();
        List<TransactionExceptionEvent> callbackList = new ArrayList<TransactionExceptionEvent>();
        List<TransactionExceptionEvent> threeDSList = new ArrayList<TransactionExceptionEvent>();
        List<TransactionExceptionEvent> chargebackList = new ArrayList<TransactionExceptionEvent>();
        List<TransactionExceptionEvent> unknownList = new ArrayList<TransactionExceptionEvent>();

        for (TransactionExceptionEvent event : events) {
            if (event == null || event.getCategory() == null) {
                unknownList.add(event);
                continue;
            }
            switch (event.getCategory()) {
                case SIGNATURE_VERIFICATION_FAILED:
                    signatureList.add(event);
                    break;
                case CALLBACK_TIMEOUT:
                    callbackList.add(event);
                    break;
                case THREE_DS_FAILED:
                    threeDSList.add(event);
                    break;
                case CHANNEL_CHARGEBACK:
                    chargebackList.add(event);
                    break;
                default:
                    unknownList.add(event);
                    break;
            }
        }

        List<List<TransactionExceptionEvent>> result = new ArrayList<List<TransactionExceptionEvent>>();
        if (!signatureList.isEmpty()) result.add(signatureList);
        if (!callbackList.isEmpty()) result.add(callbackList);
        if (!threeDSList.isEmpty()) result.add(threeDSList);
        if (!chargebackList.isEmpty()) result.add(chargebackList);
        if (!unknownList.isEmpty()) result.add(unknownList);

        return result;
    }

    public List<TransactionExceptionEvent> filterRetryable(List<TransactionExceptionEvent> events) {
        List<TransactionExceptionEvent> retryable = new ArrayList<TransactionExceptionEvent>();
        if (events == null) {
            return retryable;
        }
        for (TransactionExceptionEvent event : events) {
            if (canRetry(event)) {
                retryable.add(event);
            }
        }
        return retryable;
    }

    public RetryConfig getConfig() {
        return config;
    }
}
