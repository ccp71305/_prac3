package com.inttra.mercury.cam.core.model;

public interface TypedEntity {

    String MAIN_ENTITY_TYPE = "M";
    String ALLOCATION_ENTITY_TYPE = "A";

    String getDistinguishedName();

    void setDistinguishedName(String distinguishedName);

    String getEntityType();

    void setEntityType(String entityType);
}
