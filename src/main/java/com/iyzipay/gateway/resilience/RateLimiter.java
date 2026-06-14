package com.iyzipay.gateway.resilience;

import com.iyzipay.gateway.config.RateLimitPolicy;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class RateLimiter {

    private final String name;
    private final AtomicReference<RateLimitPolicy> policy;
    private final AtomicLong tokens;
    private final AtomicLong lastRefillTime;
    private final AtomicLong windowStart;
    private final AtomicLong windowRequests;

    public RateLimiter(String name, RateLimitPolicy policy) {
        this.name = name;
        this.policy = new AtomicReference<RateLimitPolicy>(policy);
        this.tokens = new AtomicLong(policy.getBurstCapacity());
        this.lastRefillTime = new AtomicLong(System.currentTimeMillis());
        this.windowStart = new AtomicLong(System.currentTimeMillis());
        this.windowRequests = new AtomicLong(0);
    }

    public String getName() {
        return name;
    }

    public boolean tryAcquire() {
        return tryAcquire(1);
    }

    public boolean tryAcquire(int permits) {
        RateLimitPolicy currentPolicy = policy.get();
        if (!currentPolicy.isEnabled()) {
            return true;
        }

        switch (currentPolicy.getAlgorithm()) {
            case TOKEN_BUCKET:
                return tryAcquireTokenBucket(permits, currentPolicy);
            case FIXED_WINDOW:
                return tryAcquireFixedWindow(permits, currentPolicy);
            case SLIDING_WINDOW:
                return tryAcquireSlidingWindow(permits, currentPolicy);
            default:
                return tryAcquireTokenBucket(permits, currentPolicy);
        }
    }

    private boolean tryAcquireTokenBucket(int permits, RateLimitPolicy currentPolicy) {
        refillTokens(currentPolicy);
        long currentTokens;
        do {
            currentTokens = tokens.get();
            if (currentTokens < permits) {
                return false;
            }
        } while (!tokens.compareAndSet(currentTokens, currentTokens - permits));
        return true;
    }

    private void refillTokens(RateLimitPolicy currentPolicy) {
        long now = System.currentTimeMillis();
        long lastTime = lastRefillTime.get();
        long timePassed = now - lastTime;

        if (timePassed > 0) {
            double tokensPerMs = (double) currentPolicy.getRequestsPerSecond() / 1000.0;
            long newTokens = (long) (timePassed * tokensPerMs);
            if (newTokens > 0) {
                if (lastRefillTime.compareAndSet(lastTime, now)) {
                    long currentTokens = tokens.get();
                    long updatedTokens = Math.min(currentTokens + newTokens, currentPolicy.getBurstCapacity());
                    tokens.set(updatedTokens);
                }
            }
        }
    }

    private boolean tryAcquireFixedWindow(int permits, RateLimitPolicy currentPolicy) {
        long now = System.currentTimeMillis();
        long windowSize = currentPolicy.getWindowSizeMs();
        long currentWindowStart = windowStart.get();

        if (now - currentWindowStart >= windowSize) {
            if (windowStart.compareAndSet(currentWindowStart, now)) {
                windowRequests.set(0);
            }
            currentWindowStart = windowStart.get();
        }

        long currentRequests = windowRequests.get();
        if (currentRequests + permits > currentPolicy.getMaxRequestsPerWindow()) {
            return false;
        }
        return windowRequests.compareAndSet(currentRequests, currentRequests + permits);
    }

    private boolean tryAcquireSlidingWindow(int permits, RateLimitPolicy currentPolicy) {
        return tryAcquireTokenBucket(permits, currentPolicy);
    }

    public void updatePolicy(RateLimitPolicy newPolicy) {
        RateLimitPolicy oldPolicy = policy.get();
        if (oldPolicy.getBurstCapacity() != newPolicy.getBurstCapacity()) {
            tokens.set(newPolicy.getBurstCapacity());
        }
        policy.set(newPolicy);
    }

    public RateLimitPolicy getPolicy() {
        return policy.get();
    }

    public long getAvailableTokens() {
        refillTokens(policy.get());
        return tokens.get();
    }
}
