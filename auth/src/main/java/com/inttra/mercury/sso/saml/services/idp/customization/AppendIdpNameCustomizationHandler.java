package com.inttra.mercury.sso.saml.services.idp.customization;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;

import lombok.extern.slf4j.Slf4j;

import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.NameID;

@Slf4j
public class AppendIdpNameCustomizationHandler implements CustomizationHandler {

    private Customization customization;
    private static final String APPEND_IDP_NAME_AS_SUFFIX_PARAMETER_NAME = "suffix";

    public AppendIdpNameCustomizationHandler(Customization customization) {
        if(customization == null) {
            throw new IllegalArgumentException("Customization cannot be null ");
        }

        this.customization = customization;

        if (!CustomizationType.AppendIDPNameAsSuffix.equals(customization.getCustomizationType())) {
            throw new IllegalArgumentException("Invalid customization type: " + customization.getCustomizationType());
        }
    }

    @Override
    public void customizeAssertion(InttraPrincipal inttraPrincipal, Assertion assertion) {
        if (assertion == null || inttraPrincipal == null) {
            return;
        }

        log.info("Customizing AppendIDPNameAsSuffix for InttraPrincipal: {}", inttraPrincipal.getId());

        if (!(inttraPrincipal instanceof User)) {
            log.warn("InttraPrincipal is not of type User. Skipping AppendIDPNameAsSuffix customization.");
            return;
        }

        if(assertion != null) {
            String suffix = this.customization.getCustomizationNamedParameterValue(APPEND_IDP_NAME_AS_SUFFIX_PARAMETER_NAME);
            if( assertion.getSubject() != null && assertion.getSubject().getNameID() != null && !Strings.isNullOrEmpty(suffix)) {
                NameID nameID = assertion.getSubject().getNameID();
                nameID.setValue(String.format("%s-%s", nameID.getValue(), suffix));
            }
        }
    }

    @Override
    public CustomizationType getCustomizationType() {
        return CustomizationType.AppendIDPNameAsSuffix;
    }
}
