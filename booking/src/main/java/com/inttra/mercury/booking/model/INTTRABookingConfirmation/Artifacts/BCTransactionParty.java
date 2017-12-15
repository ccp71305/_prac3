package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types.BCTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Party;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BCTransactionParty extends Party {
    private BCTransactionPartyRole role;

}
