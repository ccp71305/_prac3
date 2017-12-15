package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Document;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Party;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class BRTransactionParty extends Party {

  private BRTransactionPartyRole role;

  private List<Document> requestedDocuments = new ArrayList<Document>();

  public void addRequestedDocument(Document document) {
    if (this.requestedDocuments == null) {
      this.requestedDocuments = new ArrayList<Document>();
    }

    this.requestedDocuments.add(document);
  }
}
