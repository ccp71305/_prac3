package com.inttra.mercury.booking.elasticsearch;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.AwsRegionProvider;
import com.amazonaws.regions.DefaultAwsRegionProviderChain;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.elasticsearch.JestClientBuilder;

import io.searchbox.client.JestClient;
import io.searchbox.client.JestClientFactory;
import io.searchbox.client.config.HttpClientConfig;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

public class ElasticsearchSupport {

	private static final Logger logger = LoggerFactory.getLogger(ElasticsearchSupport.class);

	public static final String AWS_SERVICE_NAME = "es";
	
	public static final String INDEX_NAME = "booking";
	
	public static final JestClient newClient(BookingConfig bookingConfig) {
		if (bookingConfig.getElasticsearchConfig().getUsername() != null) {
			return newLocalClient(bookingConfig.getElasticsearchConfig().getEndpointUrl(),
					bookingConfig.getElasticsearchConfig().getUsername(),
					bookingConfig.getElasticsearchConfig().getPassword());
		}
		else {
			return newAwsClient(bookingConfig.getElasticsearchConfig().getEndpointUrl(),
					bookingConfig.getElasticsearchConfig().getRegion());
		}
	}
	
	public static final JestClient newAwsClient(String endpointUrl, String region) {

		AWSCredentialsProvider credProvider = new DefaultAWSCredentialsProviderChain();
		
		AwsRegionProvider regionProvider = new DefaultAwsRegionProviderChain();

        AWSSigner awsSigner = new AWSSigner(credProvider, 
        		region != null ? region : regionProvider.getRegion(),
                AWS_SERVICE_NAME,
                () -> LocalDateTime.now(ZoneOffset.UTC));

        AWSSigningRequestInterceptor requestInterceptor =
                new AWSSigningRequestInterceptor(awsSigner);
        
        JestClient client = new JestClientBuilder(requestInterceptor, endpointUrl).getJestClient();
        
        logger.info(String.format("Connected to AWS Elasticsearch at %s", endpointUrl));
        
        return client;
	}
	
	public static final JestClient newLocalClient(String endpointUrl, String username, String password) {

		JestClientFactory factory = new JestClientFactory();

		if (username != null && password != null) {
			factory.setHttpClientConfig(new HttpClientConfig.Builder(endpointUrl)
					.defaultCredentials(username, password)
					.build());
		}
		
		JestClient client = factory.getObject();
		
		logger.info(String.format("Connected to Elasticsearch at %s as user %s", endpointUrl, username));
		
		return client;
		        
	}
}
