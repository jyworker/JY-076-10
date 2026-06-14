package com.iyzipay.disposalcenter.classifier;

import com.iyzipay.disposalcenter.enums.ExceptionCategory;
import com.iyzipay.disposalcenter.enums.RootCauseType;
import com.iyzipay.disposalcenter.model.TransactionExceptionEvent;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class RootCauseClassifier {

    private static final Pattern SIGNATURE_KEY_PATTERN = Pattern.compile("(?i)(invalid.*key|wrong.*secret|key.*mismatch|api.*key.*invalid)");
    private static final Pattern SIGNATURE_ALGORITHM_PATTERN = Pattern.compile("(?i)(algorithm|sha|rsa|md5|hash.*error|signature.*algorithm)");
    private static final Pattern SIGNATURE_ENCODING_PATTERN = Pattern.compile("(?i)(encoding|base64|charset|utf|encode.*error)");
    private static final Pattern SIGNATURE_GENERAL_PATTERN = Pattern.compile("(?i)(signature|sign|hash|verification|integrity)");

    private static final Pattern TIMEOUT_PATTERN = Pattern.compile("(?i)(timeout|timed out|connection.*timeout|read.*timeout|socket.*timeout)");
    private static final Pattern NETWORK_PATTERN = Pattern.compile("(?i)(network.*error|connection.*refused|connection.*reset|no.*route)");
    private static final Pattern DNS_PATTERN = Pattern.compile("(?i)(dns|unknown.*host|hostname|resolv)");
    private static final Pattern UNAVAILABLE_PATTERN = Pattern.compile("(?i)(503|service.*unavailable|unavailable|temporarily.*unavailable)");
    private static final Pattern DELAY_PATTERN = Pattern.compile("(?i)(processing.*delay|slow.*response|latency.*high)");
    private static final Pattern CALLBACK_GENERAL_PATTERN = Pattern.compile("(?i)(callback.*fail|callback.*error)");

    private static final Pattern THREEDS_GENERAL_PATTERN = Pattern.compile("(?i)(3ds|3d.*secure|threeds|three.*ds)");
    private static final Pattern THREEDS_AUTH_PATTERN = Pattern.compile("(?i)(3ds.*auth|three.*ds.*fail|authentication.*failed|3d.*secure.*failed)");
    private static final Pattern THREEDS_ENROLL_PATTERN = Pattern.compile("(?i)(not.*enrolled|enroll.*fail|card.*not.*support.*3ds)");
    private static final Pattern THREEDS_TIMEOUT_PATTERN = Pattern.compile("(?i)(3ds.*timeout|three.*ds.*timeout|acs.*timeout)");
    private static final Pattern THREEDS_BANK_PATTERN = Pattern.compile("(?i)(bank.*error|issuer.*error|acs.*error|bank.*unavailable)");

    private static final Pattern CHARGEBACK_GENERAL_PATTERN = Pattern.compile("(?i)(chargeback|拒付|dispute)");
    private static final Pattern CHARGEBACK_FRAUD_PATTERN = Pattern.compile("(?i)(fraud|fraudulent|unauthorized|stolen.*card|counterfeit)");
    private static final Pattern CHARGEBACK_DISPUTE_PATTERN = Pattern.compile("(?i)(dispute|customer.*complaint|not.*as.*described|goods.*not.*received)");
    private static final Pattern CHARGEBACK_PROCESSING_PATTERN = Pattern.compile("(?i)(processing.*error|duplicate.*charge|incorrect.*amount|technical.*error)");
    private static final Pattern CHARGEBACK_AUTH_PATTERN = Pattern.compile("(?i)(authorization.*decline|no.*authorization|auth.*fail|insufficient.*funds)");

    public RootCauseClassifier() {
    }

    public ExceptionCategory classifyCategory(TransactionExceptionEvent event) {
        if (event == null) {
            return ExceptionCategory.UNKNOWN;
        }

        String errorMessage = StringUtils.defaultString(event.getErrorMessage());
        String errorCode = StringUtils.defaultString(event.getErrorCode());
        String combined = errorMessage + " " + errorCode;

        if (isSignatureVerificationFailure(combined, event)) {
            return ExceptionCategory.SIGNATURE_VERIFICATION_FAILED;
        }
        if (isThreeDSFailure(combined, event)) {
            return ExceptionCategory.THREE_DS_FAILED;
        }
        if (isCallbackTimeout(combined, event)) {
            return ExceptionCategory.CALLBACK_TIMEOUT;
        }
        if (isChannelChargeback(combined, event)) {
            return ExceptionCategory.CHANNEL_CHARGEBACK;
        }

        return ExceptionCategory.UNKNOWN;
    }

    public RootCauseType classifyRootCause(TransactionExceptionEvent event) {
        if (event == null) {
            return null;
        }

        ExceptionCategory category = classifyCategory(event);
        String errorMessage = StringUtils.defaultString(event.getErrorMessage());
        String errorCode = StringUtils.defaultString(event.getErrorCode());
        String combined = errorMessage + " " + errorCode;

        switch (category) {
            case SIGNATURE_VERIFICATION_FAILED:
                return classifySignatureRootCause(combined, event);
            case CALLBACK_TIMEOUT:
                return classifyCallbackRootCause(combined, event);
            case THREE_DS_FAILED:
                return classifyThreeDSRootCause(combined, event);
            case CHANNEL_CHARGEBACK:
                return classifyChargebackRootCause(combined, event);
            default:
                return null;
        }
    }

    private boolean isSignatureVerificationFailure(String text, TransactionExceptionEvent event) {
        if (event.getCategory() == ExceptionCategory.SIGNATURE_VERIFICATION_FAILED) {
            return true;
        }
        return SIGNATURE_GENERAL_PATTERN.matcher(text).find();
    }

    private boolean isCallbackTimeout(String text, TransactionExceptionEvent event) {
        if (event.getCategory() == ExceptionCategory.CALLBACK_TIMEOUT) {
            return true;
        }
        return TIMEOUT_PATTERN.matcher(text).find()
                || NETWORK_PATTERN.matcher(text).find()
                || DNS_PATTERN.matcher(text).find()
                || CALLBACK_GENERAL_PATTERN.matcher(text).find();
    }

    private boolean isThreeDSFailure(String text, TransactionExceptionEvent event) {
        if (event.getCategory() == ExceptionCategory.THREE_DS_FAILED) {
            return true;
        }
        return THREEDS_GENERAL_PATTERN.matcher(text).find();
    }

    private boolean isChannelChargeback(String text, TransactionExceptionEvent event) {
        if (event.getCategory() == ExceptionCategory.CHANNEL_CHARGEBACK) {
            return true;
        }
        return CHARGEBACK_GENERAL_PATTERN.matcher(text).find();
    }

    private RootCauseType classifySignatureRootCause(String text, TransactionExceptionEvent event) {
        if (SIGNATURE_KEY_PATTERN.matcher(text).find()) {
            return RootCauseType.SIGNATURE_KEY_MISMATCH;
        }
        if (SIGNATURE_ALGORITHM_PATTERN.matcher(text).find()) {
            return RootCauseType.SIGNATURE_ALGORITHM_ERROR;
        }
        if (SIGNATURE_ENCODING_PATTERN.matcher(text).find()) {
            return RootCauseType.SIGNATURE_ENCODING_ISSUE;
        }
        return RootCauseType.SIGNATURE_DATA_TAMPERED;
    }

    private RootCauseType classifyCallbackRootCause(String text, TransactionExceptionEvent event) {
        if (DNS_PATTERN.matcher(text).find()) {
            return RootCauseType.CALLBACK_DNS_FAILURE;
        }
        if (UNAVAILABLE_PATTERN.matcher(text).find()) {
            return RootCauseType.CALLBACK_SERVICE_UNAVAILABLE;
        }
        if (DELAY_PATTERN.matcher(text).find()) {
            return RootCauseType.CALLBACK_PROCESSING_DELAY;
        }
        if (TIMEOUT_PATTERN.matcher(text).find() || NETWORK_PATTERN.matcher(text).find()) {
            return RootCauseType.CALLBACK_NETWORK_TIMEOUT;
        }
        return RootCauseType.CALLBACK_NETWORK_TIMEOUT;
    }

    private RootCauseType classifyThreeDSRootCause(String text, TransactionExceptionEvent event) {
        if (THREEDS_ENROLL_PATTERN.matcher(text).find()) {
            return RootCauseType.THREE_DS_CARD_NOT_ENROLLED;
        }
        if (THREEDS_TIMEOUT_PATTERN.matcher(text).find()) {
            return RootCauseType.THREE_DS_TIMEOUT;
        }
        if (THREEDS_BANK_PATTERN.matcher(text).find()) {
            return RootCauseType.THREE_DS_BANK_ERROR;
        }
        if (THREEDS_AUTH_PATTERN.matcher(text).find()) {
            return RootCauseType.THREE_DS_AUTH_FAILED;
        }
        return RootCauseType.THREE_DS_AUTH_FAILED;
    }

    private RootCauseType classifyChargebackRootCause(String text, TransactionExceptionEvent event) {
        if (CHARGEBACK_FRAUD_PATTERN.matcher(text).find()) {
            return RootCauseType.CHARGEBACK_FRAUD;
        }
        if (CHARGEBACK_DISPUTE_PATTERN.matcher(text).find()) {
            return RootCauseType.CHARGEBACK_CUSTOMER_DISPUTE;
        }
        if (CHARGEBACK_PROCESSING_PATTERN.matcher(text).find()) {
            return RootCauseType.CHARGEBACK_PROCESSING_ERROR;
        }
        if (CHARGEBACK_AUTH_PATTERN.matcher(text).find()) {
            return RootCauseType.CHARGEBACK_AUTHORIZATION_ISSUE;
        }
        return RootCauseType.CHARGEBACK_CUSTOMER_DISPUTE;
    }

    public List<RootCauseType> getRootCausesByCategory(ExceptionCategory category) {
        List<RootCauseType> result = new ArrayList<RootCauseType>();
        for (RootCauseType rootCause : RootCauseType.values()) {
            if (rootCause.getCategory() == category) {
                result.add(rootCause);
            }
        }
        return result;
    }
}
