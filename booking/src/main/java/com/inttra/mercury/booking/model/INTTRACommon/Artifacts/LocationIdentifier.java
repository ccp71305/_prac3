package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@DynamoDBDocument
public class LocationIdentifier {
    private LocationType locationType;
    private LocationIdentifierType identifierType;
    private String identifierValue;
}
