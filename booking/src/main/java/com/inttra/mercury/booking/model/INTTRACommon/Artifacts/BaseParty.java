package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@DynamoDBDocument
@Data
@NoArgsConstructor
@JsonPropertyOrder({"partyINTTRACompanyId" , "partyAlias" , "partyName" , "dunsNumber" , "passThroughCode" , "address" , "contacts"})
public abstract class BaseParty {

  private String partyINTTRACompanyId;

  private String partyAlias;

  private String partyName;

  private String dunsNumber;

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
