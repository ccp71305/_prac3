package com.inttra.mercury.paymentterms.model;

public enum PaymentTermStatusType {


    ENROLLED("Enrolled"), UNENROLLED("Un-Enrolled"),ACCEPTED("Accepted");
    private final String status;

    PaymentTermStatusType(String status) {
        this.status = status;
    }

    public String getStatus() {
        return this.status;
    }

}
