package com.iyzipay.disposalcenter.model;

import com.iyzipay.disposalcenter.enums.DisposalStatus;
import com.iyzipay.disposalcenter.enums.ExceptionCategory;
import com.iyzipay.disposalcenter.enums.RootCauseType;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.ArrayList;
import java.util.List;

public class DisposalRecord {

    private String disposalId;
    private String eventId;
    private String transactionId;
    private ExceptionCategory category;
    private RootCauseType rootCause;
    private DisposalStatus status;
    private List<DisposalAction> actionHistory;
    private FixSuggestion fixSuggestion;
    private int retryAttempts;
    private long createdAt;
    private long updatedAt;
    private String resolvedBy;
    private String resolutionNote;
    private String environment;

    public DisposalRecord() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.actionHistory = new ArrayList<DisposalAction>();
        this.retryAttempts = 0;
    }

    public String getDisposalId() {
        return disposalId;
    }

    public void setDisposalId(String disposalId) {
        this.disposalId = disposalId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public ExceptionCategory getCategory() {
        return category;
    }

    public void setCategory(ExceptionCategory category) {
        this.category = category;
    }

    public RootCauseType getRootCause() {
        return rootCause;
    }

    public void setRootCause(RootCauseType rootCause) {
        this.rootCause = rootCause;
    }

    public DisposalStatus getStatus() {
        return status;
    }

    public void setStatus(DisposalStatus status) {
        this.status = status;
        this.updatedAt = System.currentTimeMillis();
    }

    public List<DisposalAction> getActionHistory() {
        return actionHistory;
    }

    public void setActionHistory(List<DisposalAction> actionHistory) {
        this.actionHistory = actionHistory;
    }

    public FixSuggestion getFixSuggestion() {
        return fixSuggestion;
    }

    public void setFixSuggestion(FixSuggestion fixSuggestion) {
        this.fixSuggestion = fixSuggestion;
        this.updatedAt = System.currentTimeMillis();
    }

    public int getRetryAttempts() {
        return retryAttempts;
    }

    public void setRetryAttempts(int retryAttempts) {
        this.retryAttempts = retryAttempts;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getResolvedBy() {
        return resolvedBy;
    }

    public void setResolvedBy(String resolvedBy) {
        this.resolvedBy = resolvedBy;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public void addAction(DisposalAction action) {
        this.actionHistory.add(action);
        this.updatedAt = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
    }
}
