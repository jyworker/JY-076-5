package com.iyzipay.gateway;

import com.iyzipay.gateway.core.ApiGateway;
import com.iyzipay.gateway.model.GatewayResult;

import java.net.Proxy;
import java.util.Map;

public class GatewayHttpClient {

    private final ApiGateway gateway;

    private static class Holder {
        private static final GatewayHttpClient INSTANCE = new GatewayHttpClient();
    }

    public static GatewayHttpClient getInstance() {
        return Holder.INSTANCE;
    }

    private GatewayHttpClient() {
        this.gateway = ApiGateway.getInstance();
        GatewayBootstrap.init();
    }

    public <T> T get(String apiName, String url, Proxy proxy, Class<T> responseType) {
        return get(apiName, url, proxy, new java.util.HashMap<String, String>(), null, responseType);
    }

    public <T> T get(String apiName, String url, Proxy proxy, Map<String, String> headers,
                     Object request, Class<T> responseType) {
        GatewayResult<T> result = gateway.execute(apiName, url, proxy, "GET", headers, request, responseType);
        if (result.isSuccess() || result.isFallbackUsed()) {
            return result.getData();
        }
        throw new com.iyzipay.exception.HttpClientException(
                result.getMessage(),
                new RuntimeException("Gateway error: " + result.getCode())
        );
    }

    public <T> T post(String apiName, String url, Proxy proxy, Map<String, String> headers,
                      Object request, Class<T> responseType) {
        GatewayResult<T> result = gateway.execute(apiName, url, proxy, "POST", headers, request, responseType);
        if (result.isSuccess() || result.isFallbackUsed()) {
            return result.getData();
        }
        throw new com.iyzipay.exception.HttpClientException(
                result.getMessage(),
                new RuntimeException("Gateway error: " + result.getCode())
        );
    }

    public <T> T put(String apiName, String url, Proxy proxy, Map<String, String> headers,
                     Object request, Class<T> responseType) {
        GatewayResult<T> result = gateway.execute(apiName, url, proxy, "PUT", headers, request, responseType);
        if (result.isSuccess() || result.isFallbackUsed()) {
            return result.getData();
        }
        throw new com.iyzipay.exception.HttpClientException(
                result.getMessage(),
                new RuntimeException("Gateway error: " + result.getCode())
        );
    }

    public <T> T delete(String apiName, String url, Proxy proxy, Map<String, String> headers,
                        Object request, Class<T> responseType) {
        GatewayResult<T> result = gateway.execute(apiName, url, proxy, "DELETE", headers, request, responseType);
        if (result.isSuccess() || result.isFallbackUsed()) {
            return result.getData();
        }
        throw new com.iyzipay.exception.HttpClientException(
                result.getMessage(),
                new RuntimeException("Gateway error: " + result.getCode())
        );
    }

    public <T> GatewayResult<T> executeWithResult(String apiName, String url, Proxy proxy,
                                                   String httpMethod, Map<String, String> headers,
                                                   Object request, Class<T> responseType) {
        return gateway.execute(apiName, url, proxy, httpMethod, headers, request, responseType);
    }
}
