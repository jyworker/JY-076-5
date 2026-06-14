package com.iyzipay.gateway.exception;

public enum GatewayErrorCode {

    SUCCESS("0", "success", 200),

    PARAM_INVALID("GATEWAY_1001", "invalid parameter", 400),
    PARAM_MISSING("GATEWAY_1002", "missing required parameter", 400),

    AUTH_FAILED("GATEWAY_2001", "authentication failed", 401),
    AUTH_FORBIDDEN("GATEWAY_2002", "forbidden", 403),

    RATE_LIMITED("GATEWAY_3001", "rate limit exceeded", 429),
    CIRCUIT_OPEN("GATEWAY_3002", "circuit breaker is open", 503),

    TIMEOUT("GATEWAY_4001", "request timeout", 504),
    READ_TIMEOUT("GATEWAY_4002", "read timeout", 504),
    CONNECT_TIMEOUT("GATEWAY_4003", "connect timeout", 504),

    SERVICE_ERROR("GATEWAY_5001", "service internal error", 500),
    SERVICE_UNAVAILABLE("GATEWAY_5002", "service unavailable", 503),

    FALLBACK_TRIGGERED("GATEWAY_6001", "fallback triggered", 200),
    FALLBACK_FAILED("GATEWAY_6002", "fallback failed", 500),

    UNKNOWN_ERROR("GATEWAY_9999", "unknown error", 500);

    private final String code;
    private final String message;
    private final int httpStatus;

    GatewayErrorCode(String code, String message, int httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
