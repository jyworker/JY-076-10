package com.iyzipay.disposalcenter.model;

import com.iyzipay.disposalcenter.enums.DisposalStatus;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

public class DisposalAction {

    private String actionId;
    private DisposalStatus fromStatus;
    private DisposalStatus toStatus;
    private String actionType;
    private String actionDetail;
    private String operator;
    private long actionTime;
    private boolean success;
    private String failureReason;

    public DisposalAction() {
        this.actionTime = System.currentTimeMillis();
    }

    public String getActionId() {
        return actionId;
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public DisposalStatus getFromStatus() {
        return fromStatus;
    }

    public void setFromStatus(DisposalStatus fromStatus) {
        this.fromStatus = fromStatus;
    }

    public DisposalStatus getToStatus() {
        return toStatus;
    }

    public void setToStatus(DisposalStatus toStatus) {
        this.toStatus = toStatus;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getActionDetail() {
        return actionDetail;
    }

    public void setActionDetail(String actionDetail) {
        this.actionDetail = actionDetail;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public long getActionTime() {
        return actionTime;
    }

    public void setActionTime(long actionTime) {
        this.actionTime = actionTime;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
    }
}
