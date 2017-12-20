package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionLocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
public class BRTransactionLocation extends Location {

    private BRTransactionLocationType locationType;

    private BRTransactionLocationDate locationDate;
}
