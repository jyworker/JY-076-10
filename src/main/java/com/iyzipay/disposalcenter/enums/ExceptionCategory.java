package com.iyzipay.disposalcenter.enums;

public enum ExceptionCategory {
    SIGNATURE_VERIFICATION_FAILED("signature_verification_failed", "签名校验失败"),
    CALLBACK_TIMEOUT("callback_timeout", "回调超时"),
    THREE_DS_FAILED("three_ds_failed", "3DS失败"),
    CHANNEL_CHARGEBACK("channel_chargeback", "渠道拒付"),
    UNKNOWN("unknown", "未知异常");

    private final String code;
    private final String description;

    ExceptionCategory(String code, String description) {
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
