package com.iyzipay.gateway.resilience;

import com.iyzipay.gateway.config.ConfigChangeListener;
import com.iyzipay.gateway.config.GatewayPolicy;
import com.iyzipay.gateway.config.ConfigCenter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CircuitBreakerRegistry implements ConfigChangeListener {

    private final Map<String, CircuitBreaker> circuitBreakerMap = new ConcurrentHashMap<String, CircuitBreaker>();
    private final ConfigCenter configCenter;

    private static class Holder {
        private static final CircuitBreakerRegistry INSTANCE = new CircuitBreakerRegistry();
    }

    public static CircuitBreakerRegistry getInstance() {
        return Holder.INSTANCE;
    }

    private CircuitBreakerRegistry() {
        this.configCenter = null;
    }

    public void init(ConfigCenter configCenter) {
        configCenter.addConfigChangeListener(this);
        for (GatewayPolicy policy : configCenter.getAllPolicies()) {
            createOrUpdateCircuitBreaker(policy);
        }
    }

    public CircuitBreaker getCircuitBreaker(String apiName) {
        return circuitBreakerMap.get(apiName);
    }

    public CircuitBreaker getOrCreate(String apiName, GatewayPolicy policy) {
        CircuitBreaker circuitBreaker = circuitBreakerMap.get(apiName);
        if (circuitBreaker == null) {
            circuitBreaker = new CircuitBreaker(apiName, policy.getCircuitBreakerPolicy());
            CircuitBreaker existing = circuitBreakerMap.putIfAbsent(apiName, circuitBreaker);
            if (existing != null) {
                circuitBreaker = existing;
            }
        }
        return circuitBreaker;
    }

    private void createOrUpdateCircuitBreaker(GatewayPolicy policy) {
        CircuitBreaker circuitBreaker = circuitBreakerMap.get(policy.getApiName());
        if (circuitBreaker == null) {
            circuitBreaker = new CircuitBreaker(policy.getApiName(), policy.getCircuitBreakerPolicy());
            circuitBreakerMap.put(policy.getApiName(), circuitBreaker);
        } else {
            circuitBreaker.updatePolicy(policy.getCircuitBreakerPolicy());
        }
    }

    @Override
    public void onPolicyChanged(String apiName, GatewayPolicy oldPolicy, GatewayPolicy newPolicy) {
        createOrUpdateCircuitBreaker(newPolicy);
    }

    @Override
    public void onPolicyAdded(String apiName, GatewayPolicy newPolicy) {
        createOrUpdateCircuitBreaker(newPolicy);
    }

    @Override
    public void onPolicyRemoved(String apiName, GatewayPolicy oldPolicy) {
        circuitBreakerMap.remove(apiName);
    }
}
