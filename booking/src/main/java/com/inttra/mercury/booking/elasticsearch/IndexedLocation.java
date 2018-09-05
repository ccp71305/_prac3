package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;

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
	
	public IndexedLocation(Location location, LocationAdditionalInfo locationAdditionalInfo) {
		if (locationAdditionalInfo != null) {
			Geography geo = locationAdditionalInfo.getGeography();
			if (geo != null) {
				this.city = geo.getLocationName();
				this.identifierType = LocationIdentifierType.UNLOC;
				this.identifierValue = geo.getUnLocode();
				this.subdivision = geo.getSubdivisionName();
				this.countryName = geo.getCountryName();
			}
			Country country = locationAdditionalInfo.getCountry();
			if (country != null) {
				this.countryName = country.getStandardName();
				country.getIdentifiers().stream().filter(x -> x.getType() == CountryIdentifierType.ISOAlpha2).findFirst().map(x -> { 
					this.countryCodeValue = x.getValue(); 
					this.countryCodeType = String.valueOf(x.getType());
					return true;
				});
			}
		}
		else {
			this.city = location.getCity();
			this.identifierType = location.getIdentifierType();
			this.identifierValue = location.getIdentifierValue();
			this.locationResolvedAlias = location.getLocationResolvedAlias();
			this.locationSystemLiteral = location.getLocationSystemLiteral();
			this.locationType = location.getLocationType();
			this.subdivision = location.getSubdivision();
			this.countryCodeType = location.getCountry() != null ? location.getCountry().getCountryCodeType().name() : null;
			this.countryCodeValue = location.getCountry() != null ? location.getCountry().getCountryCodeValue() : null;
			this.countryName = location.getCountry() != null ? location.getCountry().getCountryName() : null;
		}
	}
}
