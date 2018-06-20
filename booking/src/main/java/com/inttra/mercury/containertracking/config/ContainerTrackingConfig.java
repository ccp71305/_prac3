package com.inttra.mercury.containertracking.config;

import lombok.Data;

@Data
public class ContainerTrackingConfig {

	private String environment;
	
	private String s3Bucket;
	
	private String region;

}
