package com.inttra.mercury.blfeed.model.types;

public enum DocumentType {
    BillOfLading(1),
    SeaWayBill(2),
    MemoBill(3);

    private final int type;

    DocumentType(int type) {
        this.type = type;
    }

    public static DocumentType fromValue(int v) {
        for (DocumentType documentType : DocumentType.values()) {
            if (documentType.type == v) {
                return documentType;
            }
        }
        throw new IllegalArgumentException();
    }
}
