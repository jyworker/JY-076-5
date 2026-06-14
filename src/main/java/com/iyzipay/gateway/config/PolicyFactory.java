package com.iyzipay.gateway.config;

public class PolicyFactory {

    public static GatewayPolicy createPaymentPolicy() {
        GatewayPolicy policy = new GatewayPolicy("payment", "/payment/auth");
        policy.setEnabled(true);

        TimeoutPolicy timeout = new TimeoutPolicy();
        timeout.setConnectTimeoutMs(3000);
        timeout.setReadTimeoutMs(15000);
        timeout.setEnabled(true);
        policy.setTimeoutPolicy(timeout);

        RetryPolicy retry = new RetryPolicy();
        retry.setEnabled(true);
        retry.setMaxRetries(2);
        retry.setInitialDelayMs(200);
        retry.setMaxDelayMs(2000);
        retry.setBackoffMultiplier(2.0);
        java.util.List<Integer> retryStatusCodes = new java.util.ArrayList<Integer>();
        retryStatusCodes.add(502);
        retryStatusCodes.add(503);
        retryStatusCodes.add(504);
        retry.setRetryableStatusCodes(retryStatusCodes);
        policy.setRetryPolicy(retry);

        CircuitBreakerPolicy circuitBreaker = new CircuitBreakerPolicy();
        circuitBreaker.setEnabled(true);
        circuitBreaker.setFailureThreshold(10);
        circuitBreaker.setFailureThresholdPercentage(60);
        circuitBreaker.setWaitDurationInOpenStateMs(10000);
        circuitBreaker.setPermittedCallsInHalfOpenState(2);
        circuitBreaker.setSlidingWindowSizeMs(30000);
        circuitBreaker.setMinimumNumberOfCalls(5);
        java.util.List<Integer> cbStatusCodes = new java.util.ArrayList<Integer>();
        cbStatusCodes.add(500);
        cbStatusCodes.add(502);
        cbStatusCodes.add(503);
        cbStatusCodes.add(504);
        circuitBreaker.setFailureStatusCodes(cbStatusCodes);
        policy.setCircuitBreakerPolicy(circuitBreaker);

        RateLimitPolicy rateLimit = new RateLimitPolicy();
        rateLimit.setEnabled(true);
        rateLimit.setAlgorithm(RateLimitPolicy.Algorithm.TOKEN_BUCKET);
        rateLimit.setRequestsPerSecond(50);
        rateLimit.setBurstCapacity(100);
        policy.setRateLimitPolicy(rateLimit);

        FallbackPolicy fallback = new FallbackPolicy();
        fallback.setEnabled(false);
        fallback.setStrategy(FallbackPolicy.FallbackStrategy.NONE);
        policy.setFallbackPolicy(fallback);

        return policy;
    }

    public static GatewayPolicy createPaymentDetailPolicy() {
        GatewayPolicy policy = new GatewayPolicy("payment_detail", "/payment/detail");
        policy.setEnabled(true);

        TimeoutPolicy timeout = new TimeoutPolicy();
        timeout.setConnectTimeoutMs(3000);
        timeout.setReadTimeoutMs(10000);
        timeout.setEnabled(true);
        policy.setTimeoutPolicy(timeout);

        RetryPolicy retry = new RetryPolicy();
        retry.setEnabled(true);
        retry.setMaxRetries(3);
        retry.setInitialDelayMs(100);
        retry.setMaxDelayMs(1000);
        retry.setBackoffMultiplier(1.5);
        java.util.List<Integer> retryStatusCodes = new java.util.ArrayList<Integer>();
        retryStatusCodes.add(502);
        retryStatusCodes.add(503);
        retryStatusCodes.add(504);
        retry.setRetryableStatusCodes(retryStatusCodes);
        policy.setRetryPolicy(retry);

        CircuitBreakerPolicy circuitBreaker = new CircuitBreakerPolicy();
        circuitBreaker.setEnabled(true);
        circuitBreaker.setFailureThreshold(15);
        circuitBreaker.setFailureThresholdPercentage(50);
        circuitBreaker.setWaitDurationInOpenStateMs(15000);
        circuitBreaker.setPermittedCallsInHalfOpenState(3);
        circuitBreaker.setSlidingWindowSizeMs(60000);
        circuitBreaker.setMinimumNumberOfCalls(10);
        policy.setCircuitBreakerPolicy(circuitBreaker);

        RateLimitPolicy rateLimit = new RateLimitPolicy();
        rateLimit.setEnabled(true);
        rateLimit.setAlgorithm(RateLimitPolicy.Algorithm.TOKEN_BUCKET);
        rateLimit.setRequestsPerSecond(100);
        rateLimit.setBurstCapacity(200);
        policy.setRateLimitPolicy(rateLimit);

        FallbackPolicy fallback = new FallbackPolicy();
        fallback.setEnabled(true);
        fallback.setStrategy(FallbackPolicy.FallbackStrategy.RETURN_CACHED);
        fallback.setCacheTtlMs(300000);
        policy.setFallbackPolicy(fallback);

        return policy;
    }

