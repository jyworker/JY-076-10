package com.iyzipay.disposalcenter.enums;

public enum RootCauseType {
    SIGNATURE_KEY_MISMATCH("signature_key_mismatch", "签名密钥不匹配", ExceptionCategory.SIGNATURE_VERIFICATION_FAILED),
    SIGNATURE_ALGORITHM_ERROR("signature_algorithm_error", "签名算法错误", ExceptionCategory.SIGNATURE_VERIFICATION_FAILED),
    SIGNATURE_DATA_TAMPERED("signature_data_tampered", "签名数据被篡改", ExceptionCategory.SIGNATURE_VERIFICATION_FAILED),
    SIGNATURE_ENCODING_ISSUE("signature_encoding_issue", "签名编码问题", ExceptionCategory.SIGNATURE_VERIFICATION_FAILED),

    CALLBACK_NETWORK_TIMEOUT("callback_network_timeout", "回调网络超时", ExceptionCategory.CALLBACK_TIMEOUT),
    CALLBACK_SERVICE_UNAVAILABLE("callback_service_unavailable", "回调服务不可用", ExceptionCategory.CALLBACK_TIMEOUT),
    CALLBACK_PROCESSING_DELAY("callback_processing_delay", "回调处理延迟", ExceptionCategory.CALLBACK_TIMEOUT),
    CALLBACK_DNS_FAILURE("callback_dns_failure", "回调DNS解析失败", ExceptionCategory.CALLBACK_TIMEOUT),

    THREE_DS_AUTH_FAILED("three_ds_auth_failed", "3DS认证失败", ExceptionCategory.THREE_DS_FAILED),
    THREE_DS_CARD_NOT_ENROLLED("three_ds_card_not_enrolled", "3DS卡片未 enrolled", ExceptionCategory.THREE_DS_FAILED),
    THREE_DS_TIMEOUT("three_ds_timeout", "3DS超时", ExceptionCategory.THREE_DS_FAILED),
    THREE_DS_BANK_ERROR("three_ds_bank_error", "3DS银行端错误", ExceptionCategory.THREE_DS_FAILED),

    CHARGEBACK_FRAUD("chargeback_fraud", "欺诈拒付", ExceptionCategory.CHANNEL_CHARGEBACK),
    CHARGEBACK_CUSTOMER_DISPUTE("chargeback_customer_dispute", "客户争议拒付", ExceptionCategory.CHANNEL_CHARGEBACK),
    CHARGEBACK_PROCESSING_ERROR("chargeback_processing_error", "处理错误拒付", ExceptionCategory.CHANNEL_CHARGEBACK),
    CHARGEBACK_AUTHORIZATION_ISSUE("chargeback_authorization_issue", "授权问题拒付", ExceptionCategory.CHANNEL_CHARGEBACK);

    private final String code;
    private final String description;
    private final ExceptionCategory category;

    RootCauseType(String code, String description, ExceptionCategory category) {
        this.code = code;
        this.description = description;
        this.category = category;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public ExceptionCategory getCategory() {
        return category;
    }
}
