package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
@JsonPropertyOrder({"locationDate"})
// This class will be removed in future refactor
public class TransportLocation extends Location {
	public TransportLocation(Location location) {
		setCity(location.getCity());
		setCountry(location.getCountry());
		setIdentifierType(location.getIdentifierType());
		setIdentifierValue(location.getIdentifierValue());
		setLocationDates(location.getLocationDates());
		setLocationResolvedAlias(location.getLocationResolvedAlias());
		setLocationSystemLiteral(location.getLocationSystemLiteral());
		setLocationType(location.getLocationType());
		setSubdivision(location.getSubdivision());
	}
}
