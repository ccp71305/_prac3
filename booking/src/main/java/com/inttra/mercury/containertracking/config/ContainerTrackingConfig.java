package com.inttra.mercury.containertracking.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContainerTrackingConfig {

	private String environment;
	
	private String tablesBucket;
	
	private String region;
	
	private String queryResultsBucket;

	private String dataPipelineId;
}
