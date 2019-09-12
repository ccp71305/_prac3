package com.inttra.mercury.sso.saml.services.idp;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.ConsumerServiceConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SamlService;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.AuthnRequest;
import org.opensaml.saml2.core.Issuer;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.Status;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.saml2.metadata.SPSSODescriptor;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.signature.SignatureException;
import org.opensaml.xml.validation.ValidationException;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.namespace.QName;
import java.net.URISyntaxException;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildAssertion;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildIssuer;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildStatus;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToString;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.randomSAMLId;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.signAssertion;

@Slf4j
public class IdpService extends SamlService {
    private SamlConfig samlConfig;
    private KeyManager keyManager;
    private DecoderService decoderService;
    private EncoderService encoderService;
    private SecurityPolicyResolver securityPolicyResolver;
    private MetadataManager metadataManager;
    private static final QName peerEntityRole = SPSSODescriptor.DEFAULT_ELEMENT_NAME; //SP is always peer for IDP

    @Inject
    public IdpService(SamlConfig samlConfig, KeyManager keyManager, DecoderService decoderService,
                      EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver, MetadataManager metadataManager) throws URISyntaxException {
        super(samlConfig, keyManager, decoderService, encoderService, securityPolicyResolver, metadataManager, peerEntityRole);
        this.samlConfig = samlConfig;
        this.keyManager = keyManager;
        this.decoderService = decoderService;
        this.encoderService = encoderService;
        this.securityPolicyResolver = securityPolicyResolver;
        this.metadataManager = metadataManager;
    }


    @Override
    public String getMetaData() {
        try {
            return marshallToString(metadataManager.getEntityDescriptor(samlConfig.getIdp().getEntityId()));

        } catch (Exception e) {
            throw new RuntimeException( "Error while generator IDP metaData", e);
        }
    }

    public void doSSOWithAuthnRequest(HttpServletRequest request, HttpServletResponse response, InttraPrincipal loggedInUser)
            throws MessageDecodingException, SecurityException, ValidationException, MarshallingException, SignatureException, MessageEncodingException, MetadataProviderException {
        SAMLMessageContext messageContext = extractSAMLMessageContext(request, response);
        AuthnRequest authnRequest = (AuthnRequest) messageContext.getInboundSAMLMessage();
        validateSAMLMessage(authnRequest);
        Response samlResponse = generateSolicitSamlResponse(loggedInUser, authnRequest);
        sendSAMLObject(samlResponse, response, authnRequest.getAssertionConsumerServiceURL(), samlConfig.getIdp().getEntityId(), messageContext.getRelayState());
    }


    public void doSSOWithServiceName(HttpServletResponse response, InttraPrincipal loggedInUser, String serviceName) throws MarshallingException, SignatureException, MessageEncodingException {
        Response samlResponse = generateUnSolicitSamlResponse(loggedInUser, serviceName);
        ConsumerServiceConfig consumerServiceConfig = getConsumerServiceConfig(serviceName);
        sendSAMLObject(samlResponse, response, consumerServiceConfig.getAssertionConsumerUrl(), samlConfig.getIdp().getEntityId(), consumerServiceConfig.getServiceUrl());
    }



    private Response generateUnSolicitSamlResponse(InttraPrincipal loggedInUser, String serviceName) throws MarshallingException, SignatureException {
        log.debug("Generate SAML Response");

        // Get IDP entityId
        String entityId = samlConfig.getIdp().getEntityId();

        // build status (Always SUCCESS, this method will only be called after authentication)
        Status status = buildStatus(StatusCode.SUCCESS_URI);
        // fetch credentials from KeyStore using entityId
        Credential signingCredential = resolveCredential(entityId);
        // build issuer object
        Issuer issuer = buildIssuer(entityId);

        // Get consumer service config.
        ConsumerServiceConfig consumerServiceConfig = getConsumerServiceConfig(serviceName);;

        // build & Sign Assertion.
        Assertion assertion = buildAssertion(loggedInUser, status, samlConfig.getIdp().getEntityId(), consumerServiceConfig, null);
        signAssertion(assertion, signingCredential);

        Response response = buildSAMLObject(Response.class, Response.DEFAULT_ELEMENT_NAME);
        response.setIssuer(issuer);
        response.setID(randomSAMLId());
        response.setIssueInstant(new DateTime());
        response.getAssertions().add(assertion);
        response.setDestination(consumerServiceConfig.getServiceUrl());
        response.setStatus(status);

        return response;
    }

    private Response generateSolicitSamlResponse(InttraPrincipal loggedInUser, AuthnRequest authnRequest) throws MarshallingException, SignatureException {
        log.debug("Generate SAML Response");

        // Get IDP entityId
        String entityId = samlConfig.getIdp().getEntityId();

        // build status (Always SUCCESS, this method will only be called after authentication)
        Status status = buildStatus(StatusCode.SUCCESS_URI);
        // fetch credentials from KeyStore using entityId
        Credential signingCredential = resolveCredential(entityId);
        // build issuer object
        Issuer issuer = buildIssuer(entityId);

        // build & Sign Assertion.
        Assertion assertion = buildAssertion(loggedInUser, status, samlConfig.getIdp().getEntityId(), null, authnRequest);
        signAssertion(assertion, signingCredential);

        Response response = buildSAMLObject(Response.class, Response.DEFAULT_ELEMENT_NAME);
        response.setIssuer(issuer);
        response.setID(randomSAMLId());
        response.setIssueInstant(new DateTime());
        response.getAssertions().add(assertion);
        response.setDestination(authnRequest.getAssertionConsumerServiceURL());
        response.setStatus(status);

        return response;
    }

    private ConsumerServiceConfig getConsumerServiceConfig(String serviceName) {

        ConsumerServiceConfig consumerServiceConfig = null;
        if(samlConfig.getConsumerServiceConfigs() != null && !samlConfig.getConsumerServiceConfigs().isEmpty()) {
            consumerServiceConfig = samlConfig.getConsumerServiceConfigs().stream().filter(config -> serviceName.equalsIgnoreCase(config.getServiceName()))
                    .findFirst().orElse(null);
        }

        if(consumerServiceConfig == null) {
            throw  new RuntimeException( "No Consumer Config found for service name : " + serviceName );
        }

        return consumerServiceConfig;
    }
}
