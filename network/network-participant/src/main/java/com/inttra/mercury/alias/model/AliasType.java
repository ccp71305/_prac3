package com.inttra.mercury.alias.model;


public enum AliasType {

    Company(1),
    CompanyUIAlias(3);

    private int entityTypeCode;

    AliasType(int entityTypeCode) {
        this.entityTypeCode = entityTypeCode;
    }

    public int getEntityTypeCode() {
        return entityTypeCode;
    }

    public static AliasType fromEntityTypeCode(int entityTypeCode) {
        switch (entityTypeCode) {
            case 1:
                return Company;
            case 3:
                return CompanyUIAlias;
            default:
                throw new IllegalArgumentException("Invalid EntityTypeCode");
        }
    }
}

