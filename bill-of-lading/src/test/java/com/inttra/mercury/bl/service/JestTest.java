package com.inttra.mercury.bl.service;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.inttra.mercury.bl.elasticsearch.Searcher;
import com.inttra.mercury.elasticsearch.JestClientBuilder;
import com.inttra.mercury.elasticsearch.JestClientRetryHandler;
import io.searchbox.client.JestClient;
import io.searchbox.core.SearchResult;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class JestTest {
    public static final String ENDPOINT_URL = "https://search-inttra2-qa-es-bk-search-pp2qouzowny5ofoszywwqmmkkm.us-east-1.es.amazonaws.com";

    public static void main(String[] args) {
        Searcher searcher = new Searcher(jestClient());
        SearchResult sr = searcher.findBooking("BL-2007134003", "CA20");
        System.out.println(sr.getSourceAsString());
    }

    private static JestClient jestClient() {
        AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
        AWSSigner awsSigner = new AWSSigner(
                awsCredentialsProvider,
                "us-east-1",
                "es",
                () -> LocalDateTime.now(ZoneOffset.UTC)
            );
        AWSSigningRequestInterceptor requestInterceptor = new AWSSigningRequestInterceptor(awsSigner);
        JestClientRetryHandler jestClientRetryHandler = new JestClientRetryHandler(1);
        JestClientBuilder jestClientBuilder = new JestClientBuilder(
                requestInterceptor,
                ENDPOINT_URL,
                jestClientRetryHandler
            );
        return jestClientBuilder.getJestClient();
    }
}
