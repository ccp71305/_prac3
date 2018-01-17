package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.BaseParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Document;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonPropertyOrder({
        "role",
        "partyINTTRACompanyId",
        "partyAlias",
        "partyName",
        "dunsNumber",
        "passThroughCode",
        "address",
        "contacts",
        "requestedDocuments"
})
public class BRTransactionParty extends BaseParty implements Party {

    private BRTransactionPartyRole role;

    @Valid
    private List<Document> requestedDocuments = new ArrayList<Document>();

    public void addRequestedDocument(Document document) {
        if (this.requestedDocuments == null) {
            this.requestedDocuments = new ArrayList<Document>();
        }

        this.requestedDocuments.add(document);
    }

    @Override
    public PartyRole getPartyRole() {
        return this.role.getValue();
    }
    
    public BRTransactionParty(String inttraCompanyId, BRTransactionPartyRole role) {
    	super();
    	this.setPartyINTTRACompanyId(inttraCompanyId);
    	this.setRole(role);
    }
}
