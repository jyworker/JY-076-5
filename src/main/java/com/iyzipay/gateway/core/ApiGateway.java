package com.iyzipay.gateway.core;

import com.google.gson.Gson;
import com.iyzipay.gateway.config.ConfigCenter;
import com.iyzipay.gateway.config.FallbackPolicy;
import com.iyzipay.gateway.config.GatewayPolicy;
import com.iyzipay.gateway.config.MemoryConfigCenter;
import com.iyzipay.gateway.exception.GatewayErrorCode;
import com.iyzipay.gateway.exception.GatewayException;
import com.iyzipay.gateway.model.GatewayResult;
import com.iyzipay.gateway.resilience.CircuitBreaker;
import com.iyzipay.gateway.resilience.CircuitBreakerRegistry;
import com.iyzipay.gateway.resilience.FallbackCache;
import com.iyzipay.gateway.resilience.RateLimiter;
import com.iyzipay.gateway.resilience.RateLimiterRegistry;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import com.iyzipay.IyzipaySSLSocketFactory;

public class ApiGateway {

    private static final String DEFAULT_CHARSET = "UTF-8";
    private static final String APPLICATION_JSON = "application/json";
    private static final String CONTENT_TYPE = "Content-Type";
    private static final String ACCEPT = "Accept";

    private final ConfigCenter configCenter;
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RateLimiterRegistry rateLimiterRegistry;
    private final FallbackCache fallbackCache;
    private final Gson gson = new Gson();
    private final IyzipaySSLSocketFactory socketFactory = IyzipaySSLSocketFactory.getInstance();

    private static class Holder {
        private static final ApiGateway INSTANCE = new ApiGateway();
    }

    public static ApiGateway getInstance() {
        return Holder.INSTANCE;
    }

    private ApiGateway() {
        this.configCenter = MemoryConfigCenter.getInstance();
        this.circuitBreakerRegistry = CircuitBreakerRegistry.getInstance();
        this.rateLimiterRegistry = RateLimiterRegistry.getInstance();
        this.fallbackCache = FallbackCache.getInstance();
    }

    public void init() {
        circuitBreakerRegistry.init(configCenter);
        rateLimiterRegistry.init(configCenter);
    }

    public ConfigCenter getConfigCenter() {
        return configCenter;
    }

    public <T> GatewayResult<T> execute(String apiName, String url, Proxy proxy,
                                        String httpMethod, Map<String, String> headers,
                                        Object request, Class<T> responseType) {
        GatewayContext context = new GatewayContext(apiName, url, httpMethod, request);
        return executeWithPolicy(context, proxy, headers, responseType);
    }

    private <T> GatewayResult<T> executeWithPolicy(GatewayContext context, Proxy proxy,
                                                   Map<String, String> headers, Class<T> responseType) {
        String apiName = context.getApiName();
        GatewayPolicy policy = configCenter.getPolicy(apiName);

        if (policy == null) {
            policy = new GatewayPolicy(apiName, context.getPath());
            configCenter.addPolicy(policy);
        }
        context.setPolicy(policy);

        if (!policy.isEnabled()) {
            return doExecute(context, proxy, headers, responseType);
        }

        if (!checkRateLimit(apiName, policy)) {
            return handleRateLimited(context, responseType);
        }

        CircuitBreaker circuitBreaker = circuitBreakerRegistry.getOrCreate(apiName, policy);
        if (!circuitBreaker.canExecute()) {
            return handleCircuitOpen(context, responseType);
        }

        try {
            GatewayResult<T> result = executeWithRetry(context, proxy, headers, responseType, circuitBreaker);

            if (result.isSuccess()) {
                circuitBreaker.onSuccess();
                cacheFallbackResponse(apiName, result.getData(), policy);
            } else {
                circuitBreaker.onFailure();
            }

            return result;
        } catch (Exception e) {
            circuitBreaker.onFailure();
            return handleException(context, e, responseType);
        }
    }

    private boolean checkRateLimit(String apiName, GatewayPolicy policy) {
        if (!policy.getRateLimitPolicy().isEnabled()) {
            return true;
        }
        RateLimiter rateLimiter = rateLimiterRegistry.getOrCreate(apiName, policy);
        return rateLimiter.tryAcquire();
    }

    private <T> GatewayResult<T> executeWithRetry(GatewayContext context, Proxy proxy,
                                                  Map<String, String> headers, Class<T> responseType,
                                                  CircuitBreaker circuitBreaker) {
        GatewayPolicy policy = context.getPolicy();
        if (!policy.getRetryPolicy().isEnabled()) {
            return doExecute(context, proxy, headers, responseType);
        }

        int maxRetries = policy.getRetryPolicy().getMaxRetries();
        GatewayResult<T> lastResult = null;

        while (context.getRetryCount() <= maxRetries) {
            lastResult = doExecute(context, proxy, headers, responseType);

            if (lastResult.isSuccess()) {
                return lastResult;
            }

            if (context.getRetryCount() >= maxRetries) {
                break;
            }

            if (!shouldRetry(lastResult, policy)) {
                break;
            }

            long delay = policy.getRetryPolicy().calculateDelay(context.getRetryCount() + 1);
            sleep(delay);
            context.incrementRetryCount();
        }

        return lastResult;
    }