    public static GatewayPolicy createReportingPaymentTransactionPolicy() {
        GatewayPolicy policy = new GatewayPolicy("reporting_payment_transaction", "/v2/reporting/payment/transactions");
        policy.setEnabled(true);

        TimeoutPolicy timeout = new TimeoutPolicy();
        timeout.setConnectTimeoutMs(5000);
        timeout.setReadTimeoutMs(60000);
        timeout.setEnabled(true);
        policy.setTimeoutPolicy(timeout);

        RetryPolicy retry = new RetryPolicy();
        retry.setEnabled(true);
        retry.setMaxRetries(5);
        retry.setInitialDelayMs(500);
        retry.setMaxDelayMs(5000);
        retry.setBackoffMultiplier(2.0);
        java.util.List<Integer> retryStatusCodes = new java.util.ArrayList<Integer>();
        retryStatusCodes.add(500);
        retryStatusCodes.add(502);
        retryStatusCodes.add(503);
        retryStatusCodes.add(504);
        retry.setRetryableStatusCodes(retryStatusCodes);
        policy.setRetryPolicy(retry);

        CircuitBreakerPolicy circuitBreaker = new CircuitBreakerPolicy();
        circuitBreaker.setEnabled(true);
        circuitBreaker.setFailureThreshold(20);
        circuitBreaker.setFailureThresholdPercentage(40);
        circuitBreaker.setWaitDurationInOpenStateMs(60000);
        circuitBreaker.setPermittedCallsInHalfOpenState(5);
        circuitBreaker.setSlidingWindowSizeMs(120000);
        circuitBreaker.setMinimumNumberOfCalls(20);
        policy.setCircuitBreakerPolicy(circuitBreaker);

        RateLimitPolicy rateLimit = new RateLimitPolicy();
        rateLimit.setEnabled(true);
        rateLimit.setAlgorithm(RateLimitPolicy.Algorithm.TOKEN_BUCKET);
        rateLimit.setRequestsPerSecond(20);
        rateLimit.setBurstCapacity(50);
        policy.setRateLimitPolicy(rateLimit);

        FallbackPolicy fallback = new FallbackPolicy();
        fallback.setEnabled(true);
        fallback.setStrategy(FallbackPolicy.FallbackStrategy.RETURN_CACHED);
        fallback.setCacheTtlMs(600000);
        policy.setFallbackPolicy(fallback);

        return policy;
    }

    public static GatewayPolicy createReportingPaymentDetailPolicy() {
        GatewayPolicy policy = new GatewayPolicy("reporting_payment_detail", "/v2/reporting/payment/detail");
        policy.setEnabled(true);

        TimeoutPolicy timeout = new TimeoutPolicy();
        timeout.setConnectTimeoutMs(5000);
        timeout.setReadTimeoutMs(45000);
        timeout.setEnabled(true);
        policy.setTimeoutPolicy(timeout);

        RetryPolicy retry = new RetryPolicy();
        retry.setEnabled(true);
        retry.setMaxRetries(4);
        retry.setInitialDelayMs(300);
        retry.setMaxDelayMs(3000);
        retry.setBackoffMultiplier(2.0);
        policy.setRetryPolicy(retry);

        CircuitBreakerPolicy circuitBreaker = new CircuitBreakerPolicy();
        circuitBreaker.setEnabled(true);
        circuitBreaker.setFailureThreshold(15);
        circuitBreaker.setFailureThresholdPercentage(50);
        circuitBreaker.setWaitDurationInOpenStateMs(30000);
        circuitBreaker.setPermittedCallsInHalfOpenState(3);
        circuitBreaker.setSlidingWindowSizeMs(60000);
        circuitBreaker.setMinimumNumberOfCalls(10);
        policy.setCircuitBreakerPolicy(circuitBreaker);

        RateLimitPolicy rateLimit = new RateLimitPolicy();
        rateLimit.setEnabled(true);
        rateLimit.setAlgorithm(RateLimitPolicy.Algorithm.TOKEN_BUCKET);
        rateLimit.setRequestsPerSecond(30);
        rateLimit.setBurstCapacity(60);
        policy.setRateLimitPolicy(rateLimit);

        FallbackPolicy fallback = new FallbackPolicy();
        fallback.setEnabled(true);
        fallback.setStrategy(FallbackPolicy.FallbackStrategy.RETURN_CACHED);
        fallback.setCacheTtlMs(300000);
        policy.setFallbackPolicy(fallback);

        return policy;
    }
}
