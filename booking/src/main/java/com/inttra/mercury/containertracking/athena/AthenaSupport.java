package com.inttra.mercury.containertracking.athena;

import java.util.Arrays;

import com.amazonaws.regions.DefaultAwsRegionProviderChain;
import com.amazonaws.regions.Regions;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;

public class AthenaSupport {

	public static final String calcRegion(ContainerTrackingConfig containerEventsConfig) {
		String[] regionChoices = new String[] { 
				String.valueOf(Regions.getCurrentRegion()), 
				containerEventsConfig.getRegion(), 
				new DefaultAwsRegionProviderChain().getRegion() }; 
		return Arrays.stream(regionChoices)
				.filter(x -> x != null)
				.findFirst()
				.orElse(null);
	}


}
