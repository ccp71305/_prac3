package com.inttra.mercury.selfservicereportsengine.reports.common.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants.REFERENCE_TYPE;
import static com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants.REFERENCE_VALUE;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionReference {

    private static final String FIELD_SEPARATOR = "\\$";

    private String type;
    private String value;

    public static TransactionReferenceBuilder builder() {
        return new TransactionReferenceBuilder();
    }

    public static TransactionReferenceBuilder builder(String referenceStr) {
        return new TransactionReferenceBuilder(referenceStr);
    }

    public static TransactionReferenceBuilder builder(JsonNode jsonNode) {
        return new TransactionReferenceBuilder(jsonNode);
    }

    public static class TransactionReferenceBuilder {
        private String type;
        private String value;

        TransactionReferenceBuilder() {
        }

        TransactionReferenceBuilder(String referenceStr) {
            if(!Strings.isNullOrEmpty(referenceStr)) {
                String[] referenceFields = referenceStr.split(FIELD_SEPARATOR);
                if(referenceFields != null && referenceFields.length == 2) {
                    this.type = referenceFields[0];
                    this.value = referenceFields[1];
                }
            }
        }

        TransactionReferenceBuilder(JsonNode jsonNode) {
            if(jsonNode != null) {
                this.type = jsonNode.has(REFERENCE_TYPE) ? jsonNode.get(REFERENCE_TYPE).asText() : null;
                this.value = jsonNode.has(REFERENCE_VALUE) ? jsonNode.get(REFERENCE_VALUE).asText() : null;
            }
        }

        public TransactionReferenceBuilder type(String type) {
            this.type = type;
            return this;
        }

        public TransactionReferenceBuilder value(String value) {
            this.value = value;
            return this;
        }

        public TransactionReference build() {
            return new TransactionReference(type, value);
        }

        public String toString() {
            return "TransactionReference.TransactionReferenceBuilder(type=" + this.type + ", value=" + this.value + ")";
        }
    }
}
