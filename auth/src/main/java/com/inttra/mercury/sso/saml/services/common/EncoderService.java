package com.inttra.mercury.sso.saml.services.common;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.common.binding.encoding.SAMLMessageEncoder;
import org.opensaml.saml2.binding.encoding.HTTPPostSimpleSignEncoder;
import org.springframework.security.saml.util.VelocityFactory;

@Slf4j
public class EncoderService {

    private static final String VELOCITY_FACTORY_TEMPLATE_ID = "/templates/saml2-post-simplesign-binding.vm";

    @Inject
    public EncoderService() {

    }

    public SAMLMessageEncoder getEncoder() {
        return new HTTPPostSimpleSignEncoder(VelocityFactory.getEngine(), VELOCITY_FACTORY_TEMPLATE_ID, true);
    }
}
