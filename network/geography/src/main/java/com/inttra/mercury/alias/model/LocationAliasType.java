package com.inttra.mercury.alias.model;


public enum LocationAliasType {

    Geography(2),
    GeographyUIAlias(4);

    private int entityTypeCode;

    LocationAliasType(int entityTypeCode) {
        this.entityTypeCode = entityTypeCode;
    }

    public int getEntityTypeCode() {
        return entityTypeCode;
    }

    public static LocationAliasType fromEntityTypeCode(int entityTypeCode) {
        switch (entityTypeCode) {
            case 2:
                return Geography;
            case 4:
                return GeographyUIAlias;
            default:
                throw new IllegalArgumentException("Invalid EntityTypeCode");
        }
    }
}

