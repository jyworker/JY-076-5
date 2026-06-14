package com.iyzipay.gateway.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class MemoryConfigCenter implements ConfigCenter {

    private final Map<String, GatewayPolicy> policyMap = new ConcurrentHashMap<String, GatewayPolicy>();
    private final List<ConfigChangeListener> listeners = new ArrayList<ConfigChangeListener>();
    private final AtomicLong versionGenerator = new AtomicLong(0);
    private final Object lock = new Object();

    private static class Holder {
        private static final MemoryConfigCenter INSTANCE = new MemoryConfigCenter();
    }

    public static MemoryConfigCenter getInstance() {
        return Holder.INSTANCE;
    }

    private MemoryConfigCenter() {
    }

    @Override
    public GatewayPolicy getPolicy(String apiName) {
        GatewayPolicy policy = policyMap.get(apiName);
        if (policy != null) {
            return policy.copy();
        }
        return null;
    }

    @Override
    public List<GatewayPolicy> getAllPolicies() {
        List<GatewayPolicy> policies = new ArrayList<GatewayPolicy>();
        for (GatewayPolicy policy : policyMap.values()) {
            policies.add(policy.copy());
        }
        return policies;
    }

    @Override
    public void updatePolicy(GatewayPolicy policy) {
        if (policy == null || policy.getApiName() == null) {
            return;
        }
        synchronized (lock) {
            GatewayPolicy oldPolicy = policyMap.get(policy.getApiName());
            if (oldPolicy == null) {
                addPolicy(policy);
                return;
            }
            long newVersion = versionGenerator.incrementAndGet();
            policy.setVersion(newVersion);
            policyMap.put(policy.getApiName(), policy.copy());
            notifyPolicyChanged(policy.getApiName(), oldPolicy, policy);
        }
    }

    @Override
    public void addPolicy(GatewayPolicy policy) {
        if (policy == null || policy.getApiName() == null) {
            return;
        }
        synchronized (lock) {
            long newVersion = versionGenerator.incrementAndGet();
            policy.setVersion(newVersion);
            GatewayPolicy copy = policy.copy();
            GatewayPolicy oldPolicy = policyMap.put(policy.getApiName(), copy);
            if (oldPolicy != null) {
                notifyPolicyChanged(policy.getApiName(), oldPolicy, copy);
            } else {
                notifyPolicyAdded(policy.getApiName(), copy);
            }
        }
    }

    @Override
    public void removePolicy(String apiName) {
        if (apiName == null) {
            return;
        }
        synchronized (lock) {
            GatewayPolicy oldPolicy = policyMap.remove(apiName);
            if (oldPolicy != null) {
                notifyPolicyRemoved(apiName, oldPolicy);
            }
        }
    }

    @Override
    public void addConfigChangeListener(ConfigChangeListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.add(listener);
            }
        }
    }

    @Override
    public void removeConfigChangeListener(ConfigChangeListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.remove(listener);
            }
        }
    }

    @Override
    public void reload() {
        versionGenerator.incrementAndGet();
    }

    private void notifyPolicyChanged(String apiName, GatewayPolicy oldPolicy, GatewayPolicy newPolicy) {
        List<ConfigChangeListener> snapshot;
        synchronized (listeners) {
            snapshot = new ArrayList<ConfigChangeListener>(listeners);
        }
        for (ConfigChangeListener listener : snapshot) {
            try {
                listener.onPolicyChanged(apiName, oldPolicy, newPolicy);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void notifyPolicyAdded(String apiName, GatewayPolicy newPolicy) {
        List<ConfigChangeListener> snapshot;
        synchronized (listeners) {
            snapshot = new ArrayList<ConfigChangeListener>(listeners);
        }
        for (ConfigChangeListener listener : snapshot) {
            try {
                listener.onPolicyAdded(apiName, newPolicy);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void notifyPolicyRemoved(String apiName, GatewayPolicy oldPolicy) {
        List<ConfigChangeListener> snapshot;
        synchronized (listeners) {
            snapshot = new ArrayList<ConfigChangeListener>(listeners);
        }
        for (ConfigChangeListener listener : snapshot) {
            try {
                listener.onPolicyRemoved(apiName, oldPolicy);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
