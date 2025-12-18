package com.inttra.mercury.sso.saml.services.idp.customization;

import com.inttra.mercury.auth.config.assertion.AssertionAttributeKey;
import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder;

import lombok.extern.slf4j.Slf4j;

import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.Attribute;
import org.opensaml.saml2.core.AttributeStatement;

import java.util.Collections;
import java.util.Map;

@Slf4j
public class ExtendedAttributeCustomizationHandler implements CustomizationHandler {
    
    private Customization customization;

    public ExtendedAttributeCustomizationHandler(Customization customization) {
        if (customization == null) {
            throw new IllegalArgumentException("Customization cannot be null ");
        }

        this.customization = customization;
        if (!getCustomizationType().equals(customization.getCustomizationType())) {
            throw new IllegalArgumentException("Invalid customization type: " + customization.getCustomizationType());
        }
    }

    @Override
    public void customizeAssertion(InttraPrincipal inttraPrincipal, Assertion assertion) {
        if (assertion == null || inttraPrincipal == null) {
            return;
        }

        log.info("Customizing Extended Attributes for InttraPrincipal: {}", inttraPrincipal.getId());

        if (!(inttraPrincipal instanceof User)) {
            log.warn("InttraPrincipal is not of type User. Skipping Extended Attributes customization.");
            return;
        }

        AttributeStatement attributeStatement = assertion.getAttributeStatements().get(0);
        attributeStatement.getAttributes().clear(); // clear existing attributes
        if (assertion != null) {
            User user = (User) inttraPrincipal;
            Map<AssertionAttributeKey, String> attributeKeyNameMapping = this.customization
                    .getAssertionAttributesKeyNameMapping();
            if (attributeKeyNameMapping != null && !attributeKeyNameMapping.isEmpty()) {
                for (Map.Entry<AssertionAttributeKey, String> entry : attributeKeyNameMapping.entrySet()) {
                    AssertionAttributeKey attributeKey = entry.getKey();
                    String attributeName = entry.getValue();
                    Object attributeValue = attributeKey.extractValue(user);
                    if (attributeValue != null) {
                        Attribute attribute = SAMLMessageBuilder.buildAttribute(attributeName, Attribute.BASIC,
                                Collections.singletonList(attributeValue.toString()));
                        attributeStatement.getAttributes().add(attribute);
                    }
                }
            }
        }
    }
    
    @Override
    public CustomizationType getCustomizationType() {
        return CustomizationType.ExtendedAttributes;
    }
}
