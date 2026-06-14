package com.iyzipay.disposalcenter.enums;

public enum RetryStrategy {
    IMMEDIATE("immediate", "立即重试"),
    EXPONENTIAL_BACKOFF("exponential_backoff", "指数退避重试"),
    FIXED_INTERVAL("fixed_interval", "固定间隔重试"),
    LINEAR_BACKOFF("linear_backoff", "线性退避重试");

    private final String code;
    private final String description;

    RetryStrategy(String code, String description) {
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
