package com.inttra.mercury.reportbridge.booking.persistence.model;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import lombok.Data;

@Data
public class BookingReference {
    private String referenceType;
    private String referenceValue;

    public BookingReference(TransactionReference transactionReference) {
        this.referenceType = transactionReference.calcReferenceType();
        this.referenceValue = transactionReference.getReferenceValue();
    }
}
