package com.iyzipay.gateway;

import com.iyzipay.gateway.config.*;
import com.iyzipay.gateway.resilience.CircuitBreaker;
import com.iyzipay.gateway.resilience.RateLimiter;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class GatewayUnitTest {

    @Before
    public void setUp() {
        GatewayBootstrap.reset();
    }

    @Test
    public void testCircuitBreakerClosedState() {
        CircuitBreakerPolicy policy = new CircuitBreakerPolicy();
        policy.setEnabled(true);
        policy.setFailureThreshold(3);
        policy.setMinimumNumberOfCalls(1);

        CircuitBreaker cb = new CircuitBreaker("test", policy);

        assertEquals(CircuitBreakerPolicy.State.CLOSED, cb.getState());
        assertTrue(cb.canExecute());
    }

    @Test
    public void testCircuitBreakerOpensAfterFailures() {
        CircuitBreakerPolicy policy = new CircuitBreakerPolicy();
        policy.setEnabled(true);
        policy.setFailureThreshold(3);
        policy.setMinimumNumberOfCalls(2);
        policy.setFailureThresholdPercentage(80);
        policy.setWaitDurationInOpenStateMs(60000);

        CircuitBreaker cb = new CircuitBreaker("test-open", policy);

        cb.onFailure();
        cb.onSuccess();
        assertEquals(CircuitBreakerPolicy.State.CLOSED, cb.getState());

        cb.onFailure();
        cb.onFailure();
        assertEquals(CircuitBreakerPolicy.State.OPEN, cb.getState());
        assertFalse(cb.canExecute());
    }

    @Test
    public void testCircuitBreakerHalfOpenAfterWait() throws Exception {
        CircuitBreakerPolicy policy = new CircuitBreakerPolicy();
        policy.setEnabled(true);
        policy.setFailureThreshold(2);
        policy.setMinimumNumberOfCalls(1);
        policy.setFailureThresholdPercentage(100);
        policy.setWaitDurationInOpenStateMs(50);
        policy.setPermittedCallsInHalfOpenState(2);

        CircuitBreaker cb = new CircuitBreaker("test-half", policy);

        cb.onFailure();
        cb.onFailure();
        assertEquals(CircuitBreakerPolicy.State.OPEN, cb.getState());

        Thread.sleep(60);

        assertEquals(CircuitBreakerPolicy.State.HALF_OPEN, cb.getState());
        assertTrue(cb.canExecute());
    }

    @Test
    public void testCircuitBreakerClosesAfterSuccessInHalfOpen() throws Exception {
        CircuitBreakerPolicy policy = new CircuitBreakerPolicy();
        policy.setEnabled(true);
        policy.setFailureThreshold(2);
        policy.setMinimumNumberOfCalls(1);
        policy.setFailureThresholdPercentage(100);
        policy.setWaitDurationInOpenStateMs(50);
        policy.setPermittedCallsInHalfOpenState(1);

        CircuitBreaker cb = new CircuitBreaker("test-close", policy);

        cb.onFailure();
        cb.onFailure();

        Thread.sleep(60);

        assertEquals(CircuitBreakerPolicy.State.HALF_OPEN, cb.getState());

        cb.onSuccess();
        assertEquals(CircuitBreakerPolicy.State.CLOSED, cb.getState());
    }

    @Test
    public void testRateLimiterTokenBucket() {
        RateLimitPolicy policy = new RateLimitPolicy();
        policy.setEnabled(true);
        policy.setAlgorithm(RateLimitPolicy.Algorithm.TOKEN_BUCKET);
        policy.setRequestsPerSecond(10);
        policy.setBurstCapacity(10);

        RateLimiter rl = new RateLimiter("test-rl", policy);

        for (int i = 0; i < 10; i++) {
            assertTrue("Should pass request " + i, rl.tryAcquire());
        }

        assertFalse("Should be rate limited", rl.tryAcquire());
    }

    @Test
    public void testRateLimiterRefillsOverTime() throws Exception {
        RateLimitPolicy policy = new RateLimitPolicy();
        policy.setEnabled(true);
        policy.setAlgorithm(RateLimitPolicy.Algorithm.TOKEN_BUCKET);
        policy.setRequestsPerSecond(100);
        policy.setBurstCapacity(10);

        RateLimiter rl = new RateLimiter("test-rl-refill", policy);

        for (int i = 0; i < 10; i++) {
            rl.tryAcquire();
        }
        assertFalse(rl.tryAcquire());

        Thread.sleep(100);
        assertTrue("Should have tokens after refill", rl.tryAcquire());
    }

    @Test
    public void testPolicyCopy() {
        GatewayPolicy original = new GatewayPolicy("test", "/test");
        original.setEnabled(true);
        original.getTimeoutPolicy().setReadTimeoutMs(5000);
        original.getRetryPolicy().setMaxRetries(3);
        original.getRateLimitPolicy().setRequestsPerSecond(50);

        GatewayPolicy copy = original.copy();

        assertEquals(original.getApiName(), copy.getApiName());
        assertEquals(original.getTimeoutPolicy().getReadTimeoutMs(), copy.getTimeoutPolicy().getReadTimeoutMs());
        assertEquals(original.getRetryPolicy().getMaxRetries(), copy.getRetryPolicy().getMaxRetries());
        assertEquals(original.getRateLimitPolicy().getRequestsPerSecond(), copy.getRateLimitPolicy().getRequestsPerSecond());

        copy.getTimeoutPolicy().setReadTimeoutMs(9999);
        assertEquals(5000, original.getTimeoutPolicy().getReadTimeoutMs());
    }

    @Test
    public void testMemoryConfigCenter() {
        MemoryConfigCenter configCenter = MemoryConfigCenter.getInstance();

        GatewayPolicy policy = new GatewayPolicy("test-api", "/test");
        configCenter.addPolicy(policy);

        GatewayPolicy retrieved = configCenter.getPolicy("test-api");
        assertNotNull(retrieved);
        assertEquals("test-api", retrieved.getApiName());
        assertTrue(retrieved.getVersion() > 0);
    }

    @Test
    public void testConfigChangeListener() {
        final boolean[] changed = {false};

        ConfigChangeListener listener = new ConfigChangeListener() {
            @Override
            public void onPolicyChanged(String apiName, GatewayPolicy oldPolicy, GatewayPolicy newPolicy) {
                changed[0] = true;
            }

            @Override
            public void onPolicyAdded(String apiName, GatewayPolicy newPolicy) {
            }

            @Override
            public void onPolicyRemoved(String apiName, GatewayPolicy oldPolicy) {
            }
        };

        MemoryConfigCenter configCenter = MemoryConfigCenter.getInstance();
        configCenter.addConfigChangeListener(listener);

        GatewayPolicy policy = new GatewayPolicy("test-listener", "/test");
        configCenter.addPolicy(policy);

        GatewayPolicy updated = policy.copy();
        updated.getTimeoutPolicy().setReadTimeoutMs(9999);
        configCenter.updatePolicy(updated);

        assertTrue("Listener should be called", changed[0]);

        configCenter.removeConfigChangeListener(listener);
    }

    @Test
    public void testPolicyFactoryPayment() {
        GatewayPolicy policy = PolicyFactory.createPaymentPolicy();

        assertEquals("payment", policy.getApiName());
        assertTrue(policy.isEnabled());
        assertTrue(policy.getTimeoutPolicy().isEnabled());
        assertTrue(policy.getRetryPolicy().isEnabled());
        assertTrue(policy.getCircuitBreakerPolicy().isEnabled());
        assertTrue(policy.getRateLimitPolicy().isEnabled());
        assertFalse(policy.getFallbackPolicy().isEnabled());

        assertEquals(15000, policy.getTimeoutPolicy().getReadTimeoutMs());
        assertEquals(2, policy.getRetryPolicy().getMaxRetries());
        assertEquals(50, policy.getRateLimitPolicy().getRequestsPerSecond());
    }

    @Test
    public void testPolicyFactoryReporting() {
        GatewayPolicy policy = PolicyFactory.createReportingPaymentTransactionPolicy();

        assertEquals("reporting_payment_transaction", policy.getApiName());
        assertTrue(policy.isEnabled());
        assertTrue(policy.getFallbackPolicy().isEnabled());
        assertEquals(FallbackPolicy.FallbackStrategy.RETURN_CACHED, policy.getFallbackPolicy().getStrategy());

        assertEquals(60000, policy.getTimeoutPolicy().getReadTimeoutMs());
        assertEquals(5, policy.getRetryPolicy().getMaxRetries());
        assertEquals(20, policy.getRateLimitPolicy().getRequestsPerSecond());
        assertEquals(600000, policy.getFallbackPolicy().getCacheTtlMs());
    }

    @Test
    public void testPaymentVsReportingDifferences() {
        GatewayPolicy paymentPolicy = PolicyFactory.createPaymentPolicy();
        GatewayPolicy reportingPolicy = PolicyFactory.createReportingPaymentTransactionPolicy();

        assertTrue("Payment has shorter timeout",
                paymentPolicy.getTimeoutPolicy().getReadTimeoutMs()
                        < reportingPolicy.getTimeoutPolicy().getReadTimeoutMs());

        assertTrue("Payment has fewer retries",
                paymentPolicy.getRetryPolicy().getMaxRetries()
                        < reportingPolicy.getRetryPolicy().getMaxRetries());

        assertTrue("Payment has higher rate limit",
                paymentPolicy.getRateLimitPolicy().getRequestsPerSecond()
                        > reportingPolicy.getRateLimitPolicy().getRequestsPerSecond());

        assertTrue("Payment has no fallback but Reporting does",
                !paymentPolicy.getFallbackPolicy().isEnabled()
                        && reportingPolicy.getFallbackPolicy().isEnabled());

        assertTrue("Payment has more sensitive circuit breaker",
                paymentPolicy.getCircuitBreakerPolicy().getFailureThreshold()
                        < reportingPolicy.getCircuitBreakerPolicy().getFailureThreshold());
    }

    @Test
    public void testRetryDelayCalculation() {
        RetryPolicy retry = new RetryPolicy();
        retry.setInitialDelayMs(100);
        retry.setMaxDelayMs(2000);
        retry.setBackoffMultiplier(2.0);

        assertEquals(0, retry.calculateDelay(0));
        assertEquals(100, retry.calculateDelay(1));
        assertEquals(200, retry.calculateDelay(2));
        assertEquals(400, retry.calculateDelay(3));
        assertEquals(800, retry.calculateDelay(4));
        assertEquals(1600, retry.calculateDelay(5));
        assertEquals(2000, retry.calculateDelay(6));
        assertEquals(2000, retry.calculateDelay(10));
    }

    @Test
    public void testGatewayErrorCodeMapping() {
        assertEquals(200, com.iyzipay.gateway.exception.GatewayErrorCode.SUCCESS.getHttpStatus());
        assertEquals(429, com.iyzipay.gateway.exception.GatewayErrorCode.RATE_LIMITED.getHttpStatus());
        assertEquals(503, com.iyzipay.gateway.exception.GatewayErrorCode.CIRCUIT_OPEN.getHttpStatus());
        assertEquals(504, com.iyzipay.gateway.exception.GatewayErrorCode.TIMEOUT.getHttpStatus());
        assertEquals(500, com.iyzipay.gateway.exception.GatewayErrorCode.SERVICE_ERROR.getHttpStatus());
    }

    @Test
    public void testGatewayResult() {
        com.iyzipay.gateway.model.GatewayResult<String> success =
                com.iyzipay.gateway.model.GatewayResult.success("data", "test-api");

        assertTrue(success.isSuccess());
        assertEquals("0", success.getCode());
        assertEquals("data", success.getData());
        assertEquals("test-api", success.getApiName());
        assertFalse(success.isFallbackUsed());

        com.iyzipay.gateway.model.GatewayResult<String> failure =
                com.iyzipay.gateway.model.GatewayResult.failure(
                        com.iyzipay.gateway.exception.GatewayErrorCode.RATE_LIMITED, "test-api");

        assertFalse(failure.isSuccess());
        assertEquals("GATEWAY_3001", failure.getCode());
    }
}
