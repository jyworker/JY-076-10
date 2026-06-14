package com.iyzipay.disposalcenter.enums;

public enum DisposalStatus {
    PENDING("pending", "待处置"),
    CLASSIFIED("classified", "已分类"),
    ANALYZING("analyzing", "分析中"),
    RETRYING("retrying", "重试中"),
    FIX_SUGGESTED("fix_suggested", "已给出修复建议"),
    MANUAL_INTERVENTION("manual_intervention", "待人工介入"),
    RESOLVED("resolved", "已解决"),
    FAILED("failed", "处置失败"),
    CLOSED("closed", "已关闭");

    private final String code;
    private final String description;

    DisposalStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
