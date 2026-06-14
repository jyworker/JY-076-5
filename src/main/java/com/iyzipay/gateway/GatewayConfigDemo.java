package com.iyzipay.gateway;

import com.iyzipay.gateway.config.ConfigCenter;
import com.iyzipay.gateway.config.GatewayPolicy;
import com.iyzipay.gateway.config.MemoryConfigCenter;
import com.iyzipay.gateway.config.RetryPolicy;
import com.iyzipay.gateway.core.ApiGateway;

import java.util.List;

public class GatewayConfigDemo {

    public static void main(String[] args) {
        System.out.println("=== API Gateway Config Center Demo ===");
        System.out.println();

        GatewayBootstrap.init();

        ConfigCenter configCenter = MemoryConfigCenter.getInstance();

        System.out.println("1. List all registered policies:");
        List<GatewayPolicy> policies = configCenter.getAllPolicies();
        for (GatewayPolicy policy : policies) {
            System.out.println("   - " + policy.getApiName() + " (path: " + policy.getPath()
                    + ", version: " + policy.getVersion() + ")");
        }
        System.out.println();

        System.out.println("2. Payment policy - current retry settings:");
        GatewayPolicy paymentPolicy = configCenter.getPolicy("payment");
        System.out.println("   maxRetries: " + paymentPolicy.getRetryPolicy().getMaxRetries());
        System.out.println("   initialDelayMs: " + paymentPolicy.getRetryPolicy().getInitialDelayMs());
        System.out.println("   readTimeoutMs: " + paymentPolicy.getTimeoutPolicy().getReadTimeoutMs());
        System.out.println("   rateLimit: " + paymentPolicy.getRateLimitPolicy().getRequestsPerSecond() + "/s");
        System.out.println("   circuitBreaker: failureThreshold="
                + paymentPolicy.getCircuitBreakerPolicy().getFailureThreshold());
        System.out.println();

        System.out.println("3. Reporting policy - current settings:");
        GatewayPolicy reportingPolicy = configCenter.getPolicy("reporting_payment_transaction");
        System.out.println("   maxRetries: " + reportingPolicy.getRetryPolicy().getMaxRetries());
        System.out.println("   readTimeoutMs: " + reportingPolicy.getTimeoutPolicy().getReadTimeoutMs());
        System.out.println("   rateLimit: " + reportingPolicy.getRateLimitPolicy().getRequestsPerSecond() + "/s");
        System.out.println("   fallback: " + reportingPolicy.getFallbackPolicy().getStrategy());
        System.out.println("   cacheTtlMs: " + reportingPolicy.getFallbackPolicy().getCacheTtlMs());
        System.out.println();

        System.out.println("4. Dynamic update - increase Payment retry count:");
        GatewayPolicy updatedPayment = paymentPolicy.copy();
        RetryPolicy newRetryPolicy = updatedPayment.getRetryPolicy();
        newRetryPolicy.setMaxRetries(5);
        newRetryPolicy.setInitialDelayMs(500);
        updatedPayment.setRetryPolicy(newRetryPolicy);
        updatedPayment.getTimeoutPolicy().setReadTimeoutMs(20000);
        configCenter.updatePolicy(updatedPayment);

        GatewayPolicy paymentAfterUpdate = configCenter.getPolicy("payment");
        System.out.println("   After update - maxRetries: " + paymentAfterUpdate.getRetryPolicy().getMaxRetries());
        System.out.println("   After update - readTimeoutMs: " + paymentAfterUpdate.getTimeoutPolicy().getReadTimeoutMs());
        System.out.println("   Version: " + paymentAfterUpdate.getVersion());
        System.out.println();

        System.out.println("5. Disable rate limiting for payment_detail:");
        GatewayPolicy detailPolicy = configCenter.getPolicy("payment_detail");
        GatewayPolicy updatedDetail = detailPolicy.copy();
        updatedDetail.getRateLimitPolicy().setEnabled(false);
        configCenter.updatePolicy(updatedDetail);
        System.out.println("   rateLimit enabled: "
                + configCenter.getPolicy("payment_detail").getRateLimitPolicy().isEnabled());
        System.out.println();

        System.out.println("6. Circuit breaker settings comparison:");
        System.out.println("   Payment:");
        System.out.println("     - failureThreshold: " + paymentPolicy.getCircuitBreakerPolicy().getFailureThreshold());
        System.out.println("     - waitInOpenState: " + paymentPolicy.getCircuitBreakerPolicy().getWaitDurationInOpenStateMs() + "ms");
        System.out.println("     - slidingWindow: " + paymentPolicy.getCircuitBreakerPolicy().getSlidingWindowSizeMs() + "ms");
        System.out.println("   Reporting:");
        System.out.println("     - failureThreshold: " + reportingPolicy.getCircuitBreakerPolicy().getFailureThreshold());
        System.out.println("     - waitInOpenState: " + reportingPolicy.getCircuitBreakerPolicy().getWaitDurationInOpenStateMs() + "ms");
        System.out.println("     - slidingWindow: " + reportingPolicy.getCircuitBreakerPolicy().getSlidingWindowSizeMs() + "ms");
        System.out.println();

        System.out.println("=== Demo Complete ===");
    }
}
