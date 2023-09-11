package com.inttra.mercury.connections.persistence.model.inttra;

import com.inttra.mercury.connections.model.connectionrules.DataField;
import lombok.Getter;

// Only used for migration
public enum InttraConnectionRuleAttributeType {
    ACTIVATE_CONNECTION_RULE(1, 1, null),
    EXCLUDED_COUNTRIES(2, 2, null),
    BOOKING_NUMBER(3, 3, DataField.BOOKING_NUMBER),
    B_L_NUMBER(3, 4, DataField.BILL_OF_LADING_NUMBER),
    CUSTOMER_NUMBER(3, 5, DataField.CUSTOMER_NUMBER),
    CONTRACT_NUMBER(3, 6, DataField.CONTRACT_NUMBER),
    ANNUAL_TEU_VOLUME(3, 7, DataField.TEU_VOLUME),
    COUNTRIES_WHERE_RULE_IS_APPLIED(3, 8, null),
    CARRIER_NOTIFICATION(3, 9, null),
    CARRIER_NOTIFICATION_EMAIL_ADDRESSES(3, 10, null),
    CUSTOMER_NOTIFICATION(3, 11, null),
    CUSTOMER_NOTIFICATION_EMAIL_ADDRESSES(3, 12, null);

    @Getter
    private int rule_type_id;

    @Getter
    private int attribute_type_id;

    @Getter
    private DataField dataField;  // ReadOnly , Always perform clone

    private InttraConnectionRuleAttributeType(int rule_type_id, int attribute_type_id, DataField dataField) {
        this.rule_type_id = rule_type_id;
        this.attribute_type_id = attribute_type_id;
        if(dataField != null) {
            this.dataField = (DataField) dataField.clone();
        }
    }
}
