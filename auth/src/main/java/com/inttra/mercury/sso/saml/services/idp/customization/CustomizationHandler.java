package com.inttra.mercury.sso.saml.services.idp.customization;

import org.opensaml.saml2.core.Assertion;

public interface CustomizationHandler {

    void customizeAssertion(Assertion assertion);
}
