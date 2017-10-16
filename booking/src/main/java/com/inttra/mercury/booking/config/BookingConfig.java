package com.inttra.mercury.booking.config;

import com.inttra.mercury.config.ApplicationConfiguration;

public class BookingConfig extends ApplicationConfiguration {
	
	private String regionEndpoint;
	
	private String signingRegion;
	
	private String environment;

	public String getRegionEndpoint() {
		return regionEndpoint;
	}

	public void setRegionEndpoint(String regionEndpoint) {
		this.regionEndpoint = regionEndpoint;
	}

	public String getSigningRegion() {
		return signingRegion;
	}

	public void setSigningRegion(String signingRegion) {
		this.signingRegion = signingRegion;
	}

	public String getEnvironment() {
		return environment;
	}

	public void setEnvironment(String environment) {
		this.environment = environment;
	}
	
}
