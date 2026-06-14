package com.iyzipay.gateway.config;

public interface ConfigChangeListener {

    void onPolicyChanged(String apiName, GatewayPolicy oldPolicy, GatewayPolicy newPolicy);

    void onPolicyAdded(String apiName, GatewayPolicy newPolicy);

    void onPolicyRemoved(String apiName, GatewayPolicy oldPolicy);
}
