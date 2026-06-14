package com.iyzipay.disposalcenter;

import com.iyzipay.disposalcenter.circuitbreaker.CircuitBreakerManager;
import com.iyzipay.disposalcenter.config.CircuitBreakerConfig;
import com.iyzipay.disposalcenter.config.RetryConfig;
import com.iyzipay.disposalcenter.enums.DisposalEnvironment;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class EnvironmentManager {

    private final ConcurrentMap<String, TransactionDisposalCenter> environmentCenters;
    private final RetryConfig defaultRetryConfig;
    private final CircuitBreakerConfig defaultCircuitBreakerConfig;

    public EnvironmentManager() {
        this(new RetryConfig(), new CircuitBreakerConfig());
    }

    public EnvironmentManager(RetryConfig defaultRetryConfig, CircuitBreakerConfig defaultCircuitBreakerConfig) {
        this.defaultRetryConfig = defaultRetryConfig;
        this.defaultCircuitBreakerConfig = defaultCircuitBreakerConfig;
        this.environmentCenters = new ConcurrentHashMap<String, TransactionDisposalCenter>();
    }

    public TransactionDisposalCenter getOrCreate(DisposalEnvironment environment) {
        return getOrCreate(environment.getValue());
    }

    public TransactionDisposalCenter getOrCreate(String environmentName) {
        TransactionDisposalCenter center = environmentCenters.get(environmentName);
        if (center == null) {
            DisposalEnvironment env = parseEnvironment(environmentName);
            center = new TransactionDisposalCenter(env, defaultRetryConfig, defaultCircuitBreakerConfig);
            TransactionDisposalCenter existing = environmentCenters.putIfAbsent(environmentName, center);
            if (existing != null) {
                center = existing;
            }
        }
        return center;
    }

    public TransactionDisposalCenter get(String environmentName) {
        return environmentCenters.get(environmentName);
    }

    public TransactionDisposalCenter get(DisposalEnvironment environment) {
        return environmentCenters.get(environment.getValue());
    }

    public TransactionDisposalCenter createWithConfig(String environmentName,
                                                       RetryConfig retryConfig,
                                                       CircuitBreakerConfig circuitBreakerConfig) {
        DisposalEnvironment env = parseEnvironment(environmentName);
        TransactionDisposalCenter center = new TransactionDisposalCenter(env, retryConfig, circuitBreakerConfig);
        TransactionDisposalCenter existing = environmentCenters.putIfAbsent(environmentName, center);
        if (existing != null) {
            return existing;
        }
        return center;
    }

    public void removeEnvironment(String environmentName) {
        environmentCenters.remove(environmentName);
    }

    public void removeEnvironment(DisposalEnvironment environment) {
        environmentCenters.remove(environment.getValue());
    }

    public boolean hasEnvironment(String environmentName) {
        return environmentCenters.containsKey(environmentName);
    }

    public boolean hasEnvironment(DisposalEnvironment environment) {
        return environmentCenters.containsKey(environment.getValue());
    }

    private DisposalEnvironment parseEnvironment(String name) {
        for (DisposalEnvironment env : DisposalEnvironment.values()) {
            if (env.getValue().equalsIgnoreCase(name)) {
                return env;
            }
        }
        return DisposalEnvironment.TEST;
    }

    public int getEnvironmentCount() {
        return environmentCenters.size();
    }
}
