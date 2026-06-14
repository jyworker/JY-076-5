package com.iyzipay.gateway.config;

import java.util.ArrayList;
import java.util.List;

public class RetryPolicy {

    private boolean enabled = true;
    private int maxRetries = 3;
    private long initialDelayMs = 100;
    private long maxDelayMs = 2000;
    private double backoffMultiplier = 2.0;
    private List<String> retryableErrorCodes = new ArrayList<String>();
    private List<Integer> retryableStatusCodes = new ArrayList<Integer>();

    public RetryPolicy() {
        retryableStatusCodes.add(500);
        retryableStatusCodes.add(502);
        retryableStatusCodes.add(503);
        retryableStatusCodes.add(504);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public long getInitialDelayMs() {
        return initialDelayMs;
    }

    public void setInitialDelayMs(long initialDelayMs) {
        this.initialDelayMs = initialDelayMs;
    }

    public long getMaxDelayMs() {
        return maxDelayMs;
    }

    public void setMaxDelayMs(long maxDelayMs) {
        this.maxDelayMs = maxDelayMs;
    }

    public double getBackoffMultiplier() {
        return backoffMultiplier;
    }

    public void setBackoffMultiplier(double backoffMultiplier) {
        this.backoffMultiplier = backoffMultiplier;
    }

    public List<String> getRetryableErrorCodes() {
        return retryableErrorCodes;
    }

    public void setRetryableErrorCodes(List<String> retryableErrorCodes) {
        this.retryableErrorCodes = retryableErrorCodes;
    }

    public List<Integer> getRetryableStatusCodes() {
        return retryableStatusCodes;
    }

    public void setRetryableStatusCodes(List<Integer> retryableStatusCodes) {
        this.retryableStatusCodes = retryableStatusCodes;
    }

    public long calculateDelay(int retryAttempt) {
        if (retryAttempt <= 0) {
            return 0;
        }
        long delay = (long) (initialDelayMs * Math.pow(backoffMultiplier, retryAttempt - 1));
        return Math.min(delay, maxDelayMs);
    }
}
