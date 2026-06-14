package com.iyzipay.gateway.resilience;

import com.iyzipay.gateway.config.CircuitBreakerPolicy;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class CircuitBreaker {

    private final String name;
    private final AtomicReference<CircuitBreakerPolicy.State> state;
    private final AtomicInteger failureCount;
    private final AtomicInteger successCount;
    private final AtomicInteger totalCount;
    private final AtomicLong lastFailureTime;
    private final AtomicLong openStartTime;
    private final AtomicInteger halfOpenCalls;
    private volatile CircuitBreakerPolicy policy;

    public CircuitBreaker(String name, CircuitBreakerPolicy policy) {
        this.name = name;
        this.policy = policy;
        this.state = new AtomicReference<CircuitBreakerPolicy.State>(CircuitBreakerPolicy.State.CLOSED);
        this.failureCount = new AtomicInteger(0);
        this.successCount = new AtomicInteger(0);
        this.totalCount = new AtomicInteger(0);
        this.lastFailureTime = new AtomicLong(0);
        this.openStartTime = new AtomicLong(0);
        this.halfOpenCalls = new AtomicInteger(0);
    }

    public String getName() {
        return name;
    }

    public CircuitBreakerPolicy.State getState() {
        if (state.get() == CircuitBreakerPolicy.State.OPEN) {
            long waitTime = policy.getWaitDurationInOpenStateMs();
            if (System.currentTimeMillis() - openStartTime.get() >= waitTime) {
                if (state.compareAndSet(CircuitBreakerPolicy.State.OPEN, CircuitBreakerPolicy.State.HALF_OPEN)) {
                    halfOpenCalls.set(0);
                    resetCounters();
                }
            }
        }
        return state.get();
    }

    public boolean canExecute() {
        if (!policy.isEnabled()) {
            return true;
        }
        CircuitBreakerPolicy.State currentState = getState();
        switch (currentState) {
            case CLOSED:
                return true;
            case OPEN:
                return false;
            case HALF_OPEN:
                return halfOpenCalls.get() < policy.getPermittedCallsInHalfOpenState();
            default:
                return true;
        }
    }

    public void onSuccess() {
        if (!policy.isEnabled()) {
            return;
        }
        totalCount.incrementAndGet();
        successCount.incrementAndGet();

        if (state.get() == CircuitBreakerPolicy.State.HALF_OPEN) {
            int calls = halfOpenCalls.incrementAndGet();
            if (calls >= policy.getPermittedCallsInHalfOpenState()) {
                if (state.compareAndSet(CircuitBreakerPolicy.State.HALF_OPEN, CircuitBreakerPolicy.State.CLOSED)) {
                    resetCounters();
                }
            }
        }
    }

    public void onFailure() {
        if (!policy.isEnabled()) {
            return;
        }
        totalCount.incrementAndGet();
        failureCount.incrementAndGet();
        lastFailureTime.set(System.currentTimeMillis());

        CircuitBreakerPolicy.State currentState = state.get();

        if (currentState == CircuitBreakerPolicy.State.HALF_OPEN) {
            if (state.compareAndSet(CircuitBreakerPolicy.State.HALF_OPEN, CircuitBreakerPolicy.State.OPEN)) {
                openStartTime.set(System.currentTimeMillis());
                resetCounters();
            }
            return;
        }

        if (currentState == CircuitBreakerPolicy.State.CLOSED && shouldOpen()) {
            if (state.compareAndSet(CircuitBreakerPolicy.State.CLOSED, CircuitBreakerPolicy.State.OPEN)) {
                openStartTime.set(System.currentTimeMillis());
                resetCounters();
            }
        }
    }

    private boolean shouldOpen() {
        int failures = failureCount.get();
        int total = totalCount.get();

        if (total < policy.getMinimumNumberOfCalls()) {
            return false;
        }

        if (failures >= policy.getFailureThreshold()) {
            return true;
        }

        if (total > 0) {
            double failureRate = (double) failures / total * 100;
            return failureRate >= policy.getFailureThresholdPercentage();
        }

        return false;
    }

    private void resetCounters() {
        failureCount.set(0);
        successCount.set(0);
        totalCount.set(0);
    }

    public void updatePolicy(CircuitBreakerPolicy newPolicy) {
        this.policy = newPolicy;
        if (!newPolicy.isEnabled()) {
            state.set(CircuitBreakerPolicy.State.CLOSED);
            resetCounters();
        }
    }

    public CircuitBreakerPolicy getPolicy() {
        return policy;
    }

    public int getFailureCount() {
        return failureCount.get();
    }

    public int getSuccessCount() {
        return successCount.get();
    }

    public int getTotalCount() {
        return totalCount.get();
    }
}
