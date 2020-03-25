package com.inttra.mercury.booking.reporting;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReferenceReport {

    private String referenceType;

    private String referenceValue;

    public ReferenceReport(TransactionReference transactionReference) {
        if (transactionReference != null) {
            this.referenceType = transactionReference.calcReferenceType();
            this.referenceValue = transactionReference.getReferenceValue();
        }
    }
}
