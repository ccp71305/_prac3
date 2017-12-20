package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types.BCTransactionLocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
public class BCTransactionLocation extends Location {

    private BCTransactionLocationType locationType;

    private BCTransactionLocationDate locationDate;
}
