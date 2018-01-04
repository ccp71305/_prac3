package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class SimpleParty implements Party {

  private PartyRole partyRole;

  private String partyId;

  private String partyAlias;

  public SimpleParty(PartyRole partyRole, String partyId) {
    this.partyRole = partyRole;
    this.partyId = partyId;
    this.partyAlias = null;
  }
}
