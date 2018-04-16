package com.inttra.mercury.booking.inbound.confirmation.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.inbound.confirmation.types.BCHaulagePartyType;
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
    public PartyRole calcPartyRole() {
        return role.getValue();
    }
    
    @Override
    public PartyRole getPartyRole() {
    	return calcPartyRole();
    }
}
