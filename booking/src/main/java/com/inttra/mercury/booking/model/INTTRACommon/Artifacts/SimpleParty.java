package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class SimpleParty implements Party {

    private PartyRole partyRole;

    private String partyId;

    private String partyAlias;

    private String partyName;
    
    private String partyScac;
    
    @Override
    public PartyRole calcPartyRole() {
    	return partyRole;
    }
}
