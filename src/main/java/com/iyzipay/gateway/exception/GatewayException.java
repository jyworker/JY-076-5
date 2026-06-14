package com.iyzipay.gateway.exception;

public class GatewayException extends RuntimeException {

    private final GatewayErrorCode errorCode;
    private final String apiName;
    private final int httpStatus;
    private final String originalErrorCode;
    private final String originalErrorMessage;

    public GatewayException(GatewayErrorCode errorCode, String apiName) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.apiName = apiName;
        this.httpStatus = errorCode.getHttpStatus();
        this.originalErrorCode = null;
        this.originalErrorMessage = null;
    }

    public GatewayException(GatewayErrorCode errorCode, String apiName, String message) {
        super(message);
        this.errorCode = errorCode;
        this.apiName = apiName;
        this.httpStatus = errorCode.getHttpStatus();
        this.originalErrorCode = null;
        this.originalErrorMessage = null;
    }

    public GatewayException(GatewayErrorCode errorCode, String apiName, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.apiName = apiName;
        this.httpStatus = errorCode.getHttpStatus();
        this.originalErrorCode = null;
        this.originalErrorMessage = cause.getMessage();
    }

    public GatewayException(GatewayErrorCode errorCode, String apiName, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.apiName = apiName;
        this.httpStatus = errorCode.getHttpStatus();
        this.originalErrorCode = null;
        this.originalErrorMessage = cause.getMessage();
    }

    public GatewayException(String apiName, int httpStatus, String originalErrorCode, String originalErrorMessage) {
        super(originalErrorMessage);
        this.errorCode = fromHttpStatus(httpStatus);
        this.apiName = apiName;
        this.httpStatus = httpStatus;
        this.originalErrorCode = originalErrorCode;
        this.originalErrorMessage = originalErrorMessage;
    }

    private static GatewayErrorCode fromHttpStatus(int httpStatus) {
        if (httpStatus >= 200 && httpStatus < 300) {
            return GatewayErrorCode.SUCCESS;
        }
        if (httpStatus == 400) {
            return GatewayErrorCode.PARAM_INVALID;
        }
        if (httpStatus == 401) {
            return GatewayErrorCode.AUTH_FAILED;
        }
        if (httpStatus == 403) {
            return GatewayErrorCode.AUTH_FORBIDDEN;
        }
        if (httpStatus == 429) {
            return GatewayErrorCode.RATE_LIMITED;
        }
        if (httpStatus == 503) {
            return GatewayErrorCode.SERVICE_UNAVAILABLE;
        }
        if (httpStatus == 504) {
            return GatewayErrorCode.TIMEOUT;
        }
        if (httpStatus >= 500) {
            return GatewayErrorCode.SERVICE_ERROR;
        }
        return GatewayErrorCode.UNKNOWN_ERROR;
    }

    public GatewayErrorCode getErrorCode() {
        return errorCode;
    }

    public String getApiName() {
        return apiName;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getOriginalErrorCode() {
        return originalErrorCode;
    }

    public String getOriginalErrorMessage() {
        return originalErrorMessage;
    }
}
