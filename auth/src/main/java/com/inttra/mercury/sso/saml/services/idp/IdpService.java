package com.inttra.mercury.sso.saml.services.idp;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.config.ConsumerServiceConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.providers.inttra.TokenService;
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
import org.opensaml.saml2.metadata.AssertionConsumerService;
import org.opensaml.saml2.metadata.EntityDescriptor;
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
import javax.ws.rs.core.Context;
import javax.ws.rs.core.SecurityContext;
import javax.xml.namespace.QName;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Base64;
import java.util.Comparator;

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
    private TokenService tokenService;
    private static final QName peerEntityRole = SPSSODescriptor.DEFAULT_ELEMENT_NAME; //SP is always peer for IDP
    private static final String REDIRECT_PARAM = "?redirect_url=%s";

    @Inject
    public IdpService(SamlConfig samlConfig, KeyManager keyManager, DecoderService decoderService,
                      EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver,
                      MetadataManager metadataManager, TokenService tokenService) throws URISyntaxException {
        super(samlConfig, keyManager, decoderService, encoderService,
                securityPolicyResolver, metadataManager, peerEntityRole, tokenService);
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

    public void validateSecurityContext(@Context SecurityContext securityContext, @Context HttpServletRequest request, @Context HttpServletResponse response) {
        if(securityContext == null || securityContext.getUserPrincipal() == null) {
            String redirectUrl = Base64.getEncoder().encodeToString(getFullURL(request).getBytes());
            String loginServiceUrl = samlConfig.getLoginServiceUrl() + String.format(REDIRECT_PARAM , redirectUrl);
            try {
                response.sendRedirect(loginServiceUrl);
            } catch (IOException e) {
               throw new RuntimeException(e);
            }
        }
    }

    public void doSSOWithAuthnRequest(HttpServletRequest request, HttpServletResponse response, InttraPrincipal loggedInUser)
            throws MessageDecodingException, SecurityException, ValidationException, MarshallingException, SignatureException, MessageEncodingException, MetadataProviderException {
        SAMLMessageContext requestMessageContext = extractSAMLMessageContext(request, response);
        AuthnRequest authnRequest = (AuthnRequest) requestMessageContext.getInboundSAMLMessage();
        validateSAMLMessage(authnRequest);
        Response samlResponse = generateSolicitSamlResponse(loggedInUser, authnRequest);
        AssertionConsumerService assertionConsumerService = getAssertionConsumerServiceForServiceProvider(authnRequest.getIssuer().getValue());
        SAMLMessageContext responseMessageContext = buildSamlOutboundMessageContext(samlResponse, response, assertionConsumerService.getLocation(), samlConfig.getIdp().getEntityId(), requestMessageContext.getRelayState());
        sendMessageContext(responseMessageContext, assertionConsumerService.getBinding());
    }


    public void doSSOWithServiceName(HttpServletResponse response, InttraPrincipal loggedInUser, String serviceName) throws MarshallingException, SignatureException, MessageEncodingException, MetadataProviderException {
        Response samlResponse = generateUnSolicitSamlResponse(loggedInUser, serviceName);
        ConsumerServiceConfig consumerServiceConfig = getConsumerServiceConfig(serviceName);
        AssertionConsumerService assertionConsumerService = getAssertionConsumerServiceForServiceProvider(consumerServiceConfig.getEntityId());
        SAMLMessageContext responseMessageContext = buildSamlOutboundMessageContext(samlResponse, response, assertionConsumerService.getLocation(), samlConfig.getIdp().getEntityId(), consumerServiceConfig.getServiceUrl());
        sendMessageContext(responseMessageContext, assertionConsumerService.getBinding());
    }


    public void doSingleLogout(HttpServletRequest request, HttpServletResponse response) {
        try {
            log.debug("Process logout request");
            processLogout(samlConfig.getIdp().getEntityId(), request, response);
        } catch (Exception e) {
            throw new RuntimeException("Error while processing logout request. ", e);
        }
    }

    private Response generateUnSolicitSamlResponse(InttraPrincipal loggedInUser, String serviceName) throws MarshallingException, SignatureException, MetadataProviderException {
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
        ConsumerServiceConfig consumerServiceConfig = getConsumerServiceConfig(serviceName);
        AssertionConsumerService assertionConsumerService = getAssertionConsumerServiceForServiceProvider(consumerServiceConfig.getEntityId());

        if(assertionConsumerService == null) {
            throw new MetadataProviderException("Error while fetching service provider metadata (AssertionConsumerService not found): " + consumerServiceConfig.getEntityId());
        }

        // build & Sign Assertion.
        Assertion assertion = buildAssertion(loggedInUser, status, samlConfig.getIdp().getEntityId(), consumerServiceConfig.getEntityId(),
                assertionConsumerService.getLocation(), null);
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

    private Response generateSolicitSamlResponse(InttraPrincipal loggedInUser, AuthnRequest authnRequest) throws MarshallingException, SignatureException, MetadataProviderException {
        log.debug("Generate SAML Response");

        // Get IDP entityId
        String issuerEntityId = samlConfig.getIdp().getEntityId();

        // build status (Always SUCCESS, this method will only be called after authentication)
        Status status = buildStatus(StatusCode.SUCCESS_URI);
        // fetch credentials from KeyStore using entityId
        Credential signingCredential = resolveCredential(issuerEntityId);
        // build issuer object
        Issuer issuer = buildIssuer(issuerEntityId);

        String recipientEntityId = authnRequest.getIssuer().getValue();
        AssertionConsumerService assertionConsumerService = getAssertionConsumerServiceForServiceProvider(recipientEntityId);

        if(assertionConsumerService == null) {
            throw new MetadataProviderException("Error while fetching service provider metadata (AssertionConsumerService not found): " + recipientEntityId);
        }

        // build & Sign Assertion.
        Assertion assertion = buildAssertion(loggedInUser, status, issuerEntityId, recipientEntityId, assertionConsumerService.getLocation(), authnRequest.getID());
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

    private AssertionConsumerService getAssertionConsumerServiceForServiceProvider(String serviceProviderEntityId) throws MetadataProviderException {
        EntityDescriptor entityDescriptor = getEntityDesciptor(serviceProviderEntityId);
        if(entityDescriptor.getRoleDescriptors() != null && entityDescriptor.getRoleDescriptors().size() > 0) {
            SPSSODescriptor spssoDescriptor = entityDescriptor.getRoleDescriptors().stream().filter(rd -> rd instanceof SPSSODescriptor)
                    .map(rd -> (SPSSODescriptor)rd).findFirst().orElse(null);
            if(spssoDescriptor == null) {
                throw new MetadataProviderException("Metadata does not have SPSSODescriptor defined for entityId: " + serviceProviderEntityId);
            }
            return spssoDescriptor.getAssertionConsumerServices().stream().sorted(Comparator.comparingInt(acs -> acs.getIndex()))
                        .findFirst().orElse(null);

        }
        else {
            throw new MetadataProviderException("Metadata does not have Roledescriptors defined for entityId: " + serviceProviderEntityId);
        }
    }

    private String getFullURL(HttpServletRequest request) {
        StringBuilder requestURL = new StringBuilder(request.getRequestURL().toString());
        return Strings.isNullOrEmpty(request.getQueryString()) ? requestURL.toString() :
                requestURL.append('?').append(request.getQueryString()).toString();
    }
}
