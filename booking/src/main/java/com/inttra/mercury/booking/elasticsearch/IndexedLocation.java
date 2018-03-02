package com.inttra.mercury.booking.elasticsearch;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;

public class IndexedLocation {

	private Location location;
	
	public IndexedLocation(Location location) {
		this.location = location;
	}

	public String getCity() {
		return location.getCity();
	}

	public LocationIdentifierType getIdentifierType() {
		return location.getIdentifierType();
	}

	public String getIdentifierValue() {
		return location.getIdentifierValue();
	}

	public String getLocationResolvedAlias() {
		return location.getLocationResolvedAlias();
	}

	public String getLocationSystemLiteral() {
		return location.getLocationSystemLiteral();
	}

	public LocationType getLocationType() {
		return location.getLocationType();
	}

	public String getSubdivision() {
		return location.getSubdivision();
	}
	
	public String getCountryCodeType() {
		return location.getCountry() != null ? location.getCountry().getCountryCodeType() : null;
	}

	public String getCountryCodeValue() {
		return location.getCountry() != null ? location.getCountry().getCountryCodeValue() : null;
	}

	public String getCountryName() {
		return location.getCountry() != null ? location.getCountry().getCountryName() : null;
	}
}
