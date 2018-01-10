package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;

@DynamoDBDocument
@Data
@NoArgsConstructor
@JsonPropertyOrder({
    "partyINTTRACompanyId",
    "partyAlias",
    "partyName",
    "dunsNumber",
    "passThroughCode",
    "address",
    "contacts"
})
public abstract class BaseParty {

    @Max(35)
    private String partyINTTRACompanyId;

    @Max(35)
    private String partyAlias;

    @Max(35)
    private String partyName;

    @Max(35)
    private String dunsNumber;

    @Max(35)
    private String passThroughCode;

    private Address address;

    private List<Contact> contacts = new ArrayList<Contact>();

    @JsonIgnore
    public void addContact(Contact contact) {
        if (this.contacts == null) {
            this.contacts = new ArrayList<Contact>();
        }
        this.contacts.add(contact);
    }

    @JsonIgnore
    public abstract PartyRole getPartyRole();

    @JsonIgnore
    public String getPartyId() {
        return partyINTTRACompanyId;
    }
}
