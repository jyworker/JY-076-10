package com.iyzipay.disposalcenter.engine;

import com.iyzipay.disposalcenter.enums.RootCauseType;
import com.iyzipay.disposalcenter.model.FixSuggestion;
import com.iyzipay.disposalcenter.model.TransactionExceptionEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FixSuggestionEngine {

    private final Map<RootCauseType, FixSuggestion> suggestionRegistry;

    public FixSuggestionEngine() {
        this.suggestionRegistry = new HashMap<RootCauseType, FixSuggestion>();
        initializeSuggestions();
    }

    private void initializeSuggestions() {
        registerSignatureSuggestions();
        registerCallbackSuggestions();
        registerThreeDSSuggestions();
        registerChargebackSuggestions();
    }

    private void registerSignatureSuggestions() {
        FixSuggestion keyMismatch = createSuggestion(
                RootCauseType.SIGNATURE_KEY_MISMATCH,
                "签名密钥不匹配修复",
                "检测到API密钥或密钥配置错误，导致签名验证失败",
                "HIGH",
                true,
                "verify-api-credentials",
                15
        );
        keyMismatch.addStep("验证 API Key 和 Secret Key 是否正确配置");
        keyMismatch.addStep("检查当前环境是否与密钥匹配（沙箱/生产）");
        keyMismatch.addStep("确认密钥是否已过期或被吊销");
        keyMismatch.addStep("重新生成密钥并更新配置");
        suggestionRegistry.put(RootCauseType.SIGNATURE_KEY_MISMATCH, keyMismatch);

        FixSuggestion algorithmError = createSuggestion(
                RootCauseType.SIGNATURE_ALGORITHM_ERROR,
                "签名算法错误修复",
                "使用的签名算法与服务端不匹配",
                "MEDIUM",
                true,
                "use-recommended-algorithm",
                10
        );
        algorithmError.addStep("确认使用 SHA256withRSA 签名算法");
        algorithmError.addStep("检查签名算法配置是否与文档一致");
        algorithmError.addStep("更新签名算法为推荐版本");
        suggestionRegistry.put(RootCauseType.SIGNATURE_ALGORITHM_ERROR, algorithmError);

        FixSuggestion dataTampered = createSuggestion(
                RootCauseType.SIGNATURE_DATA_TAMPERED,
                "签名数据被篡改修复",
                "请求数据在传输过程中可能被修改",
                "HIGH",
                false,
                null,
                30
        );
        dataTampered.addStep("检查请求参数是否被中间件修改");
        dataTampered.addStep("验证请求参数的完整性");
        dataTampered.addStep("排查是否存在中间人攻击风险");
        dataTampered.addStep("联系安全团队进行深入分析");
        suggestionRegistry.put(RootCauseType.SIGNATURE_DATA_TAMPERED, dataTampered);

        FixSuggestion encodingIssue = createSuggestion(
                RootCauseType.SIGNATURE_ENCODING_ISSUE,
                "签名编码问题修复",
                "签名计算时使用的字符编码不正确",
                "LOW",
                true,
                "fix-encoding-utf8",
                5
        );
        encodingIssue.addStep("确认使用 UTF-8 编码");
        encodingIssue.addStep("检查 Base64 编码是否正确");
        encodingIssue.addStep("验证请求体编码与签名编码一致性");
        suggestionRegistry.put(RootCauseType.SIGNATURE_ENCODING_ISSUE, encodingIssue);
    }

    private void registerCallbackSuggestions() {
        FixSuggestion networkTimeout = createSuggestion(
                RootCauseType.CALLBACK_NETWORK_TIMEOUT,
                "回调网络超时修复",
                "回调请求因网络问题超时",
                "MEDIUM",
                true,
                "retry-with-backoff",
                5
        );
        networkTimeout.addStep("检查网络连接状态");
        networkTimeout.addStep("验证回调地址是否可达");
        networkTimeout.addStep("使用指数退避策略重试");
        networkTimeout.addStep("考虑增加超时时间配置");
        suggestionRegistry.put(RootCauseType.CALLBACK_NETWORK_TIMEOUT, networkTimeout);

        FixSuggestion serviceUnavailable = createSuggestion(
                RootCauseType.CALLBACK_SERVICE_UNAVAILABLE,
                "回调服务不可用修复",
                "回调目标服务暂时不可用",
                "HIGH",
                true,
                "retry-after-delay",
                10
        );
        serviceUnavailable.addStep("检查回调服务健康状态");
        serviceUnavailable.addStep("确认服务是否在维护中");
        serviceUnavailable.addStep("等待服务恢复后重试");
        serviceUnavailable.addStep("配置备用回调地址");
        suggestionRegistry.put(RootCauseType.CALLBACK_SERVICE_UNAVAILABLE, serviceUnavailable);

        FixSuggestion processingDelay = createSuggestion(
                RootCauseType.CALLBACK_PROCESSING_DELAY,
                "回调处理延迟修复",
                "回调处理耗时超过预期",
                "LOW",
                false,
                null,
                20
        );
        processingDelay.addStep("分析回调处理性能瓶颈");
        processingDelay.addStep("优化处理逻辑，减少耗时");
        processingDelay.addStep("考虑异步处理回调");
        suggestionRegistry.put(RootCauseType.CALLBACK_PROCESSING_DELAY, processingDelay);

        FixSuggestion dnsFailure = createSuggestion(
                RootCauseType.CALLBACK_DNS_FAILURE,
                "回调DNS解析失败修复",
                "回调地址的DNS解析失败",
                "MEDIUM",
                true,
                "verify-dns-config",
                10
        );
        dnsFailure.addStep("验证回调域名是否正确");
        dnsFailure.addStep("检查DNS服务器配置");
        dnsFailure.addStep("尝试使用IP地址替代域名");
        dnsFailure.addStep("配置DNS缓存策略");
        suggestionRegistry.put(RootCauseType.CALLBACK_DNS_FAILURE, dnsFailure);
    }

    private void registerThreeDSSuggestions() {
        FixSuggestion authFailed = createSuggestion(
                RootCauseType.THREE_DS_AUTH_FAILED,
                "3DS认证失败修复",
                "持卡人3DS安全认证失败",
                "MEDIUM",
                false,
                null,
                30
        );
        authFailed.addStep("引导持卡人重新进行3DS认证");
        authFailed.addStep("确认持卡人信息是否正确");
        authFailed.addStep("建议持卡人联系发卡行确认");
        suggestionRegistry.put(RootCauseType.THREE_DS_AUTH_FAILED, authFailed);

        FixSuggestion cardNotEnrolled = createSuggestion(
                RootCauseType.THREE_DS_CARD_NOT_ENROLLED,
                "3DS卡片未注册修复",
                "银行卡片未开通3DS安全服务",
                "LOW",
                false,
                null,
                15
        );
        cardNotEnrolled.addStep("提示持卡人卡片不支持3DS");
        cardNotEnrolled.addStep("建议持卡人联系发卡行开通3DS");
        cardNotEnrolled.addStep("考虑使用无3DS支付方式");
        suggestionRegistry.put(RootCauseType.THREE_DS_CARD_NOT_ENROLLED, cardNotEnrolled);

        FixSuggestion timeout = createSuggestion(
                RootCauseType.THREE_DS_TIMEOUT,
                "3DS超时修复",
                "3DS认证过程超时",
                "MEDIUM",
                true,
                "retry-threeds",
                5
        );
        timeout.addStep("延长3DS认证超时时间");
        timeout.addStep("优化持卡人操作提示，加快认证流程");
        timeout.addStep("使用更快的3DS版本（2.2+）");
        suggestionRegistry.put(RootCauseType.THREE_DS_TIMEOUT, timeout);

        FixSuggestion bankError = createSuggestion(
                RootCauseType.THREE_DS_BANK_ERROR,
                "3DS银行端错误修复",
                "发卡行3DS服务出现错误",
                "HIGH",
                false,
                null,
                60
        );
        bankError.addStep("记录错误信息，稍后重试");
        bankError.addStep("建议持卡人使用其他银行卡");
        bankError.addStep("联系渠道方确认银行状态");
        suggestionRegistry.put(RootCauseType.THREE_DS_BANK_ERROR, bankError);
    }

    private void registerChargebackSuggestions() {
        FixSuggestion fraud = createSuggestion(
                RootCauseType.CHARGEBACK_FRAUD,
                "欺诈拒付处理",
                "交易被标记为欺诈导致拒付",
                "CRITICAL",
                false,
                null,
                120
        );
        fraud.addStep("立即冻结相关账户和交易");
        fraud.addStep("收集交易证据和用户行为数据");
        fraud.addStep("提交抗辩材料给支付渠道");
        fraud.addStep("加强风控规则，防止类似欺诈");
        suggestionRegistry.put(RootCauseType.CHARGEBACK_FRAUD, fraud);

        FixSuggestion customerDispute = createSuggestion(
                RootCauseType.CHARGEBACK_CUSTOMER_DISPUTE,
                "客户争议拒付处理",
                "客户对交易有争议发起拒付",
                "MEDIUM",
                false,
                null,
                60
        );
        customerDispute.addStep("联系客户了解争议原因");
        customerDispute.addStep("提供退款或换货解决方案");
        customerDispute.addStep("收集交易凭证准备抗辩");
        customerDispute.addStep("优化产品描述和购买流程");
        suggestionRegistry.put(RootCauseType.CHARGEBACK_CUSTOMER_DISPUTE, customerDispute);

        FixSuggestion processingError = createSuggestion(
                RootCauseType.CHARGEBACK_PROCESSING_ERROR,
                "处理错误拒付处理",
                "系统处理错误导致的拒付",
                "HIGH",
                true,
                "fix-processing-error",
                30
        );
        processingError.addStep("检查交易处理流程");
        processingError.addStep("定位错误原因并修复");
        processingError.addStep("重新处理受影响交易");
        processingError.addStep("加强测试防止同类问题");
        suggestionRegistry.put(RootCauseType.CHARGEBACK_PROCESSING_ERROR, processingError);

        FixSuggestion authIssue = createSuggestion(
                RootCauseType.CHARGEBACK_AUTHORIZATION_ISSUE,
                "授权问题拒付处理",
                "交易授权存在问题导致拒付",
                "HIGH",
                false,
                null,
                45
        );
        authIssue.addStep("核实授权记录是否完整");
        authIssue.addStep("检查授权金额与交易金额是否一致");
        authIssue.addStep("提交授权证明材料");
        authIssue.addStep("优化授权流程");
        suggestionRegistry.put(RootCauseType.CHARGEBACK_AUTHORIZATION_ISSUE, authIssue);
    }

    private FixSuggestion createSuggestion(RootCauseType rootCause, String title, String description,
                                           String severity, boolean autoFixable, String autoFixCommand,
                                           int estimatedMinutes) {
        FixSuggestion suggestion = new FixSuggestion();
        suggestion.setSuggestionId(UUID.randomUUID().toString());
        suggestion.setRootCauseCode(rootCause.getCode());
        suggestion.setTitle(title);
        suggestion.setDescription(description);
        suggestion.setSeverity(severity);
        suggestion.setAutoFixable(autoFixable);
        suggestion.setAutoFixCommand(autoFixCommand);
        suggestion.setEstimatedResolutionMinutes(estimatedMinutes);
        return suggestion;
    }

    public FixSuggestion getSuggestion(RootCauseType rootCause) {
        if (rootCause == null) {
            return null;
        }
        return suggestionRegistry.get(rootCause);
    }

    public FixSuggestion generateSuggestion(TransactionExceptionEvent event, RootCauseType rootCause) {
        FixSuggestion baseSuggestion = getSuggestion(rootCause);
        if (baseSuggestion == null) {
            return null;
        }

        FixSuggestion suggestion = new FixSuggestion();
        suggestion.setSuggestionId(UUID.randomUUID().toString());
        suggestion.setRootCauseCode(rootCause.getCode());
        suggestion.setTitle(baseSuggestion.getTitle());
        suggestion.setDescription(baseSuggestion.getDescription());
        suggestion.setSeverity(baseSuggestion.getSeverity());
        suggestion.setAutoFixable(baseSuggestion.isAutoFixable());
        suggestion.setAutoFixCommand(baseSuggestion.getAutoFixCommand());
        suggestion.setEstimatedResolutionMinutes(baseSuggestion.getEstimatedResolutionMinutes());
        suggestion.setSteps(baseSuggestion.getSteps());

        return suggestion;
    }

    public void registerCustomSuggestion(RootCauseType rootCause, FixSuggestion suggestion) {
        if (rootCause != null && suggestion != null) {
            suggestionRegistry.put(rootCause, suggestion);
        }
    }
}
