package com.iyzipay.gateway.config;

import java.util.ArrayList;

public class GatewayPolicy {

    private String apiName;
    private String path;
    private boolean enabled = true;
    private TimeoutPolicy timeoutPolicy;
    private RetryPolicy retryPolicy;
    private CircuitBreakerPolicy circuitBreakerPolicy;
    private RateLimitPolicy rateLimitPolicy;
    private FallbackPolicy fallbackPolicy;
    private long version;

    public GatewayPolicy() {
        this.timeoutPolicy = new TimeoutPolicy();
        this.retryPolicy = new RetryPolicy();
        this.circuitBreakerPolicy = new CircuitBreakerPolicy();
        this.rateLimitPolicy = new RateLimitPolicy();
        this.fallbackPolicy = new FallbackPolicy();
    }

    public GatewayPolicy(String apiName, String path) {
        this();
        this.apiName = apiName;
        this.path = path;
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public TimeoutPolicy getTimeoutPolicy() {
        return timeoutPolicy;
    }

    public void setTimeoutPolicy(TimeoutPolicy timeoutPolicy) {
        this.timeoutPolicy = timeoutPolicy;
    }

    public RetryPolicy getRetryPolicy() {
        return retryPolicy;
    }

    public void setRetryPolicy(RetryPolicy retryPolicy) {
        this.retryPolicy = retryPolicy;
    }

    public CircuitBreakerPolicy getCircuitBreakerPolicy() {
        return circuitBreakerPolicy;
    }

    public void setCircuitBreakerPolicy(CircuitBreakerPolicy circuitBreakerPolicy) {
        this.circuitBreakerPolicy = circuitBreakerPolicy;
    }

    public RateLimitPolicy getRateLimitPolicy() {
        return rateLimitPolicy;
    }

    public void setRateLimitPolicy(RateLimitPolicy rateLimitPolicy) {
        this.rateLimitPolicy = rateLimitPolicy;
    }

    public FallbackPolicy getFallbackPolicy() {
        return fallbackPolicy;
    }

    public void setFallbackPolicy(FallbackPolicy fallbackPolicy) {
        this.fallbackPolicy = fallbackPolicy;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    public GatewayPolicy copy() {
        GatewayPolicy copy = new GatewayPolicy();
        copy.apiName = this.apiName;
        copy.path = this.path;
        copy.enabled = this.enabled;
        copy.version = this.version;

        if (this.timeoutPolicy != null) {
            TimeoutPolicy timeoutCopy = new TimeoutPolicy();
            timeoutCopy.setConnectTimeoutMs(this.timeoutPolicy.getConnectTimeoutMs());
            timeoutCopy.setReadTimeoutMs(this.timeoutPolicy.getReadTimeoutMs());
            timeoutCopy.setEnabled(this.timeoutPolicy.isEnabled());
            copy.timeoutPolicy = timeoutCopy;
        }

        if (this.retryPolicy != null) {
            RetryPolicy retryCopy = new RetryPolicy();
            retryCopy.setEnabled(this.retryPolicy.isEnabled());
            retryCopy.setMaxRetries(this.retryPolicy.getMaxRetries());
            retryCopy.setInitialDelayMs(this.retryPolicy.getInitialDelayMs());
            retryCopy.setMaxDelayMs(this.retryPolicy.getMaxDelayMs());
            retryCopy.setBackoffMultiplier(this.retryPolicy.getBackoffMultiplier());
            retryCopy.setRetryableErrorCodes(new ArrayList<String>(this.retryPolicy.getRetryableErrorCodes()));
            retryCopy.setRetryableStatusCodes(new ArrayList<Integer>(this.retryPolicy.getRetryableStatusCodes()));
            copy.retryPolicy = retryCopy;
        }

        if (this.circuitBreakerPolicy != null) {
            CircuitBreakerPolicy cbCopy = new CircuitBreakerPolicy();
            cbCopy.setEnabled(this.circuitBreakerPolicy.isEnabled());
            cbCopy.setFailureThreshold(this.circuitBreakerPolicy.getFailureThreshold());
            cbCopy.setFailureThresholdPercentage(this.circuitBreakerPolicy.getFailureThresholdPercentage());
            cbCopy.setWaitDurationInOpenStateMs(this.circuitBreakerPolicy.getWaitDurationInOpenStateMs());
            cbCopy.setPermittedCallsInHalfOpenState(this.circuitBreakerPolicy.getPermittedCallsInHalfOpenState());
            cbCopy.setSlidingWindowSizeMs(this.circuitBreakerPolicy.getSlidingWindowSizeMs());
            cbCopy.setMinimumNumberOfCalls(this.circuitBreakerPolicy.getMinimumNumberOfCalls());
            cbCopy.setFailureErrorCodes(new ArrayList<String>(this.circuitBreakerPolicy.getFailureErrorCodes()));
            cbCopy.setFailureStatusCodes(new ArrayList<Integer>(this.circuitBreakerPolicy.getFailureStatusCodes()));
            copy.circuitBreakerPolicy = cbCopy;
        }

        if (this.rateLimitPolicy != null) {
            RateLimitPolicy rlCopy = new RateLimitPolicy();
            rlCopy.setEnabled(this.rateLimitPolicy.isEnabled());
            rlCopy.setAlgorithm(this.rateLimitPolicy.getAlgorithm());
            rlCopy.setRequestsPerSecond(this.rateLimitPolicy.getRequestsPerSecond());
            rlCopy.setBurstCapacity(this.rateLimitPolicy.getBurstCapacity());
            rlCopy.setWindowSizeMs(this.rateLimitPolicy.getWindowSizeMs());
            rlCopy.setMaxRequestsPerWindow(this.rateLimitPolicy.getMaxRequestsPerWindow());
            copy.rateLimitPolicy = rlCopy;
        }

        if (this.fallbackPolicy != null) {
            FallbackPolicy fbCopy = new FallbackPolicy();
            fbCopy.setEnabled(this.fallbackPolicy.isEnabled());
            fbCopy.setStrategy(this.fallbackPolicy.getStrategy());
            fbCopy.setDefaultResponseJson(this.fallbackPolicy.getDefaultResponseJson());
            fbCopy.setCacheTtlMs(this.fallbackPolicy.getCacheTtlMs());
            fbCopy.setBackupEndpoint(this.fallbackPolicy.getBackupEndpoint());
            fbCopy.setTriggerErrorCodes(new ArrayList<String>(this.fallbackPolicy.getTriggerErrorCodes()));
            fbCopy.setTriggerStatusCodes(new ArrayList<Integer>(this.fallbackPolicy.getTriggerStatusCodes()));
            copy.fallbackPolicy = fbCopy;
        }

        return copy;
    }
}
