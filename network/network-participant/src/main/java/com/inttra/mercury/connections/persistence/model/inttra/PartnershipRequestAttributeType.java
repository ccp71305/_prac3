package com.inttra.mercury.connections.persistence.model.inttra;

import com.inttra.mercury.connections.model.connectionrules.DataField;
import lombok.Getter;

public enum PartnershipRequestAttributeType {
    BookingNumber(3, DataField.BOOKING_NUMBER.getFieldName()),
    BLNumber(4, DataField.BILL_OF_LADING_NUMBER.getFieldName()),
    CustomerNumber(5, DataField.CUSTOMER_NUMBER.getFieldName()),
    ContractNumber(6, DataField.CONTRACT_NUMBER.getFieldName()),
    AnnualTEUVolume(7, DataField.TEU_VOLUME.getFieldName());

    @Getter
    private int code;

    @Getter
    private String dataFieldName;

    private PartnershipRequestAttributeType(int code, String dataFieldName) {
        this.code = code;
        this.dataFieldName = dataFieldName;
    }
}
