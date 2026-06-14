package com.iyzipay.gateway.resilience;

import com.iyzipay.gateway.config.ConfigChangeListener;
import com.iyzipay.gateway.config.GatewayPolicy;
import com.iyzipay.gateway.config.ConfigCenter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiterRegistry implements ConfigChangeListener {

    private final Map<String, RateLimiter> rateLimiterMap = new ConcurrentHashMap<String, RateLimiter>();
    private final ConfigCenter configCenter;

    private static class Holder {
        private static final RateLimiterRegistry INSTANCE = new RateLimiterRegistry();
    }

    public static RateLimiterRegistry getInstance() {
        return Holder.INSTANCE;
    }

    private RateLimiterRegistry() {
        this.configCenter = null;
    }

    public void init(ConfigCenter configCenter) {
        configCenter.addConfigChangeListener(this);
        for (GatewayPolicy policy : configCenter.getAllPolicies()) {
            createOrUpdateRateLimiter(policy);
        }
    }

    public RateLimiter getRateLimiter(String apiName) {
        return rateLimiterMap.get(apiName);
    }

    public RateLimiter getOrCreate(String apiName, GatewayPolicy policy) {
        RateLimiter rateLimiter = rateLimiterMap.get(apiName);
        if (rateLimiter == null) {
            rateLimiter = new RateLimiter(apiName, policy.getRateLimitPolicy());
            RateLimiter existing = rateLimiterMap.putIfAbsent(apiName, rateLimiter);
            if (existing != null) {
                rateLimiter = existing;
            }
        }
        return rateLimiter;
    }

    private void createOrUpdateRateLimiter(GatewayPolicy policy) {
        RateLimiter rateLimiter = rateLimiterMap.get(policy.getApiName());
        if (rateLimiter == null) {
            rateLimiter = new RateLimiter(policy.getApiName(), policy.getRateLimitPolicy());
            rateLimiterMap.put(policy.getApiName(), rateLimiter);
        } else {
            rateLimiter.updatePolicy(policy.getRateLimitPolicy());
        }
    }

    @Override
    public void onPolicyChanged(String apiName, GatewayPolicy oldPolicy, GatewayPolicy newPolicy) {
        createOrUpdateRateLimiter(newPolicy);
    }

    @Override
    public void onPolicyAdded(String apiName, GatewayPolicy newPolicy) {
        createOrUpdateRateLimiter(newPolicy);
    }

    @Override
    public void onPolicyRemoved(String apiName, GatewayPolicy oldPolicy) {
        rateLimiterMap.remove(apiName);
    }
}
