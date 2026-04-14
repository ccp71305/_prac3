package com.inttra.mercury.booking.config;

import jakarta.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import com.inttra.mercury.booking.elasticsearch.ElasticsearchSupport;
import com.inttra.mercury.cloudsdk.config.ElasticSearchServiceConfig;

import lombok.Data;

@Data
public class ElasticsearchConfig implements ElasticSearchServiceConfig {

	@NotNull
	@NotEmpty
	private String endpointUrl;
	
	private String region;
	
	private String service = ElasticsearchSupport.AWS_SERVICE_NAME;
	
	private String username;
	
	private String password;
	
	private Integer numberOfShards = 3;
	
	private Integer numberOfReplicas = 1;
	
	private boolean indexingEnabled = false;
	
	private int connTimeoutMillis = 3000;
	
	private int readTimeoutMillis = 3000;
	
	private int maxRetries = 3;
	
}
