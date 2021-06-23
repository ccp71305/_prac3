package com.inttra.mercury.visibility.report;

import com.amazonaws.auth.AWS4Signer;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.http.AWSRequestSigningApacheInterceptor;
import com.google.common.base.Strings;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;

import java.util.function.Function;

public class Utils {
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

    public static AWS4Signer createAWS4Signer(String elasticSearchServiceName, String awsRegion) {
        AWS4Signer signer = new AWS4Signer();
        signer.setServiceName(elasticSearchServiceName);
        signer.setRegionName(awsRegion);
        return signer;
    }

    public static AWSRequestSigningApacheInterceptor createAWSRequestSigningApacheInterceptor(String elasticSearchServiceName, AWS4Signer signer, AWSCredentialsProvider credentialsProvider) {
        return new AWSRequestSigningApacheInterceptor(elasticSearchServiceName, signer, credentialsProvider);
    }

    public static RestHighLevelClient createElasticSearchClient(String elasticSearchUrl, AWSRequestSigningApacheInterceptor interceptor) {
        return new RestHighLevelClient(RestClient.builder(HttpHost.create(elasticSearchUrl))
                .setHttpClientConfigCallback(hacb -> hacb.addInterceptorLast(interceptor)));
    }
}
