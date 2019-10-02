package com.inttra.mercury.sso.saml.services.common;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.common.binding.encoding.SAMLMessageEncoder;
import org.opensaml.common.xml.SAMLConstants;
import org.opensaml.saml2.binding.encoding.HTTPPostSimpleSignEncoder;
import org.opensaml.saml2.binding.encoding.HTTPRedirectDeflateEncoder;
import org.springframework.security.saml.util.VelocityFactory;

@Slf4j
public class EncoderService {

    private static final String VELOCITY_FACTORY_TEMPLATE_ID = "/templates/saml2-post-simplesign-binding.vm";

    @Inject
    public EncoderService() {

    }

    public SAMLMessageEncoder getEncoder(String binding) {
        switch (binding) {
            case SAMLConstants.SAML2_POST_BINDING_URI:
                return new HTTPPostSimpleSignEncoder(VelocityFactory.getEngine(), VELOCITY_FACTORY_TEMPLATE_ID, true);

            case SAMLConstants.SAML2_REDIRECT_BINDING_URI:
                return new HTTPRedirectDeflateEncoder();

            default:
                throw new RuntimeException("Invalid or not supported binding type for encoders: " + binding);

        }

    }
}
