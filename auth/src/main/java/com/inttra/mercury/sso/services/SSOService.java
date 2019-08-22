package com.inttra.mercury.sso.services;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.ConsumerServiceConfig;
import com.inttra.mercury.auth.config.SSOConfig;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.utils.misc.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.Issuer;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.Status;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.security.CriteriaSet;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.security.criteria.EntityIDCriteria;
import org.opensaml.xml.signature.SignatureException;
import org.springframework.security.saml.key.KeyManager;

import java.io.IOException;
import java.security.InvalidParameterException;
import java.util.Base64;

import static com.inttra.mercury.sso.services.SAMLMessageBuilder.buildAssertion;
import static com.inttra.mercury.sso.services.SAMLMessageBuilder.buildIssuer;
import static com.inttra.mercury.sso.services.SAMLMessageBuilder.buildSAMLObject;
import static com.inttra.mercury.sso.services.SAMLMessageBuilder.buildStatus;
import static com.inttra.mercury.sso.services.SAMLMessageBuilder.randomSAMLId;
import static com.inttra.mercury.sso.services.SAMLMessageBuilder.signAssertion;


@Slf4j
public class SSOService {

    private SSOConfig serviceConfig;
    private KeyManager keyManager;

    private static final String SSO_AUTOSUMIT_HTML_TEMPLATE = "Sso_AutoSubmit.html";

    @Inject
    public SSOService(SSOConfig serviceConfig, KeyManager keyManager) {
        this.serviceConfig = serviceConfig;
        this.keyManager = keyManager;
    }

    public void postSamlResponse(InttraPrincipal loggedInUser, String serviceName) throws MarshallingException, SignatureException {

        String htmlTemplate = getResourceAsString(SSO_AUTOSUMIT_HTML_TEMPLATE);
        Base64.getEncoder().encodeToString
    }

    public Response generateSamlResponse(InttraPrincipal loggedInUser, String serviceName) throws MarshallingException, SignatureException {

        String entityId = serviceConfig.getIdp().getEntityId();
        Status status = buildStatus(StatusCode.SUCCESS_URI);
        Credential signingCredential = resolveCredential(entityId);
        Issuer issuer = buildIssuer(entityId);
        ConsumerServiceConfig consumerServiceConfig = getConsumerServiceConfig(serviceName);
        Assertion assertion = buildAssertion(loggedInUser, status, serviceConfig.getIdp(), consumerServiceConfig);
        signAssertion(assertion, signingCredential);

        Response response = buildSAMLObject(Response.class, Response.DEFAULT_ELEMENT_NAME);
        response.setIssuer(issuer);
        response.setID(randomSAMLId());
        response.setIssueInstant(new DateTime());
        response.getAssertions().add(assertion);
        response.setDestination(consumerServiceConfig.getAssertConsumerUrl());
        response.setStatus(status);

        return response;
    }

    private Credential resolveCredential(String entityId) {
        try {
            return keyManager.resolveSingle(new CriteriaSet(new EntityIDCriteria(entityId)));
        } catch (SecurityException e) {
            throw new RuntimeException(e);
        }
    }

    private ConsumerServiceConfig getConsumerServiceConfig(String serviceName) {

        ConsumerServiceConfig consumerServiceConfig = null;
        if(serviceConfig.getConsumerServiceConfigs() != null && !serviceConfig.getConsumerServiceConfigs().isEmpty()) {
            consumerServiceConfig = serviceConfig.getConsumerServiceConfigs().stream().filter(config -> serviceName.equalsIgnoreCase(config.getServiceName()))
                    .findFirst().orElse(null);
        }

        if(consumerServiceConfig == null) {
            throw  new RuntimeException( "No Consumer Config found for service name : " + serviceName );
        }

        return consumerServiceConfig;
    }

    private String getResourceAsString(String resourceFileName) {
        try {
            return ResourceHelper.getResourceAsString(resourceFileName);
        } catch (IOException e) {
            throw new InvalidParameterException("Invalid resource key: " + e.getMessage());
        }
    }


}
