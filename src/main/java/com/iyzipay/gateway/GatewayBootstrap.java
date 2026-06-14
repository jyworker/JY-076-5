package com.iyzipay.gateway;

import com.iyzipay.gateway.config.ConfigCenter;
import com.iyzipay.gateway.config.GatewayPolicy;
import com.iyzipay.gateway.config.MemoryConfigCenter;
import com.iyzipay.gateway.config.PolicyFactory;
import com.iyzipay.gateway.core.ApiGateway;
import com.iyzipay.gateway.resilience.CircuitBreakerRegistry;
import com.iyzipay.gateway.resilience.RateLimiterRegistry;

public class GatewayBootstrap {

    private static volatile boolean initialized = false;
    private static final Object lock = new Object();

    public static void init() {
        if (initialized) {
            return;
        }
        synchronized (lock) {
            if (initialized) {
                return;
            }
            doInit();
            initialized = true;
        }
    }

    private static void doInit() {
        ConfigCenter configCenter = MemoryConfigCenter.getInstance();

        registerDefaultPolicies(configCenter);

        CircuitBreakerRegistry.getInstance().init(configCenter);
        RateLimiterRegistry.getInstance().init(configCenter);
    }

    private static void registerDefaultPolicies(ConfigCenter configCenter) {
        GatewayPolicy paymentPolicy = PolicyFactory.createPaymentPolicy();
        configCenter.addPolicy(paymentPolicy);

        GatewayPolicy paymentDetailPolicy = PolicyFactory.createPaymentDetailPolicy();
        configCenter.addPolicy(paymentDetailPolicy);

        GatewayPolicy reportingTransactionPolicy = PolicyFactory.createReportingPaymentTransactionPolicy();
        configCenter.addPolicy(reportingTransactionPolicy);

        GatewayPolicy reportingDetailPolicy = PolicyFactory.createReportingPaymentDetailPolicy();
        configCenter.addPolicy(reportingDetailPolicy);
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static void reset() {
        synchronized (lock) {
            initialized = false;
        }
    }
}
