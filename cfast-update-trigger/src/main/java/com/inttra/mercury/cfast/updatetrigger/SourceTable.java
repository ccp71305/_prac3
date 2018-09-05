package com.inttra.mercury.cfast.updatetrigger;

public enum SourceTable {
    FORECAST("forecast"),
    CONTRACT("contract"),
    UNKNOWN("unknown");

    private final String identifier;

    SourceTable(String identifier) {
        this.identifier = identifier;
    }

    public String getIdentifier() {
        return identifier;
    }

    public static SourceTable getByARN(String arn) {
        for (SourceTable sourceTable : values()) {
            if (arn.contains(sourceTable.getIdentifier())) {
                return sourceTable;
            }
        }

        return UNKNOWN;
    }
}
