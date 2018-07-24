package com.inttra.mercury.containertracking.lambda;

import com.inttra.mercury.booking.lambda.HandlerSupport;
import com.inttra.mercury.containertracking.athena.ExtractEvents;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;

public class ExtractEventsHandler {

	private static final String CONTAINER_TRACKING_QUERY_RESULTS_BUCKET_PROPERTY = "containerTrackingQueryResultsBucket";
	
	public static final String ENVIRONMENT_PROPERTY = "environment";
	
	public static final String AWS_DEFAULT_REGION_PROPERTY = "AWS_DEFAULT_REGION"; 
	
	static {
		HandlerSupport.configureLogging();
	}
	
	private String queryResultsBucket;
	
	private String environment;
	
	private String region;

	public ExtractEventsHandler() {
		this.queryResultsBucket = HandlerSupport.getenv(CONTAINER_TRACKING_QUERY_RESULTS_BUCKET_PROPERTY, x -> x);
		this.environment = HandlerSupport.getenv(ENVIRONMENT_PROPERTY, x -> x);
		this.region = HandlerSupport.getenv(AWS_DEFAULT_REGION_PROPERTY, x -> x);
				
	}
	
	public boolean handle(String zip) throws Exception {
		new ExtractEvents().run(ContainerTrackingConfig.builder().environment(environment).region(region).queryResultsBucket(queryResultsBucket).build(), zip);
		return true;
	}
}
