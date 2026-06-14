package com.iyzipay.disposalcenter.enums;

public enum DisposalEnvironment {
    SANDBOX("sandbox"),
    TEST("test"),
    PRODUCTION("production");

    private final String value;

    DisposalEnvironment(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
