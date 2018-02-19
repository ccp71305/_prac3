package com.inttra.mercury.booking.config;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import lombok.Data;

@Data
public class ElasticsearchConfig {

	@NotNull
	@NotEmpty
	private String endpointUrl;
	
	private String region;
	
	private String username;
	
	private String password;
	
	private Integer numberOfShards = 3;
	
	private Integer numberOfReplicas = 1;
}
