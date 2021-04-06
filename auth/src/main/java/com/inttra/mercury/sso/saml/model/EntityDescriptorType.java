package com.inttra.mercury.sso.saml.model;

import lombok.Getter;
import org.opensaml.saml2.metadata.IDPSSODescriptor;
import org.opensaml.saml2.metadata.SPSSODescriptor;

import javax.xml.namespace.QName;

public enum EntityDescriptorType {

    IDP(IDPSSODescriptor.DEFAULT_ELEMENT_NAME),
    SP(SPSSODescriptor.DEFAULT_ELEMENT_NAME);

    @Getter
    private QName roleDescriptorQName;

    private EntityDescriptorType(QName roleDiscriptorQName) {
        this.roleDescriptorQName = roleDiscriptorQName;
    }

    public EntityDescriptorType fromString(String entityDescriptionValue) {
        EntityDescriptorType type = EntityDescriptorType.valueOf(entityDescriptionValue.toUpperCase());
        if(type == null) {
            throw new IllegalArgumentException("Invalid EntityDescription value");
        }
        return type;
    }
}
