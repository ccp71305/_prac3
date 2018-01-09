package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@EqualsAndHashCode
@DynamoDBDocument
@JsonPropertyOrder({ "identifierType", "identifierValue", "city", "subdivision", "country", "locationSystemLiteral" })
public class Location {

    private LocationIdentifierType identifierType;

    private String identifierValue;

    @Size(max = 256)
    private String city;

    @Size(max = 70)
    private String subdivision;

    private Country country;

    private String locationSystemLiteral;

}
