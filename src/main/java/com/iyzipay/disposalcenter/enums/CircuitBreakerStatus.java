package com.iyzipay.disposalcenter.enums;

public enum CircuitBreakerStatus {
    CLOSED("closed", "关闭状态，正常请求"),
    OPEN("open", "打开状态，熔断中"),
    HALF_OPEN("half_open", "半开状态，探测恢复");

    private final String code;
    private final String description;

    CircuitBreakerStatus(String code, String description) {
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
