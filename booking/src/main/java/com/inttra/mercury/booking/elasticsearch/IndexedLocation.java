package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IndexedLocation {

	private String city;
	
	private LocationIdentifierType identifierType;
	
	private String identifierValue;
	
	private String locationResolvedAlias;
	
	private String locationSystemLiteral;
	
	private LocationType locationType;
	
	private String subdivision;
	
	private String countryCodeType;
	
	private String countryCodeValue;
	
	private String countryName;
	
	public IndexedLocation(Location location) {
		this.city = location.getCity();
		this.identifierType = location.getIdentifierType();
		this.identifierValue = location.getIdentifierValue();
		this.locationResolvedAlias = location.getLocationResolvedAlias();
		this.locationSystemLiteral = location.getLocationSystemLiteral();
		this.locationType = location.getLocationType();
		this.subdivision = location.getSubdivision();
		this.countryCodeType = location.getCountry() != null ? location.getCountry().getCountryCodeType() : null;
		this.countryCodeValue = location.getCountry() != null ? location.getCountry().getCountryCodeValue() : null;
		this.countryName = location.getCountry() != null ? location.getCountry().getCountryName() : null;
	}
}
