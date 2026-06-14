package com.iyzipay.disposalcenter.circuitbreaker;

import com.iyzipay.disposalcenter.config.CircuitBreakerConfig;
import com.iyzipay.disposalcenter.enums.CircuitBreakerStatus;
import com.iyzipay.disposalcenter.enums.DisposalEnvironment;
import com.iyzipay.disposalcenter.enums.ExceptionCategory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class CircuitBreakerManager {

    private final ConcurrentMap<String, RiskCircuitBreaker> circuitBreakers;
    private final CircuitBreakerConfig defaultConfig;
    private final DisposalEnvironment environment;

    public CircuitBreakerManager(DisposalEnvironment environment) {
        this(environment, new CircuitBreakerConfig());
    }

    public CircuitBreakerManager(DisposalEnvironment environment, CircuitBreakerConfig defaultConfig) {
        this.environment = environment;
        this.defaultConfig = defaultConfig;
        this.circuitBreakers = new ConcurrentHashMap<String, RiskCircuitBreaker>();
    }

    public RiskCircuitBreaker getOrCreate(String name, ExceptionCategory category) {
        String key = buildKey(name, category);
        RiskCircuitBreaker breaker = circuitBreakers.get(key);
        if (breaker == null) {
            breaker = new RiskCircuitBreaker(name, category, defaultConfig);
            RiskCircuitBreaker existing = circuitBreakers.putIfAbsent(key, breaker);
            if (existing != null) {
                breaker = existing;
            }
        }
        return breaker;
    }

    public RiskCircuitBreaker getOrCreate(String name, ExceptionCategory category, CircuitBreakerConfig config) {
        String key = buildKey(name, category);
        RiskCircuitBreaker breaker = circuitBreakers.get(key);
        if (breaker == null) {
            breaker = new RiskCircuitBreaker(name, category, config);
            RiskCircuitBreaker existing = circuitBreakers.putIfAbsent(key, breaker);
            if (existing != null) {
                breaker = existing;
            }
        }
        return breaker;
    }

    public RiskCircuitBreaker get(String name, ExceptionCategory category) {
        return circuitBreakers.get(buildKey(name, category));
    }

    public boolean allowRequest(String name, ExceptionCategory category) {
        RiskCircuitBreaker breaker = get(name, category);
        if (breaker == null) {
            return true;
        }
        return breaker.allowRequest();
    }

    public void recordSuccess(String name, ExceptionCategory category, long durationMs) {
        RiskCircuitBreaker breaker = getOrCreate(name, category);
        breaker.recordSuccess(durationMs);
    }

    public void recordFailure(String name, ExceptionCategory category, long durationMs, ExceptionCategory failureCategory) {
        RiskCircuitBreaker breaker = getOrCreate(name, category);
        breaker.recordFailure(durationMs, failureCategory);
    }

    public CircuitBreakerStatus getStatus(String name, ExceptionCategory category) {
        RiskCircuitBreaker breaker = get(name, category);
        if (breaker == null) {
            return CircuitBreakerStatus.CLOSED;
        }
        return breaker.getStatus();
    }

    public List<RiskCircuitBreaker> getAllCircuitBreakers() {
        return new ArrayList<RiskCircuitBreaker>(circuitBreakers.values());
    }

    public List<RiskCircuitBreaker> getOpenCircuitBreakers() {
        List<RiskCircuitBreaker> openBreakers = new ArrayList<RiskCircuitBreaker>();
        for (RiskCircuitBreaker breaker : circuitBreakers.values()) {
            if (breaker.getStatus() == CircuitBreakerStatus.OPEN) {
                openBreakers.add(breaker);
            }
        }
        return openBreakers;
    }

    public void reset(String name, ExceptionCategory category) {
        String key = buildKey(name, category);
        RiskCircuitBreaker breaker = circuitBreakers.remove(key);
    }

    public void resetAll() {
        circuitBreakers.clear();
    }

    private String buildKey(String name, ExceptionCategory category) {
        return environment.getValue() + ":" + name + ":" + category.getCode();
    }

    public DisposalEnvironment getEnvironment() {
        return environment;
    }

    public CircuitBreakerConfig getDefaultConfig() {
        return defaultConfig;
    }
}
