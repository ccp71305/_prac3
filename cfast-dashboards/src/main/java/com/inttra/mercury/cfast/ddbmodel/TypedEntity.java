package com.inttra.mercury.cfast.ddbmodel;

public interface TypedEntity {

    String MAIN_ENTITY_TYPE = "M";
    String ALLOCATION_ENTITY_TYPE = "A";

    String getDistinguishedName();

    void setDistinguishedName(String distinguishedName);

}
