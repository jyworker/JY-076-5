package com.iyzipay.model;

import com.iyzipay.HashValidator;
import com.iyzipay.HttpClient;
import com.iyzipay.Options;
import com.iyzipay.ResponseSignatureGenerator;
import com.iyzipay.gateway.GatewayHttpClient;
import com.iyzipay.request.CreatePaymentRequest;
import com.iyzipay.request.RetrievePaymentRequest;

import java.util.Arrays;

public class Payment extends PaymentResource implements ResponseSignatureGenerator {

    private static final String API_NAME_CREATE = "payment";
    private static final String API_NAME_RETRIEVE = "payment_detail";

    public boolean verifySignature(String secretKey) {
        String calculated = generateSignature(secretKey,
                Arrays.asList(getPaymentId(), getCurrency(), getBasketId(),
                        getConversationId(), getPaidPrice(), getPrice()));
        return HashValidator.hashValid(getSignature(), calculated);
    }

    public static Payment create(CreatePaymentRequest request, Options options) {
        String path = "/payment/auth";
        return GatewayHttpClient.getInstance().post(API_NAME_CREATE,
                options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                Payment.class);
    }

    public static Payment retrieve(RetrievePaymentRequest request, Options options) {
        String path = "/payment/detail";
        return GatewayHttpClient.getInstance().post(API_NAME_RETRIEVE,
                options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                Payment.class);
    }

    public static Payment createDirect(CreatePaymentRequest request, Options options) {
        String path = "/payment/auth";
        return HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                Payment.class);
    }

    public static Payment retrieveDirect(RetrievePaymentRequest request, Options options) {
        String path = "/payment/detail";
        return HttpClient.create().post(options.getBaseUrl() + path,
                getHttpProxy(options),
                getHttpHeadersV2(path, request, options),
                request,
                Payment.class);
    }
}
