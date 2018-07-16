package com.inttra.mercury.containertracking.lambda;

import com.inttra.mercury.booking.lambda.HandlerSupport;
import com.inttra.mercury.containertracking.athena.CreateTables;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;

public class CreateTablesHandler {

	private static final String CONTAINER_TRACKING_TABLES_BUCKET_PROPERTY = "containerTrackingTablesBucket";
	
	private static final String CONTAINER_TRACKING_QUERY_RESULTS_BUCKET_PROPERTY = "containerTrackingQueryResultsBucket";

	public static final String ENVIRONMENT_PROPERTY = "environment";
	
	public static final String AWS_DEFAULT_REGION_PROPERTY = "AWS_DEFAULT_REGION"; 
	
	static {
		HandlerSupport.configureLogging();
	}
	
	private String tablesBucket;
	
	private String queryResultsBucket;
	
	private String environment;
	
	private String region;

	public CreateTablesHandler() {
		this.tablesBucket = HandlerSupport.getenv(CONTAINER_TRACKING_TABLES_BUCKET_PROPERTY, x -> x);
		this.queryResultsBucket = HandlerSupport.getenv(CONTAINER_TRACKING_QUERY_RESULTS_BUCKET_PROPERTY, x -> x);
		this.environment = HandlerSupport.getenv(ENVIRONMENT_PROPERTY, x -> x);
		this.region = HandlerSupport.getenv(AWS_DEFAULT_REGION_PROPERTY, x -> x);
				
	}
	
	public boolean handle() throws Exception {
		new CreateTables().run(ContainerTrackingConfig.builder().tablesBucket(tablesBucket).queryResultsBucket(queryResultsBucket).environment(environment).region(region).build());
		return true;
	}
}
