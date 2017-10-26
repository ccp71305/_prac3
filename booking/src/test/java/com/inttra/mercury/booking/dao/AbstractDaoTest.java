package com.inttra.mercury.booking.dao;

import org.testng.annotations.AfterGroups;
import org.testng.annotations.BeforeGroups;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;

public class AbstractDaoTest {
	
	private static AmazonDynamoDB client;
	
	private static DynamoDBMapper mapper;
	
	protected static final DynamoDBMapper getMapper() {
		return mapper;
	}
	
	@BeforeGroups(groups = { "integration" })
	public static void initClient() throws Exception {
		String regionEndpoint = System.getProperty("regionEndpoint");
		String signingRegion = System.getProperty("signingRegion");
		if (regionEndpoint != null && signingRegion != null) {
			client = DynamoSupport.newClient(regionEndpoint, signingRegion);
		}
		else {
			client = DynamoSupport.newClient();
		}
		String environment = System.getProperty("environment");
		mapper = DynamoSupport.newMapper(client, environment);
	}
	
	@AfterGroups(groups = { "integration" })
	public static void destroyClient() throws Exception {
		if (client != null) {
			client.shutdown();
		}
	}

}
