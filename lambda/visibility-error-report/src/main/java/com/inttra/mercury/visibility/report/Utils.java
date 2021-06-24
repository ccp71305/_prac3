package com.inttra.mercury.visibility.report;

import com.amazonaws.auth.AWS4Signer;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.http.AWSRequestSigningApacheInterceptor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;

import java.io.IOException;
import java.util.Objects;
import java.util.function.Function;

public class Utils {
    public static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    public static final String EMPTY_OBJ = "{}";

    /**
     * Get an environment property and convert it to the desired type, with a
     * default value if the property is not set.
     */
    public static <T> T getenv(String key, Function<String, T> convert, T ifMissing) {
        String value = System.getenv(key);
        return !Strings.isNullOrEmpty(value) ? convert.apply(value) : ifMissing;
    }

    /**
     * Get an environment property and convert it to the desired type. Will raise
     * an IllegalArgumentException if the property is not set.
     */
    public static <T> T getenv(String key, Function<String, T> convert) {
        String value = System.getenv(key);
        if (!Strings.isNullOrEmpty(value)) {
            return convert.apply(value);
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
        }
    }

    /**
     * Create AWS Signer for Elasticsearch
     */
    public static AWS4Signer createAWS4Signer(String elasticSearchServiceName, String awsRegion) {
        AWS4Signer signer = new AWS4Signer();
        signer.setServiceName(elasticSearchServiceName);
        signer.setRegionName(awsRegion);
        return signer;
    }

    /**
     * Create Interceptor to sing AWS Elasticsearch requests
     */
    public static AWSRequestSigningApacheInterceptor createAWSRequestSigningApacheInterceptor(String elasticSearchServiceName, AWS4Signer signer, AWSCredentialsProvider credentialsProvider) {
        return new AWSRequestSigningApacheInterceptor(elasticSearchServiceName, signer, credentialsProvider);
    }

    /**
     * Create REST client for Elasticsearch, with Interceptor
     */
    public static RestHighLevelClient createElasticSearchClient(String elasticSearchUrl, AWSRequestSigningApacheInterceptor interceptor) {
        return new RestHighLevelClient(RestClient.builder(HttpHost.create(elasticSearchUrl))
                .setHttpClientConfigCallback(hacb -> hacb.addInterceptorLast(interceptor)));
    }

    /**
     *  Convert String to Class using ObjectMapper
     */
    public static <E> E fromJson(ObjectMapper objectMapper, String jsonString, Class<E> clazz) {
        if ( jsonString == null || jsonString.isEmpty()) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return objectMapper.readValue(jsonString, clazz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     *  Convert String to TypeReference using ObjectMapper
     */
    public static <E> E fromJson(ObjectMapper objectMapper, String jsonString, TypeReference<E> typeReference) {
        if ( jsonString == null || jsonString.isEmpty()) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return objectMapper.readValue(jsonString, typeReference);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     *  Convert Object to String ObjectMapper
     */
    public static String toJson(ObjectMapper objectMapper, Object object) {
        if (Objects.isNull(object)) {
            return EMPTY_OBJ;
        }
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
