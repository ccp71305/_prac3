package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types.BCHaulagePartyType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.BaseParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
public class BCHaulageParty extends BaseParty implements Party {
    private BCHaulagePartyType role;

    @Override
    public PartyRole getPartyRole() {
        return role.getValue();
    }
}
