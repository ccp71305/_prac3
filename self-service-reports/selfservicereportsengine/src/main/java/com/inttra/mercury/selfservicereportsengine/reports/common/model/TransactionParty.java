package com.inttra.mercury.selfservicereportsengine.reports.common.model;

import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionParty {

    private static final String FIELD_SEPARATOR = "\\$";

    private String name;
    private String type;
    private String companyId;

    public boolean isUndefined() {
        return Strings.isNullOrEmpty(name) && Strings.isNullOrEmpty(type) && Strings.isNullOrEmpty(companyId);
    }

    public static TransactionPartyBuilder builder() {
        return new TransactionPartyBuilder();
    }

    public static TransactionPartyBuilder builder(String partyStr) {
        return new TransactionPartyBuilder(partyStr);
    }


    public static class TransactionPartyBuilder {
        private String name;
        private String type;
        private String companyId;

        TransactionPartyBuilder() {
        }

        TransactionPartyBuilder(String partyString) {
            if(!Strings.isNullOrEmpty(partyString)) {
                String[] partyFields = partyString.split(FIELD_SEPARATOR);
                if(partyFields != null && partyFields.length == 3) {
                    this.type = partyFields[0];
                    this.companyId = partyFields[1];
                    this.name = partyFields[2];
                }
            }
        }

        public TransactionPartyBuilder name(String name) {
            this.name = name;
            return this;
        }

        public TransactionPartyBuilder type(String type) {
            this.type = type;
            return this;
        }

        public TransactionPartyBuilder companyId(String companyId) {
            this.companyId = companyId;
            return this;
        }

        public TransactionParty build() {
            return new TransactionParty(name, type, companyId);
        }

        public String toString() {
            return "BookingParty.BookingPartyBuilder(name=" + this.name + ", type=" + this.type + ", companyId=" + this.companyId + ")";
        }
    }
}
