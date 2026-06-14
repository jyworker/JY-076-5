package com.iyzipay.gateway.config;

public class RateLimitPolicy {

    public enum Algorithm {
        TOKEN_BUCKET,
        LEAKY_BUCKET,
        FIXED_WINDOW,
        SLIDING_WINDOW
    }

    private boolean enabled = true;
    private Algorithm algorithm = Algorithm.TOKEN_BUCKET;
    private int requestsPerSecond = 100;
    private int burstCapacity = 200;
    private long windowSizeMs = 1000;
    private int maxRequestsPerWindow = 100;

    public RateLimitPolicy() {
    }

    public RateLimitPolicy(int requestsPerSecond) {
        this.requestsPerSecond = requestsPerSecond;
        this.burstCapacity = requestsPerSecond * 2;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Algorithm getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(Algorithm algorithm) {
        this.algorithm = algorithm;
    }

    public int getRequestsPerSecond() {
        return requestsPerSecond;
    }

    public void setRequestsPerSecond(int requestsPerSecond) {
        this.requestsPerSecond = requestsPerSecond;
    }

    public int getBurstCapacity() {
        return burstCapacity;
    }

    public void setBurstCapacity(int burstCapacity) {
        this.burstCapacity = burstCapacity;
    }

    public long getWindowSizeMs() {
        return windowSizeMs;
    }

    public void setWindowSizeMs(long windowSizeMs) {
        this.windowSizeMs = windowSizeMs;
    }

    public int getMaxRequestsPerWindow() {
        return maxRequestsPerWindow;
    }

    public void setMaxRequestsPerWindow(int maxRequestsPerWindow) {
        this.maxRequestsPerWindow = maxRequestsPerWindow;
    }
}
