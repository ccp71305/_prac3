package com.inttra.mercury.booking.config;

import lombok.Data;

@Data
public class ContainerEventsConfig {

	private String environment;
	
	private String s3Bucket;
	
	private String region;

}
