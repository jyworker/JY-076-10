package com.iyzipay.disposalcenter;

import com.iyzipay.disposalcenter.classifier.RootCauseClassifier;
import com.iyzipay.disposalcenter.circuitbreaker.CircuitBreakerManager;
import com.iyzipay.disposalcenter.circuitbreaker.RiskCircuitBreaker;
import com.iyzipay.disposalcenter.config.CircuitBreakerConfig;
import com.iyzipay.disposalcenter.config.RetryConfig;
import com.iyzipay.disposalcenter.engine.FixSuggestionEngine;
import com.iyzipay.disposalcenter.enums.CircuitBreakerStatus;
import com.iyzipay.disposalcenter.enums.DisposalEnvironment;
import com.iyzipay.disposalcenter.enums.DisposalStatus;
import com.iyzipay.disposalcenter.enums.ExceptionCategory;
import com.iyzipay.disposalcenter.enums.RetryStrategy;
import com.iyzipay.disposalcenter.enums.RootCauseType;
import com.iyzipay.disposalcenter.model.DisposalRecord;
import com.iyzipay.disposalcenter.model.FixSuggestion;
import com.iyzipay.disposalcenter.model.TransactionExceptionEvent;
import com.iyzipay.disposalcenter.strategy.BatchRetryStrategy;
import com.iyzipay.disposalcenter.tracker.DisposalTracker;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class TransactionDisposalCenterTest {

    private TransactionDisposalCenter center;
    private RootCauseClassifier classifier;
    private FixSuggestionEngine suggestionEngine;
    private BatchRetryStrategy retryStrategy;
    private DisposalTracker disposalTracker;

    @Before
    public void setUp() {
        center = new TransactionDisposalCenter(DisposalEnvironment.TEST);
        classifier = new RootCauseClassifier();
        suggestionEngine = new FixSuggestionEngine();
        disposalTracker = new DisposalTracker(DisposalEnvironment.TEST.getValue());

        RetryConfig retryConfig = new RetryConfig();
        retryConfig.setMaxRetryAttempts(3);
        retryConfig.setInitialDelayMs(100);
        retryConfig.setMaxDelayMs(1000);
        retryConfig.setBatchSize(10);
        retryStrategy = new BatchRetryStrategy(retryConfig);
    }

    @Test
    public void testSignatureVerificationClassification() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setErrorMessage("Signature verification failed, invalid secret key");
        event.setErrorCode("SIGNATURE_ERROR");

        ExceptionCategory category = classifier.classifyCategory(event);
        assertEquals(ExceptionCategory.SIGNATURE_VERIFICATION_FAILED, category);

        RootCauseType rootCause = classifier.classifyRootCause(event);
        assertEquals(RootCauseType.SIGNATURE_KEY_MISMATCH, rootCause);
    }

    @Test
    public void testCallbackTimeoutClassification() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setErrorMessage("Callback request timed out after 30000ms");
        event.setErrorCode("CALLBACK_TIMEOUT");

        ExceptionCategory category = classifier.classifyCategory(event);
        assertEquals(ExceptionCategory.CALLBACK_TIMEOUT, category);

        RootCauseType rootCause = classifier.classifyRootCause(event);
        assertEquals(RootCauseType.CALLBACK_NETWORK_TIMEOUT, rootCause);
    }

    @Test
    public void testThreeDSFailureClassification() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setErrorMessage("3DS authentication failed for this card");
        event.setErrorCode("THREEDS_FAIL");

        ExceptionCategory category = classifier.classifyCategory(event);
        assertEquals(ExceptionCategory.THREE_DS_FAILED, category);

        RootCauseType rootCause = classifier.classifyRootCause(event);
        assertEquals(RootCauseType.THREE_DS_AUTH_FAILED, rootCause);
    }

    @Test
    public void testChannelChargebackClassification() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setErrorMessage("Chargeback received for fraudulent transaction");
        event.setErrorCode("CHARGEBACK_FRAUD");

        ExceptionCategory category = classifier.classifyCategory(event);
        assertEquals(ExceptionCategory.CHANNEL_CHARGEBACK, category);

        RootCauseType rootCause = classifier.classifyRootCause(event);
        assertEquals(RootCauseType.CHARGEBACK_FRAUD, rootCause);
    }

    @Test
    public void testSignatureEncodingIssueClassification() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setErrorMessage("signature encoding error base64 decode failed");
        event.setErrorCode("SIGNATURE_ENCODING");

        RootCauseType rootCause = classifier.classifyRootCause(event);
        assertEquals(RootCauseType.SIGNATURE_ENCODING_ISSUE, rootCause);
    }

    @Test
    public void testCallbackDNSFailureClassification() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setErrorMessage("Unknown host exception dns resolution failed");
        event.setErrorCode("DNS_ERROR");

        RootCauseType rootCause = classifier.classifyRootCause(event);
        assertEquals(RootCauseType.CALLBACK_DNS_FAILURE, rootCause);
    }

    @Test
    public void testFixSuggestionForKeyMismatch() {
        FixSuggestion suggestion = suggestionEngine.getSuggestion(RootCauseType.SIGNATURE_KEY_MISMATCH);
        assertNotNull(suggestion);
        assertTrue(suggestion.isAutoFixable());
        assertEquals("HIGH", suggestion.getSeverity());
        assertTrue(suggestion.getSteps().size() > 0);
    }

    @Test
    public void testFixSuggestionForChargebackFraud() {
        FixSuggestion suggestion = suggestionEngine.getSuggestion(RootCauseType.CHARGEBACK_FRAUD);
        assertNotNull(suggestion);
        assertFalse(suggestion.isAutoFixable());
        assertEquals("CRITICAL", suggestion.getSeverity());
    }

    @Test
    public void testGenerateSuggestion() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setErrorMessage("invalid secret key mismatch");

        FixSuggestion suggestion = suggestionEngine.generateSuggestion(event, RootCauseType.SIGNATURE_KEY_MISMATCH);
        assertNotNull(suggestion);
        assertNotNull(suggestion.getSuggestionId());
        assertEquals(RootCauseType.SIGNATURE_KEY_MISMATCH.getCode(), suggestion.getRootCauseCode());
    }

    @Test
    public void testCanRetryForCallbackTimeout() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setCategory(ExceptionCategory.CALLBACK_TIMEOUT);
        event.setRetryCount(0);

        assertTrue(retryStrategy.canRetry(event));
    }

    @Test
    public void testCannotRetryForChargeback() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setCategory(ExceptionCategory.CHANNEL_CHARGEBACK);
        event.setRetryCount(0);

        assertFalse(retryStrategy.canRetry(event));
    }

    @Test
    public void testCannotRetryAfterMaxAttempts() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setCategory(ExceptionCategory.CALLBACK_TIMEOUT);
        event.setRetryCount(5);

        assertFalse(retryStrategy.canRetry(event));
    }

    @Test
    public void testExponentialBackoffDelay() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setCategory(ExceptionCategory.CALLBACK_TIMEOUT);

        long delay1 = retryStrategy.calculateNextRetryDelay(event, 1);
        long delay2 = retryStrategy.calculateNextRetryDelay(event, 2);
        long delay3 = retryStrategy.calculateNextRetryDelay(event, 3);

        assertTrue(delay2 > delay1);
        assertTrue(delay3 > delay2);
    }

    @Test
    public void testFixedIntervalDelay() {
        RetryConfig config = new RetryConfig();
        config.setDefaultStrategy(RetryStrategy.FIXED_INTERVAL);
        config.setInitialDelayMs(500);
        BatchRetryStrategy fixedStrategy = new BatchRetryStrategy(config);

        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setCategory(ExceptionCategory.CALLBACK_TIMEOUT);

        long delay1 = fixedStrategy.calculateNextRetryDelay(event, 1);
        long delay2 = fixedStrategy.calculateNextRetryDelay(event, 5);

        assertEquals(500, delay1);
        assertEquals(500, delay2);
    }

    @Test
    public void testImmediateRetryDelay() {
        RetryConfig config = new RetryConfig();
        config.setDefaultStrategy(RetryStrategy.IMMEDIATE);
        BatchRetryStrategy immediateStrategy = new BatchRetryStrategy(config);

        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setCategory(ExceptionCategory.CALLBACK_TIMEOUT);

        long delay = immediateStrategy.calculateNextRetryDelay(event, 3);
        assertEquals(0, delay);
    }

    @Test
    public void testPartitionByBatch() {
        List<TransactionExceptionEvent> events = new ArrayList<TransactionExceptionEvent>();
        for (int i = 0; i < 25; i++) {
            TransactionExceptionEvent event = new TransactionExceptionEvent();
            event.setTransactionId("txn_" + i);
            event.setCategory(ExceptionCategory.CALLBACK_TIMEOUT);
            events.add(event);
        }

        List<List<TransactionExceptionEvent>> batches = retryStrategy.partitionByBatch(events);
        assertEquals(3, batches.size());
        assertEquals(10, batches.get(0).size());
        assertEquals(10, batches.get(1).size());
        assertEquals(5, batches.get(2).size());
    }

    @Test
    public void testPartitionByCategory() {
        List<TransactionExceptionEvent> events = new ArrayList<TransactionExceptionEvent>();

        TransactionExceptionEvent sigEvent = new TransactionExceptionEvent();
        sigEvent.setCategory(ExceptionCategory.SIGNATURE_VERIFICATION_FAILED);
        events.add(sigEvent);

        TransactionExceptionEvent callbackEvent = new TransactionExceptionEvent();
        callbackEvent.setCategory(ExceptionCategory.CALLBACK_TIMEOUT);
        events.add(callbackEvent);

        TransactionExceptionEvent dsEvent = new TransactionExceptionEvent();
        dsEvent.setCategory(ExceptionCategory.THREE_DS_FAILED);
        events.add(dsEvent);

        TransactionExceptionEvent chargebackEvent = new TransactionExceptionEvent();
        chargebackEvent.setCategory(ExceptionCategory.CHANNEL_CHARGEBACK);
        events.add(chargebackEvent);

        List<List<TransactionExceptionEvent>> partitions = retryStrategy.partitionByCategory(events);
        assertEquals(4, partitions.size());
    }

    @Test
    public void testFilterRetryable() {
        List<TransactionExceptionEvent> events = new ArrayList<TransactionExceptionEvent>();

        TransactionExceptionEvent retryable = new TransactionExceptionEvent();
        retryable.setCategory(ExceptionCategory.CALLBACK_TIMEOUT);
        retryable.setRetryCount(0);
        events.add(retryable);

        TransactionExceptionEvent notRetryable = new TransactionExceptionEvent();
        notRetryable.setCategory(ExceptionCategory.CHANNEL_CHARGEBACK);
        events.add(notRetryable);

        List<TransactionExceptionEvent> filtered = retryStrategy.filterRetryable(events);
        assertEquals(1, filtered.size());
    }

    @Test
    public void testCircuitBreakerClosedToOpen() {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setFailureThreshold(5);
        config.setMinimumNumberOfCalls(3);
        config.setSlidingWindowSizeMs(60000);

        RiskCircuitBreaker breaker = new RiskCircuitBreaker("test", ExceptionCategory.CALLBACK_TIMEOUT, config);

        assertEquals(CircuitBreakerStatus.CLOSED, breaker.getStatus());
        assertTrue(breaker.allowRequest());

        for (int i = 0; i < 10; i++) {
            breaker.recordFailure(100, ExceptionCategory.CALLBACK_TIMEOUT);
        }

        assertEquals(CircuitBreakerStatus.OPEN, breaker.getStatus());
        assertFalse(breaker.allowRequest());
    }

    @Test
    public void testCircuitBreakerManager() {
        CircuitBreakerManager manager = new CircuitBreakerManager(DisposalEnvironment.TEST);

        assertTrue(manager.allowRequest("payment-gateway", ExceptionCategory.CALLBACK_TIMEOUT));

        for (int i = 0; i < 30; i++) {
            manager.recordFailure("payment-gateway", ExceptionCategory.CALLBACK_TIMEOUT, 100, ExceptionCategory.CALLBACK_TIMEOUT);
        }

        assertEquals(CircuitBreakerStatus.OPEN, manager.getStatus("payment-gateway", ExceptionCategory.CALLBACK_TIMEOUT));
    }

    @Test
    public void testCircuitBreakerIsolationByCategory() {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setFailureThreshold(5);
        config.setMinimumNumberOfCalls(3);
        CircuitBreakerManager manager = new CircuitBreakerManager(DisposalEnvironment.TEST, config);

        for (int i = 0; i < 20; i++) {
            manager.recordFailure("channel-a", ExceptionCategory.CALLBACK_TIMEOUT, 100, ExceptionCategory.CALLBACK_TIMEOUT);
        }

        assertEquals(CircuitBreakerStatus.OPEN, manager.getStatus("channel-a", ExceptionCategory.CALLBACK_TIMEOUT));
        assertEquals(CircuitBreakerStatus.CLOSED, manager.getStatus("channel-a", ExceptionCategory.SIGNATURE_VERIFICATION_FAILED));
    }

    @Test
    public void testDisposalTrackerCreateAndGet() {
        DisposalRecord record = disposalTracker.createDisposal("event-123", "txn-456");

        assertNotNull(record);
        assertNotNull(record.getDisposalId());
        assertEquals("event-123", record.getEventId());
        assertEquals("txn-456", record.getTransactionId());
        assertEquals(DisposalStatus.PENDING, record.getStatus());
        assertTrue(record.getDisposalId().startsWith("DISP-"));
    }

    @Test
    public void testDisposalTrackerUpdateStatus() {
        DisposalRecord record = disposalTracker.createDisposal("event-1", "txn-1");
        String disposalId = record.getDisposalId();

        DisposalRecord updated = disposalTracker.updateStatus(disposalId, DisposalStatus.CLASSIFIED, "system");

        assertEquals(DisposalStatus.CLASSIFIED, updated.getStatus());
        assertEquals(2, updated.getActionHistory().size());
    }

    @Test
    public void testDisposalTrackerResolve() {
        DisposalRecord record = disposalTracker.createDisposal("event-1", "txn-1");
        String disposalId = record.getDisposalId();

        DisposalRecord resolved = disposalTracker.resolveDisposal(disposalId, "admin", "问题已修复");

        assertEquals(DisposalStatus.RESOLVED, resolved.getStatus());
        assertEquals("admin", resolved.getResolvedBy());
        assertEquals("问题已修复", resolved.getResolutionNote());
    }

    @Test
    public void testDisposalTrackerIsClosed() {
        DisposalRecord record = disposalTracker.createDisposal("event-1", "txn-1");
        String disposalId = record.getDisposalId();

        assertFalse(disposalTracker.isClosed(disposalId));

        disposalTracker.resolveDisposal(disposalId, "admin", "fixed");

        assertTrue(disposalTracker.isClosed(disposalId));
    }

    @Test
    public void testDisposalTrackerGetByStatus() {
        disposalTracker.createDisposal("event-1", "txn-1");
        disposalTracker.createDisposal("event-2", "txn-2");

        List<DisposalRecord> pending = disposalTracker.getDisposalsByStatus(DisposalStatus.PENDING);
        assertEquals(2, pending.size());
    }

    @Test
    public void testProcessExceptionFullFlow() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setTransactionId("TXN-FULL-001");
        event.setErrorMessage("Callback service unavailable due to timeout error timeout");
        event.setErrorCode("503");

        DisposalRecord record = center.processException(event);

        assertNotNull(record);
        assertNotNull(record.getDisposalId());
        assertEquals(ExceptionCategory.CALLBACK_TIMEOUT, record.getCategory());
        assertNotNull(record.getRootCause());
        assertNotNull(record.getFixSuggestion());
        assertTrue(record.getActionHistory().size() > 0);
    }

    @Test
    public void testEnvironmentIsolation() {
        EnvironmentManager envManager = new EnvironmentManager();

        TransactionDisposalCenter sandbox = envManager.getOrCreate(DisposalEnvironment.SANDBOX);
        TransactionDisposalCenter production = envManager.getOrCreate(DisposalEnvironment.PRODUCTION);

        assertEquals(DisposalEnvironment.SANDBOX, sandbox.getEnvironment());
        assertEquals(DisposalEnvironment.PRODUCTION, production.getEnvironment());

        TransactionExceptionEvent sandboxEvent = new TransactionExceptionEvent();
        sandboxEvent.setTransactionId("sandbox-txn");
        sandboxEvent.setErrorMessage("signature error invalid key");
        DisposalRecord sandboxRecord = sandbox.processException(sandboxEvent);

        TransactionExceptionEvent prodEvent = new TransactionExceptionEvent();
        prodEvent.setTransactionId("prod-txn");
        prodEvent.setErrorMessage("signature error invalid key");
        DisposalRecord prodRecord = production.processException(prodEvent);

        assertTrue(sandboxRecord.getDisposalId().contains("sandbox"));
        assertTrue(prodRecord.getDisposalId().contains("production"));

        assertNull(sandbox.getDisposalTracker().getDisposal(prodRecord.getDisposalId()));
        assertNull(production.getDisposalTracker().getDisposal(sandboxRecord.getDisposalId()));
    }

    @Test
    public void testCloseDisposal() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setTransactionId("TXN-CLOSE-001");
        event.setErrorMessage("test error timeout");

        DisposalRecord record = center.processException(event);
        String disposalId = record.getDisposalId();

        DisposalRecord closed = center.closeDisposal(disposalId, "operator", "重复订单取消");

        assertEquals(DisposalStatus.CLOSED, closed.getStatus());
        assertTrue(center.isDisposalClosed(disposalId));
    }

    @Test
    public void testGetRootCausesByCategory() {
        List<RootCauseType> signatureCauses = classifier.getRootCausesByCategory(ExceptionCategory.SIGNATURE_VERIFICATION_FAILED);
        assertTrue(signatureCauses.size() >= 3);

        List<RootCauseType> chargebackCauses = classifier.getRootCausesByCategory(ExceptionCategory.CHANNEL_CHARGEBACK);
        assertTrue(chargebackCauses.size() >= 3);
    }

    @Test
    public void testRecordDisposalAction() {
        DisposalRecord record = disposalTracker.createDisposal("event-action", "txn-action");
        String disposalId = record.getDisposalId();

        DisposalRecord updated = disposalTracker.recordAction(disposalId, "MANUAL_REVIEW",
                "人工审核中", "reviewer", true, null);

        assertEquals(2, updated.getActionHistory().size());
    }

    @Test
    public void testEnvironmentManagerHasEnvironment() {
        EnvironmentManager manager = new EnvironmentManager();

        assertFalse(manager.hasEnvironment(DisposalEnvironment.SANDBOX));

        manager.getOrCreate(DisposalEnvironment.SANDBOX);

        assertTrue(manager.hasEnvironment(DisposalEnvironment.SANDBOX));
        assertEquals(1, manager.getEnvironmentCount());
    }

    @Test
    public void testThreeDSTimeoutClassification() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setErrorMessage("3DS ACS timeout after 60s");
        event.setErrorCode("THREEDS_TIMEOUT");

        RootCauseType rootCause = classifier.classifyRootCause(event);
        assertEquals(RootCauseType.THREE_DS_TIMEOUT, rootCause);
    }

    @Test
    public void testChargebackCustomerDisputeClassification() {
        TransactionExceptionEvent event = new TransactionExceptionEvent();
        event.setErrorMessage("Customer dispute goods not received");
        event.setErrorCode("DISPUTE");

        RootCauseType rootCause = classifier.classifyRootCause(event);
        assertEquals(RootCauseType.CHARGEBACK_CUSTOMER_DISPUTE, rootCause);
    }

    @Test
    public void testCircuitBreakerHalfOpen() throws InterruptedException {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setFailureThreshold(3);
        config.setMinimumNumberOfCalls(2);
        config.setWaitDurationInOpenStateMs(50);
        config.setHalfOpenPermittedCalls(3);

        RiskCircuitBreaker breaker = new RiskCircuitBreaker("test-halfopen", ExceptionCategory.CALLBACK_TIMEOUT, config);

        for (int i = 0; i < 10; i++) {
            breaker.recordFailure(100, ExceptionCategory.CALLBACK_TIMEOUT);
        }

        assertEquals(CircuitBreakerStatus.OPEN, breaker.getStatus());

        Thread.sleep(100);

        assertFalse(breaker.allowRequest());
        assertEquals(CircuitBreakerStatus.HALF_OPEN, breaker.getStatus());
    }

    @Test
    public void testFailureRateCalculation() {
        CircuitBreakerConfig config = new CircuitBreakerConfig();
        config.setMinimumNumberOfCalls(5);
        config.setFailureRateThreshold(90.0);
        config.setFailureThreshold(100);

        RiskCircuitBreaker breaker = new RiskCircuitBreaker("test-rate", ExceptionCategory.CALLBACK_TIMEOUT, config);

        breaker.recordSuccess(100);
        breaker.recordSuccess(100);
        breaker.recordFailure(100, ExceptionCategory.CALLBACK_TIMEOUT);
        breaker.recordFailure(100, ExceptionCategory.CALLBACK_TIMEOUT);
        breaker.recordFailure(100, ExceptionCategory.CALLBACK_TIMEOUT);

        assertEquals(60.0, breaker.getFailureRate(), 0.1);
    }
}
