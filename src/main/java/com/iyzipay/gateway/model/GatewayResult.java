package com.iyzipay.gateway.model;

import com.iyzipay.gateway.exception.GatewayErrorCode;

public class GatewayResult<T> {

    private boolean success;
    private String code;
    private String message;
    private T data;
    private String apiName;
    private long requestTime;
    private long responseTime;
    private long durationMs;
    private int retryCount;
    private boolean fallbackUsed;
    private String fallbackSource;

    public GatewayResult() {
    }

    public static <T> GatewayResult<T> success(T data, String apiName) {
        GatewayResult<T> result = new GatewayResult<T>();
        result.success = true;
        result.code = GatewayErrorCode.SUCCESS.getCode();
        result.message = GatewayErrorCode.SUCCESS.getMessage();
        result.data = data;
        result.apiName = apiName;
        return result;
    }

    public static <T> GatewayResult<T> failure(GatewayErrorCode errorCode, String apiName, String message) {
        GatewayResult<T> result = new GatewayResult<T>();
        result.success = false;
        result.code = errorCode.getCode();
        result.message = message != null ? message : errorCode.getMessage();
        result.apiName = apiName;
        return result;
    }

    public static <T> GatewayResult<T> failure(GatewayErrorCode errorCode, String apiName) {
        return failure(errorCode, apiName, errorCode.getMessage());
    }

    public static <T> GatewayResult<T> fallback(T data, String apiName, String fallbackSource) {
        GatewayResult<T> result = success(data, apiName);
        result.fallbackUsed = true;
        result.fallbackSource = fallbackSource;
        return result;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public long getRequestTime() {
        return requestTime;
    }

    public void setRequestTime(long requestTime) {
        this.requestTime = requestTime;
    }

    public long getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(long responseTime) {
        this.responseTime = responseTime;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public boolean isFallbackUsed() {
        return fallbackUsed;
    }

    public void setFallbackUsed(boolean fallbackUsed) {
        this.fallbackUsed = fallbackUsed;
    }

    public String getFallbackSource() {
        return fallbackSource;
    }

    public void setFallbackSource(String fallbackSource) {
        this.fallbackSource = fallbackSource;
    }
}
