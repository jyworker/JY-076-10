package com.iyzipay.disposalcenter.tracker;

import com.iyzipay.disposalcenter.enums.DisposalStatus;
import com.iyzipay.disposalcenter.model.DisposalAction;
import com.iyzipay.disposalcenter.model.DisposalRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class DisposalTracker {

    private final ConcurrentMap<String, DisposalRecord> disposalRecords;
    private final String environment;

    public DisposalTracker(String environment) {
        this.environment = environment;
        this.disposalRecords = new ConcurrentHashMap<String, DisposalRecord>();
    }

    public DisposalRecord createDisposal(String eventId, String transactionId) {
        DisposalRecord record = new DisposalRecord();
        record.setDisposalId(generateDisposalId());
        record.setEventId(eventId);
        record.setTransactionId(transactionId);
        record.setStatus(DisposalStatus.PENDING);
        record.setEnvironment(environment);

        DisposalAction initialAction = createAction(null, DisposalStatus.PENDING,
                "CREATE", "创建处置单", "system", true, null);
        record.addAction(initialAction);

        disposalRecords.put(record.getDisposalId(), record);
        return record;
    }

    public DisposalRecord getDisposal(String disposalId) {
        return disposalRecords.get(disposalId);
    }

    public DisposalRecord getDisposalByEventId(String eventId) {
        for (DisposalRecord record : disposalRecords.values()) {
            if (eventId != null && eventId.equals(record.getEventId())) {
                return record;
            }
        }
        return null;
    }

    public DisposalRecord updateStatus(String disposalId, DisposalStatus newStatus, String operator) {
        DisposalRecord record = disposalRecords.get(disposalId);
        if (record == null) {
            return null;
        }

        DisposalStatus oldStatus = record.getStatus();
        record.setStatus(newStatus);

        DisposalAction action = createAction(oldStatus, newStatus, "STATUS_CHANGE",
                "状态从 " + oldStatus.getDescription() + " 变更为 " + newStatus.getDescription(),
                operator, true, null);
        record.addAction(action);

        return record;
    }

    public DisposalRecord recordAction(String disposalId, String actionType, String actionDetail,
                                        String operator, boolean success, String failureReason) {
        DisposalRecord record = disposalRecords.get(disposalId);
        if (record == null) {
            return null;
        }

        DisposalAction action = createAction(record.getStatus(), record.getStatus(),
                actionType, actionDetail, operator, success, failureReason);
        record.addAction(action);

        return record;
    }

    public DisposalRecord resolveDisposal(String disposalId, String operator, String resolutionNote) {
        DisposalRecord record = disposalRecords.get(disposalId);
        if (record == null) {
            return null;
        }

        DisposalStatus oldStatus = record.getStatus();
        record.setStatus(DisposalStatus.RESOLVED);
        record.setResolvedBy(operator);
        record.setResolutionNote(resolutionNote);

        DisposalAction action = createAction(oldStatus, DisposalStatus.RESOLVED,
                "RESOLVE", "问题已解决: " + resolutionNote, operator, true, null);
        record.addAction(action);

        return record;
    }

    public DisposalRecord closeDisposal(String disposalId, String operator, String closeReason) {
        DisposalRecord record = disposalRecords.get(disposalId);
        if (record == null) {
            return null;
        }

        DisposalStatus oldStatus = record.getStatus();
        record.setStatus(DisposalStatus.CLOSED);

        DisposalAction action = createAction(oldStatus, DisposalStatus.CLOSED,
                "CLOSE", "关闭处置单: " + closeReason, operator, true, null);
        record.addAction(action);

        return record;
    }

    public List<DisposalRecord> getDisposalsByStatus(DisposalStatus status) {
        List<DisposalRecord> result = new ArrayList<DisposalRecord>();
        for (DisposalRecord record : disposalRecords.values()) {
            if (record.getStatus() == status) {
                result.add(record);
            }
        }
        return result;
    }

    public List<DisposalRecord> getDisposalsByTransactionId(String transactionId) {
        List<DisposalRecord> result = new ArrayList<DisposalRecord>();
        for (DisposalRecord record : disposalRecords.values()) {
            if (transactionId != null && transactionId.equals(record.getTransactionId())) {
                result.add(record);
            }
        }
        return result;
    }

    public List<DisposalRecord> getOpenDisposals() {
        List<DisposalRecord> result = new ArrayList<DisposalRecord>();
        for (DisposalRecord record : disposalRecords.values()) {
            if (record.getStatus() != DisposalStatus.RESOLVED
                    && record.getStatus() != DisposalStatus.CLOSED
                    && record.getStatus() != DisposalStatus.FAILED) {
                result.add(record);
            }
        }
        return result;
    }

    public boolean isClosed(String disposalId) {
        DisposalRecord record = disposalRecords.get(disposalId);
        if (record == null) {
            return false;
        }
        return record.getStatus() == DisposalStatus.CLOSED
                || record.getStatus() == DisposalStatus.RESOLVED
                || record.getStatus() == DisposalStatus.FAILED;
    }

    public int getDisposalCount() {
        return disposalRecords.size();
    }

    private DisposalAction createAction(DisposalStatus fromStatus, DisposalStatus toStatus,
                                         String actionType, String actionDetail,
                                         String operator, boolean success, String failureReason) {
        DisposalAction action = new DisposalAction();
        action.setActionId(generateActionId());
        action.setFromStatus(fromStatus);
        action.setToStatus(toStatus);
        action.setActionType(actionType);
        action.setActionDetail(actionDetail);
        action.setOperator(operator);
        action.setSuccess(success);
        action.setFailureReason(failureReason);
        return action;
    }

    private String generateDisposalId() {
        return "DISP-" + environment + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private String generateActionId() {
        return "ACT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    public String getEnvironment() {
        return environment;
    }

    public List<DisposalRecord> getAllDisposals() {
        return new ArrayList<DisposalRecord>(disposalRecords.values());
    }
}
