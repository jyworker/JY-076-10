package com.iyzipay.disposalcenter;

import com.iyzipay.disposalcenter.classifier.RootCauseClassifier;
import com.iyzipay.disposalcenter.circuitbreaker.CircuitBreakerManager;
import com.iyzipay.disposalcenter.config.CircuitBreakerConfig;
import com.iyzipay.disposalcenter.config.RetryConfig;
import com.iyzipay.disposalcenter.engine.FixSuggestionEngine;
import com.iyzipay.disposalcenter.enums.DisposalEnvironment;
import com.iyzipay.disposalcenter.enums.DisposalStatus;
import com.iyzipay.disposalcenter.enums.ExceptionCategory;
import com.iyzipay.disposalcenter.enums.RootCauseType;
import com.iyzipay.disposalcenter.model.DisposalRecord;
import com.iyzipay.disposalcenter.model.FixSuggestion;
import com.iyzipay.disposalcenter.model.TransactionExceptionEvent;
import com.iyzipay.disposalcenter.strategy.BatchRetryStrategy;
import com.iyzipay.disposalcenter.tracker.DisposalTracker;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransactionDisposalCenter {

    private final DisposalEnvironment environment;
    private final RootCauseClassifier classifier;
    private final FixSuggestionEngine suggestionEngine;
    private final BatchRetryStrategy retryStrategy;
    private final CircuitBreakerManager circuitBreakerManager;
    private final DisposalTracker disposalTracker;

    public TransactionDisposalCenter(DisposalEnvironment environment) {
        this(environment, new RetryConfig(), new CircuitBreakerConfig());
    }

    public TransactionDisposalCenter(DisposalEnvironment environment,
                                     RetryConfig retryConfig,
                                     CircuitBreakerConfig circuitBreakerConfig) {
        this.environment = environment;
        this.classifier = new RootCauseClassifier();
        this.suggestionEngine = new FixSuggestionEngine();
        this.retryStrategy = new BatchRetryStrategy(retryConfig);
        this.circuitBreakerManager = new CircuitBreakerManager(environment, circuitBreakerConfig);
        this.disposalTracker = new DisposalTracker(environment.getValue());
    }

    public DisposalRecord processException(TransactionExceptionEvent event) {
        if (event == null) {
            return null;
        }

        if (event.getEventId() == null) {
            event.setEventId(generateEventId());
        }

        if (event.getEnvironment() == null) {
            event.setEnvironment(environment.getValue());
        }

        ExceptionCategory category = classifier.classifyCategory(event);
        event.setCategory(category);

        RootCauseType rootCause = classifier.classifyRootCause(event);
        event.setRootCause(rootCause);

        DisposalRecord record = disposalTracker.createDisposal(event.getEventId(), event.getTransactionId());
        record.setCategory(category);
        record.setRootCause(rootCause);

        disposalTracker.updateStatus(record.getDisposalId(), DisposalStatus.CLASSIFIED, "system");

        FixSuggestion suggestion = suggestionEngine.generateSuggestion(event, rootCause);
        if (suggestion != null) {
            record.setFixSuggestion(suggestion);
            disposalTracker.updateStatus(record.getDisposalId(), DisposalStatus.FIX_SUGGESTED, "system");
        }

        if (retryStrategy.canRetry(event)) {
            long nextDelay = retryStrategy.calculateNextRetryDelay(event, event.getRetryCount() + 1);
            disposalTracker.recordAction(record.getDisposalId(), "RETRY_SCHEDULED",
                    "计划重试，延迟 " + nextDelay + "ms", "system", true, null);
        }

        circuitBreakerManager.recordFailure("payment-channel", category, 0, category);

        return record;
    }

    public DisposalRecord processBatch(List<TransactionExceptionEvent> events) {
        if (events == null || events.isEmpty()) {
            return null;
        }

        DisposalRecord firstRecord = null;
        for (TransactionExceptionEvent event : events) {
            DisposalRecord record = processException(event);
            if (firstRecord == null) {
                firstRecord = record;
            }
        }

        return firstRecord;
    }

    public FixSuggestion getFixSuggestion(RootCauseType rootCause) {
        return suggestionEngine.getSuggestion(rootCause);
    }

    public RootCauseType classifyRootCause(TransactionExceptionEvent event) {
        return classifier.classifyRootCause(event);
    }

    public ExceptionCategory classifyCategory(TransactionExceptionEvent event) {
        return classifier.classifyCategory(event);
    }

    public boolean canRetry(TransactionExceptionEvent event) {
        return retryStrategy.canRetry(event);
    }

    public long calculateNextRetryDelay(TransactionExceptionEvent event, int attempt) {
        return retryStrategy.calculateNextRetryDelay(event, attempt);
    }

    public List<List<TransactionExceptionEvent>> partitionByBatch(List<TransactionExceptionEvent> events) {
        return retryStrategy.partitionByBatch(events);
    }

    public List<List<TransactionExceptionEvent>> partitionByCategory(List<TransactionExceptionEvent> events) {
        return retryStrategy.partitionByCategory(events);
    }

    public List<TransactionExceptionEvent> filterRetryable(List<TransactionExceptionEvent> events) {
        return retryStrategy.filterRetryable(events);
    }

    public boolean allowRequest(String channelName, ExceptionCategory category) {
        return circuitBreakerManager.allowRequest(channelName, category);
    }

    public void recordSuccess(String channelName, ExceptionCategory category, long durationMs) {
        circuitBreakerManager.recordSuccess(channelName, category, durationMs);
    }

    public void recordFailure(String channelName, ExceptionCategory category, long durationMs) {
        circuitBreakerManager.recordFailure(channelName, category, durationMs, category);
    }

    public DisposalRecord getDisposalRecord(String disposalId) {
        return disposalTracker.getDisposal(disposalId);
    }

    public DisposalRecord getDisposalByEventId(String eventId) {
        return disposalTracker.getDisposalByEventId(eventId);
    }

    public DisposalRecord updateDisposalStatus(String disposalId, DisposalStatus status, String operator) {
        return disposalTracker.updateStatus(disposalId, status, operator);
    }

    public DisposalRecord recordDisposalAction(String disposalId, String actionType, String actionDetail,
                                               String operator, boolean success, String failureReason) {
        return disposalTracker.recordAction(disposalId, actionType, actionDetail, operator, success, failureReason);
    }

    public DisposalRecord resolveDisposal(String disposalId, String operator, String resolutionNote) {
        return disposalTracker.resolveDisposal(disposalId, operator, resolutionNote);
    }

    public DisposalRecord closeDisposal(String disposalId, String operator, String closeReason) {
        return disposalTracker.closeDisposal(disposalId, operator, closeReason);
    }

    public List<DisposalRecord> getDisposalsByStatus(DisposalStatus status) {
        return disposalTracker.getDisposalsByStatus(status);
    }

    public List<DisposalRecord> getOpenDisposals() {
        return disposalTracker.getOpenDisposals();
    }

    public List<DisposalRecord> getDisposalsByTransactionId(String transactionId) {
        return disposalTracker.getDisposalsByTransactionId(transactionId);
    }

    public boolean isDisposalClosed(String disposalId) {
        return disposalTracker.isClosed(disposalId);
    }

    private String generateEventId() {
        return "EVT-" + environment.getValue() + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    public DisposalEnvironment getEnvironment() {
        return environment;
    }

    public RootCauseClassifier getClassifier() {
        return classifier;
    }

    public FixSuggestionEngine getSuggestionEngine() {
        return suggestionEngine;
    }

    public BatchRetryStrategy getRetryStrategy() {
        return retryStrategy;
    }

    public CircuitBreakerManager getCircuitBreakerManager() {
        return circuitBreakerManager;
    }

    public DisposalTracker getDisposalTracker() {
        return disposalTracker;
    }
}
