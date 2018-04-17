package com.inttra.mercury.shipment.source;

/**
 * Enum class holding the types of source data for shipments
 *
 */
public enum DataSourceType {
    INTTRA("inttra"),
    NON_INTTRA("non-inttra"),
    MIXED("mixed");

    private final String type;

    private DataSourceType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
