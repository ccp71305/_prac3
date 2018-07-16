package com.inttra.mercury.containertracking.athena;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Scanner;

import com.amazonaws.regions.DefaultAwsRegionProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.athena.AmazonAthena;
import com.amazonaws.services.athena.AmazonAthenaClientBuilder;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;

public class AthenaSupport {

	public static final String calcRegion(ContainerTrackingConfig containerTrackingConfig) {
		String[] regionChoices = new String[] { 
				String.valueOf(Regions.getCurrentRegion()), 
				containerTrackingConfig.getRegion(), 
				new DefaultAwsRegionProviderChain().getRegion() }; 
		return Arrays.stream(regionChoices)
				.filter(x -> x != null)
				.findFirst()
				.orElse(null);
	}
	
	public static AmazonAthena newClient(ContainerTrackingConfig containerTrackingConfig) {
		AmazonAthena client = AmazonAthenaClientBuilder.standard().withRegion(calcRegion(containerTrackingConfig)).build();
		return client;
	}

	@SuppressWarnings("resource")
	public static final String getResourceAsString(String resource) throws IOException {
		try (InputStream inputStream = AthenaSupport.class.getClassLoader().getResourceAsStream(resource); 
				Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
			return scanner.hasNext() ? scanner.next() : "";
		}
	}

}
