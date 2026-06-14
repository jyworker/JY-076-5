package com.iyzipay.gateway.config;

import java.util.List;

public interface ConfigCenter {

    GatewayPolicy getPolicy(String apiName);

    List<GatewayPolicy> getAllPolicies();

    void updatePolicy(GatewayPolicy policy);

    void addPolicy(GatewayPolicy policy);

    void removePolicy(String apiName);

    void addConfigChangeListener(ConfigChangeListener listener);

    void removeConfigChangeListener(ConfigChangeListener listener);

    void reload();
}
