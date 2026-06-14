package com.iyzipay.gateway.config;

import java.util.ArrayList;
import java.util.List;

public class CircuitBreakerPolicy {

    public enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    private boolean enabled = true;
    private int failureThreshold = 5;
    private int failureThresholdPercentage = 50;
    private long waitDurationInOpenStateMs = 30000;
    private int permittedCallsInHalfOpenState = 3;
    private long slidingWindowSizeMs = 60000;
    private int minimumNumberOfCalls = 10;
    private List<String> failureErrorCodes = new ArrayList<String>();
    private List<Integer> failureStatusCodes = new ArrayList<Integer>();

    public CircuitBreakerPolicy() {
        failureStatusCodes.add(500);
        failureStatusCodes.add(502);
        failureStatusCodes.add(503);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getFailureThreshold() {
        return failureThreshold;
    }

    public void setFailureThreshold(int failureThreshold) {
        this.failureThreshold = failureThreshold;
    }

    public int getFailureThresholdPercentage() {
        return failureThresholdPercentage;
    }

    public void setFailureThresholdPercentage(int failureThresholdPercentage) {
        this.failureThresholdPercentage = failureThresholdPercentage;
    }

    public long getWaitDurationInOpenStateMs() {
        return waitDurationInOpenStateMs;
    }

    public void setWaitDurationInOpenStateMs(long waitDurationInOpenStateMs) {
        this.waitDurationInOpenStateMs = waitDurationInOpenStateMs;
    }

    public int getPermittedCallsInHalfOpenState() {
        return permittedCallsInHalfOpenState;
    }

    public void setPermittedCallsInHalfOpenState(int permittedCallsInHalfOpenState) {
        this.permittedCallsInHalfOpenState = permittedCallsInHalfOpenState;
    }

    public long getSlidingWindowSizeMs() {
        return slidingWindowSizeMs;
    }

    public void setSlidingWindowSizeMs(long slidingWindowSizeMs) {
        this.slidingWindowSizeMs = slidingWindowSizeMs;
    }

    public int getMinimumNumberOfCalls() {
        return minimumNumberOfCalls;
    }

    public void setMinimumNumberOfCalls(int minimumNumberOfCalls) {
        this.minimumNumberOfCalls = minimumNumberOfCalls;
    }

    public List<String> getFailureErrorCodes() {
        return failureErrorCodes;
    }

    public void setFailureErrorCodes(List<String> failureErrorCodes) {
        this.failureErrorCodes = failureErrorCodes;
    }

    public List<Integer> getFailureStatusCodes() {
        return failureStatusCodes;
    }

    public void setFailureStatusCodes(List<Integer> failureStatusCodes) {
        this.failureStatusCodes = failureStatusCodes;
    }
}
