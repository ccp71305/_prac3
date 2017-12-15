package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types.BCHaulageDateType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BCHaulageDate extends Date {
    private BCHaulageDateType haulageDateType;
}