    private <T> boolean shouldRetry(GatewayResult<T> result, GatewayPolicy policy) {
        if (result.getData() != null && result.getCode() != null) {
            return policy.getRetryPolicy().getRetryableErrorCodes().contains(result.getCode());
        }
        return false;
    }

    private <T> GatewayResult<T> doExecute(GatewayContext context, Proxy proxy,
                                           Map<String, String> headers, Class<T> responseType) {
        String url = context.getPath();
        String httpMethod = context.getMethod();
        Object request = context.getRequest();
        GatewayPolicy policy = context.getPolicy();

        int connectTimeout = policy.getTimeoutPolicy().getConnectTimeoutMs();
        int readTimeout = policy.getTimeoutPolicy().getReadTimeoutMs();

        String body = request == null ? null : gson.toJson(request);
        InputStream content = (body == null) ? null : new ByteArrayInputStream(body.getBytes(Charset.forName(DEFAULT_CHARSET)));

        HttpsURLConnection conn = null;
        try {
            URL u = new URL(url);
            conn = (HttpsURLConnection) (proxy != null ? u.openConnection(proxy) : u.openConnection());
            conn.setSSLSocketFactory(socketFactory);
            conn.setRequestMethod(httpMethod);
            conn.setConnectTimeout(connectTimeout);
            conn.setReadTimeout(readTimeout);
            conn.setUseCaches(false);
            conn.setInstanceFollowRedirects(false);

            if (headers != null) {
                for (Map.Entry<String, String> header : headers.entrySet()) {
                    conn.addRequestProperty(header.getKey(), header.getValue());
                }
            }
            conn.addRequestProperty(CONTENT_TYPE, APPLICATION_JSON);
            conn.addRequestProperty(ACCEPT, APPLICATION_JSON);

            if (content != null && isValidRequestFor(httpMethod)) {
                conn.setDoOutput(true);
                java.io.OutputStream output = conn.getOutputStream();
                try {
                    byte[] buffer = new byte[8192];
                    for (int bytes = content.read(buffer); bytes != -1; bytes = content.read(buffer)) {
                        output.write(buffer, 0, bytes);
                    }
                } finally {
                    output.close();
                    content.close();
                }
            }

            int responseCode = conn.getResponseCode();
            String responseBody = readResponseBody(conn);

            GatewayResult<T> result = new GatewayResult<T>();
            result.setApiName(context.getApiName());
            result.setRequestTime(context.getStartTime());
            result.setResponseTime(System.currentTimeMillis());
            result.setDurationMs(System.currentTimeMillis() - context.getStartTime());
            result.setRetryCount(context.getRetryCount());

            if (responseCode >= 200 && responseCode < 300) {
                T data = gson.fromJson(responseBody, responseType);
                result.setSuccess(true);
                result.setCode(GatewayErrorCode.SUCCESS.getCode());
                result.setMessage(GatewayErrorCode.SUCCESS.getMessage());
                result.setData(data);

                try {
                    if (data != null) {
                        Method getStatusMethod = data.getClass().getMethod("getStatus");
                        Method getErrorCodeMethod = data.getClass().getMethod("getErrorCode");
                        Method getErrorMessageMethod = data.getClass().getMethod("getErrorMessage");
                        Object status = getStatusMethod.invoke(data);
                        Object errorCode = getErrorCodeMethod.invoke(data);
                        Object errorMessage = getErrorMessageMethod.invoke(data);

                        if (status != null && !"success".equalsIgnoreCase(status.toString())) {
                            result.setSuccess(false);
                            result.setCode(errorCode != null ? errorCode.toString() : GatewayErrorCode.SERVICE_ERROR.getCode());
                            result.setMessage(errorMessage != null ? errorMessage.toString() : GatewayErrorCode.SERVICE_ERROR.getMessage());
                        }
                    }
                } catch (Exception ignored) {
                }
            } else {
                result.setSuccess(false);
                GatewayErrorCode errorCode = fromHttpStatus(responseCode);
                result.setCode(errorCode.getCode());
                result.setMessage(errorCode.getMessage() + ": " + responseBody);
            }

            return result;

        } catch (java.net.SocketTimeoutException e) {
            throw new GatewayException(GatewayErrorCode.READ_TIMEOUT, context.getApiName(), e);
        } catch (java.net.ConnectException e) {
            throw new GatewayException(GatewayErrorCode.CONNECT_TIMEOUT, context.getApiName(), e);
        } catch (Exception e) {
            throw new GatewayException(GatewayErrorCode.SERVICE_ERROR, context.getApiName(), e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private boolean isValidRequestFor(String httpMethod) {
        return "POST".equalsIgnoreCase(httpMethod)
                || "PUT".equalsIgnoreCase(httpMethod)
                || "DELETE".equalsIgnoreCase(httpMethod)
                || "PATCH".equalsIgnoreCase(httpMethod);
    }

    private String readResponseBody(HttpURLConnection conn) throws Exception {
        java.io.InputStream input;
        if (conn.getResponseCode() >= HttpURLConnection.HTTP_BAD_REQUEST) {
            input = conn.getErrorStream();
        } else {
            input = conn.getInputStream();
        }
        if (input == null) {
            return "";
        }
        try {
            byte[] buffer = new byte[8192];
            java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
            for (int bytes = input.read(buffer); bytes != -1; bytes = input.read(buffer)) {
                output.write(buffer, 0, bytes);
            }
            return new String(output.toByteArray(), Charset.forName(DEFAULT_CHARSET));
        } finally {
            input.close();
        }
    }

    private GatewayErrorCode fromHttpStatus(int httpStatus) {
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

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private <T> GatewayResult<T> handleRateLimited(GatewayContext context, Class<T> responseType) {
        GatewayResult<T> result = GatewayResult.failure(GatewayErrorCode.RATE_LIMITED, context.getApiName());
        result.setDurationMs(context.getElapsedTime());
        return tryFallback(context, result, responseType);
    }

    private <T> GatewayResult<T> handleCircuitOpen(GatewayContext context, Class<T> responseType) {
        GatewayResult<T> result = GatewayResult.failure(GatewayErrorCode.CIRCUIT_OPEN, context.getApiName());
        result.setDurationMs(context.getElapsedTime());
        return tryFallback(context, result, responseType);
    }

    private <T> GatewayResult<T> handleException(GatewayContext context, Exception e, Class<T> responseType) {
        GatewayErrorCode errorCode = GatewayErrorCode.SERVICE_ERROR;
        if (e instanceof GatewayException) {
            errorCode = ((GatewayException) e).getErrorCode();
        }

        GatewayResult<T> result = GatewayResult.failure(errorCode, context.getApiName(), e.getMessage());
        result.setDurationMs(context.getElapsedTime());
        result.setRetryCount(context.getRetryCount());

        return tryFallback(context, result, responseType);
    }

    @SuppressWarnings("unchecked")
    private <T> GatewayResult<T> tryFallback(GatewayContext context, GatewayResult<T> currentResult, Class<T> responseType) {
        GatewayPolicy policy = context.getPolicy();
        FallbackPolicy fallbackPolicy = policy.getFallbackPolicy();

        if (!fallbackPolicy.isEnabled() || fallbackPolicy.getStrategy() == FallbackPolicy.FallbackStrategy.NONE) {
            return currentResult;
        }

        switch (fallbackPolicy.getStrategy()) {
            case RETURN_DEFAULT:
                return handleDefaultFallback(context, fallbackPolicy, responseType);
            case RETURN_CACHED:
                return handleCachedFallback(context, fallbackPolicy, responseType);
            case REDIRECT_TO_BACKUP:
                return handleBackupFallback(context, fallbackPolicy, responseType);
            default:
                return currentResult;
        }
    }

    @SuppressWarnings("unchecked")
    private <T> GatewayResult<T> handleDefaultFallback(GatewayContext context, FallbackPolicy policy, Class<T> responseType) {
        try {
            String defaultJson = policy.getDefaultResponseJson();
            if (defaultJson != null && !defaultJson.isEmpty()) {
                T data = gson.fromJson(defaultJson, responseType);
                GatewayResult<T> result = GatewayResult.fallback(data, context.getApiName(), "default");
                result.setDurationMs(context.getElapsedTime());
                return result;
            }
        } catch (Exception ignored) {
        }
        return GatewayResult.failure(GatewayErrorCode.FALLBACK_FAILED, context.getApiName());
    }

    @SuppressWarnings("unchecked")
    private <T> GatewayResult<T> handleCachedFallback(GatewayContext context, FallbackPolicy policy, Class<T> responseType) {
        try {
            String cacheKey = context.getApiName() + ":" + (context.getRequest() != null ? context.getRequest().hashCode() : "default");
            Object cached = fallbackCache.get(cacheKey, policy.getCacheTtlMs());
            if (cached != null) {
                GatewayResult<T> result = GatewayResult.fallback((T) cached, context.getApiName(), "cache");
                result.setDurationMs(context.getElapsedTime());
                return result;
            }
        } catch (Exception ignored) {
        }
        return GatewayResult.failure(GatewayErrorCode.FALLBACK_FAILED, context.getApiName(), "no cached data available");
    }

    private <T> GatewayResult<T> handleBackupFallback(GatewayContext context, FallbackPolicy policy, Class<T> responseType) {
        return GatewayResult.failure(GatewayErrorCode.FALLBACK_FAILED, context.getApiName(), "backup endpoint fallback not implemented");
    }

    private <T> void cacheFallbackResponse(String apiName, T data, GatewayPolicy policy) {
        if (data == null) {
            return;
        }
        FallbackPolicy fallbackPolicy = policy.getFallbackPolicy();
        if (!fallbackPolicy.isEnabled()) {
            return;
        }
        if (fallbackPolicy.getStrategy() == FallbackPolicy.FallbackStrategy.RETURN_CACHED) {
            String cacheKey = apiName + ":default";
            fallbackCache.put(cacheKey, data);
        }
    }
}
