package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.blfeed.model.types.CompanyPartyType;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

//import com.inttra.mercury.blfeed.util.EnumValidator;
//import com.inttra.mercury.blfeed.validation.ValidationContext;

@Data
@DynamoDBDocument
public class TransactionParty {
    private CompanyPartyType partyRole;

    private String partyINTTRACompanyId;

    private String partyAlias;

    private String partyName;

    private String address;

    private List<Contact> contacts = new ArrayList<Contact>();

    private List<Charge> charges = new ArrayList<>();

    @JsonIgnore
    private String partyScac;

    public TransactionParty(CompanyPartyType partyRole, String partyINTTRACompanyId, String partyAlias, String partyName, String address, List<Contact> contacts, List<Charge> charges, String partyResolvedAlias, String partyScac) {
        this.partyRole = partyRole;
        this.partyINTTRACompanyId = partyINTTRACompanyId;
        this.partyAlias = partyAlias;
        this.partyName = partyName;
        this.address = address;
        this.contacts = contacts;
        this.charges = charges;
        this.partyScac = partyScac;
    }

    public TransactionParty() {
    }

    public static TransactionPartyBuilder builder() {
        return new TransactionPartyBuilder();
    }

    public static class TransactionPartyBuilder {
        protected CompanyPartyType partyRole;
        protected String partyINTTRACompanyId;
        protected String partyAlias;
        protected String partyName;
        protected String address;
        protected List<Contact> contacts = new ArrayList<>();
        ;
        protected List<Charge> charges = new ArrayList<>();
        ;
        protected String partyResolvedAlias;
        protected String partyScac;

        protected TransactionPartyBuilder() {
        }

        public TransactionParty build() {
            return new TransactionParty(partyRole, partyINTTRACompanyId, partyAlias, partyName, address, contacts, charges, partyResolvedAlias, partyScac);
        }
    }
}
