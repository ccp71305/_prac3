package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;

@Data
@NoArgsConstructor
@EqualsAndHashCode
@DynamoDBDocument
@JsonPropertyOrder({
    "identifierType",
    "identifierValue",
    "city",
    "subdivision",
    "country",
    "locationSystemLiteral"
})
public class Location {

    private LocationIdentifierType identifierType;

    private String identifierValue;

    @Max(256)

    private String city;

    @Max(70)
    private String subdivision;

    @Max(70)
    private Country country;

    private String locationSystemLiteral;
}
