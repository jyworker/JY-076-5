package com.iyzipay.gateway.core;

import com.iyzipay.gateway.config.GatewayPolicy;

public class GatewayContext {

    private String apiName;
    private String path;
    private String method;
    private Object request;
    private GatewayPolicy policy;
    private long startTime;
    private int retryCount;
    private boolean fallbackTriggered;
    private String fallbackSource;
    private String conversationId;
    private Throwable lastError;

    public GatewayContext(String apiName, String path, String method, Object request) {
        this.apiName = apiName;
        this.path = path;
        this.method = method;
        this.request = request;
        this.startTime = System.currentTimeMillis();
        this.retryCount = 0;
        this.fallbackTriggered = false;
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

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public Object getRequest() {
        return request;
    }

    public void setRequest(Object request) {
        this.request = request;
    }

    public GatewayPolicy getPolicy() {
        return policy;
    }

    public void setPolicy(GatewayPolicy policy) {
        this.policy = policy;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void incrementRetryCount() {
        this.retryCount++;
    }

    public boolean isFallbackTriggered() {
        return fallbackTriggered;
    }

    public void setFallbackTriggered(boolean fallbackTriggered) {
        this.fallbackTriggered = fallbackTriggered;
    }

    public String getFallbackSource() {
        return fallbackSource;
    }

    public void setFallbackSource(String fallbackSource) {
        this.fallbackSource = fallbackSource;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public Throwable getLastError() {
        return lastError;
    }

    public void setLastError(Throwable lastError) {
        this.lastError = lastError;
    }

    public long getElapsedTime() {
        return System.currentTimeMillis() - startTime;
    }
}
