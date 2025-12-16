package com.inttra.mercury.sso.saml.services.idp.customization;

import com.inttra.mercury.auth.config.assertion.CustomizationType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.opensaml.saml2.core.Assertion;

public interface CustomizationHandler {

    void customizeAssertion(InttraPrincipal inttraPrincipal, Assertion assertion);

    CustomizationType getCustomizationType();
}
