package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRHaulageDateType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
public class BRHaulageDate extends Date {

    private BRHaulageDateType haulageDateType;
}
