package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import java.util.List;

@DynamoDBDocument
public class SimpleParty extends TransactionParty {
    public SimpleParty() {
    }

    public static SimplePartyBuilder builder() {
        return new SimplePartyBuilder();
    }

    public void setPartyRole(PartyRole partyRole) {
        super.setPartyRole(partyRole.toString());
    }

    public static class SimplePartyBuilder extends TransactionPartyBuilder {

        protected SimplePartyBuilder() {
            super();
        }

        @Override
        public SimplePartyBuilder partyRole(String partyRole) {
            super.partyRole(partyRole);
            return this;
        }

        @Override
        public SimplePartyBuilder partyINTTRACompanyId(String partyINTTRACompanyId) {
            super.partyINTTRACompanyId(partyINTTRACompanyId);
            return this;
        }

        @Override
        public SimplePartyBuilder partyAlias(String partyAlias) {
            super.partyAlias(partyAlias);
            return this;
        }

        @Override
        public SimplePartyBuilder partyName1(String partyName1) {
            super.partyName1(partyName1);
            return this;
        }

        @Override
        public SimplePartyBuilder partyName2(String partyName2) {
            super.partyName2(partyName2);
            return this;
        }

        @Override
        public SimplePartyBuilder dunsNumber(String dunsNumber) {
            super.dunsNumber(dunsNumber);
            return this;
        }

        @Override
        public SimplePartyBuilder passThroughCode(String passThroughCode) {
            super.passThroughCode(passThroughCode);
            return this;
        }

        @Override
        public SimplePartyBuilder address(Address address) {
            super.address(address);
            return this;
        }

        @Override
        public SimplePartyBuilder contacts(List<Contact> contacts) {
            super.contacts(contacts);
            return this;
        }

        @Override
        public SimplePartyBuilder requestedDocuments(List<Document> requestedDocuments) {
            super.requestedDocuments(requestedDocuments);
            return this;
        }

        @Override
        public SimplePartyBuilder charges(List<Charge> charges) {
            super.charges(charges);
            return this;
        }

        @Override
        public SimplePartyBuilder partyResolvedAlias(String partyResolvedAlias) {
            super.partyResolvedAlias(partyResolvedAlias);
            return this;
        }

        @Override
        public SimplePartyBuilder partyScac(String partyScac) {
            super.partyScac(partyScac);
            return this;
        }

        public SimplePartyBuilder partyRole(PartyRole partyRole) {
            partyRole(partyRole.toString());
            return this;
        }

        public SimplePartyBuilder partyId(String partyId) {
            partyINTTRACompanyId(partyId);
            return this;
        }

        public SimpleParty build() {
            SimpleParty s = new SimpleParty();
            s.setPartyRole(this.partyRole);
            s.setPartyINTTRACompanyId(this.partyINTTRACompanyId);
            s.setPartyAlias(this.partyAlias);
            s.setPartyName1(this.partyName1);
            s.setPartyName2(this.partyName2);
            s.setDunsNumber(this.dunsNumber);
            s.setPassThroughCode(this.passThroughCode);
            s.setAddress(this.address);
            s.setContacts(this.contacts);
            s.setRequestedDocuments(this.requestedDocuments);
            s.setCharges(this.charges);
            s.setPartyResolvedAlias(this.partyResolvedAlias);
            s.setPartyScac(this.partyScac);
            return s;
        }

        public String toString() {
            return "com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty.SimplePartyBuilder()";
        }
    }
}
