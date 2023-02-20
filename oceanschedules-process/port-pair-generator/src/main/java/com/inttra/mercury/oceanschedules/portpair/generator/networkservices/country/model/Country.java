package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.country.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import static com.inttra.mercury.oceanschedules.portpair.generator.networkservices.country.model.CountryIdentifierType.ISOAlpha2;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class Country {
	private Integer id;
	private String standardName;
	private List<CountryIdentifier> identifiers;
	private String status;

	@JsonIgnore
	public String getISOAlpha2() {
		return (identifiers == null || identifiers.isEmpty())
				? null
				: identifiers.stream()
					.filter(countryCode -> ISOAlpha2 == countryCode.getType())
					.findFirst()
					.map(CountryIdentifier::getValue)
					.orElse(null);

	}
}
