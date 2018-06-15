package com.inttra.mercury.booking.athena;

import java.util.Arrays;

import com.amazonaws.regions.DefaultAwsRegionProviderChain;
import com.amazonaws.regions.Regions;
import com.inttra.mercury.booking.config.ContainerEventsConfig;

public class AthenaSupport {

	public static final String calcRegion(ContainerEventsConfig containerEventsConfig) {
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
