package com.inttra.mercury.sso.saml.services.idp;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.common.AuthKeyManager;
import com.inttra.mercury.auth.config.ConsumerServiceConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.config.assertion.AssertionCustomization;
import com.inttra.mercury.auth.config.assertion.Customization;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SamlMessageStorageService;
import com.inttra.mercury.sso.saml.services.common.SamlService;
import com.inttra.mercury.sso.saml.services.idp.customization.AppendIdpNameCustomizationHandler;
import com.inttra.mercury.sso.saml.services.idp.customization.CustomizationHandler;
import com.inttra.mercury.sso.saml.services.idp.customization.ExtendedAttributeCustomizationHandler;
import com.inttra.mercury.sso.saml.services.metadata.HostEvaluationService;
import com.inttra.mercury.users.providers.inttra.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.AuthnRequest;
import org.opensaml.saml2.core.Issuer;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.Status;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.saml2.metadata.AssertionConsumerService;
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
import org.springframework.security.saml.metadata.MetadataManager;

import javax.xml.namespace.QName;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.sso.cache.SSOCacheModule.ENTITY_ID_AUTH_PROVIDER_CACHE;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildAssertion;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildIssuer;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildStatus;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.getSamlId;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToString;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.signXmlObject;

@Slf4j
public class IdpService extends SamlService {
    private SamlConfig samlConfig;
    private AuthKeyManager keyManager;
    private DecoderService decoderService;
    private EncoderService encoderService;
    private SecurityPolicyResolver securityPolicyResolver;
    private MetadataManager metadataManager;
    private SamlMessageStorageService samlMessageStorageService;
    private static final QName peerEntityRole = SPSSODescriptor.DEFAULT_ELEMENT_NAME; //SP is always peer for IDP
    private static final String REDIRECT_PARAM = "?redirect_url=%s";
    private static final String EMAIL_ADDRESS = "EmailAddress";

    @Inject
    public IdpService(SamlConfig samlConfig, AuthKeyManager keyManager, DecoderService decoderService,
                      EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver,
                      MetadataManager metadataManager, TokenService tokenService,
                      SamlMessageStorageService samlMessageStorageService, UserService userService,
                      HostEvaluationService hostEvaluationService,
                      @Named(ENTITY_ID_AUTH_PROVIDER_CACHE) ServiceCache<String, String> entityIdAuthProviderNamesCache) throws URISyntaxException {
        super(samlConfig, keyManager, decoderService, encoderService,
                securityPolicyResolver, metadataManager, peerEntityRole, tokenService,
                samlConfig.getIdp().getEntityId(), samlMessageStorageService, userService,
                hostEvaluationService, entityIdAuthProviderNamesCache);
        this.samlConfig = samlConfig;
        this.keyManager = keyManager;
        this.decoderService = decoderService;
        this.encoderService = encoderService;
        this.securityPolicyResolver = securityPolicyResolver;
        this.metadataManager = metadataManager;
        this.samlMessageStorageService = samlMessageStorageService;
    }



    @Override
    public String getMetaData() {
        try {
            return marshallToString(metadataManager.getEntityDescriptor(samlConfig.getIdp().getEntityId()));
        } catch (Exception e) {
            throw new RuntimeException( "Error while generator IDP metaData", e);
        }
    }

    /**
     * Get Set of recipient entityId to send logoutrequest
     *
     * @param authToken
     * @return
     */
    @Override
    protected Set<String> getRecipientEntityIdsForLogout(String authToken) {
        List<SamlMessageDetail> samlMessageDetailList = samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken);
        if(samlMessageDetailList != null) {
            return samlMessageDetailList.stream()
                    .filter(Objects::nonNull)
                    .filter(det -> Response.DEFAULT_ELEMENT_LOCAL_NAME.equalsIgnoreCase(det.getMessageType()))
                    .map(SamlMessageDetail::getEntityId)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }

    public boolean requiresSamlLogout(String authToken) {
        List<SamlMessageDetail> samlMessageDetailList = samlMessageStorageService.getAllSamlMessageDetailsForMessageId(authToken);
        return samlMessageDetailList != null && samlMessageDetailList.stream().anyMatch(det -> Response.DEFAULT_ELEMENT_LOCAL_NAME.equalsIgnoreCase(det.getMessageType()));
    }

    public void validateSecurityContext(@Context SecurityContext securityContext, @Context HttpServletRequest request, @Context HttpServletResponse response) {
        if (securityContext == null || securityContext.getUserPrincipal() == null) {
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
        // extract & validate message
        String authToken = getAuthToken(request);
        SAMLMessageContext requestMessageContext = extractSAMLMessageContext(request, response);
        AuthnRequest authnRequest = (AuthnRequest) requestMessageContext.getInboundSAMLMessage();
        validateSAMLMessage(authnRequest);

        // build , persist and send response
        Response samlResponse = generateSolicitSamlResponse(authToken, loggedInUser, authnRequest);
        Map<String, String> messageElements =getMappedElementForEmailAddress(loggedInUser.getName());
        log.info("IdpService:doSSOWithAuthnRequest SAML id {}  MessageDetails {} ",samlResponse.getID(),messageElements);
        samlMessageStorageService.persistSamlMessageDetail(samlResponse.getID(), authnRequest.getIssuer().getValue(), Response.DEFAULT_ELEMENT_LOCAL_NAME, messageElements);
        AssertionConsumerService assertionConsumerService = getFirstSPSSODescriptor(authnRequest.getIssuer().getValue()).getDefaultAssertionConsumerService();
        buildAndSendSamlOutboundMessage(samlResponse, response, assertionConsumerService, requestMessageContext.getRelayState());
        log.info(String.format("IDP-Service: AuthNResponse sent to EntityId: %s, CompanyName: %s, CompanyId: %s, UserId: %s", authnRequest.getIssuer().getValue(), loggedInUser.getCompanyName(), loggedInUser.getCompanyId(), loggedInUser.getId()));
    }


    public void doSSOWithServiceName(HttpServletRequest request, HttpServletResponse response, InttraPrincipal loggedInUser, String serviceName)
            throws MarshallingException, SignatureException, MessageEncodingException, MetadataProviderException, SecurityException {
        String authToken = getAuthToken(request);
        Response samlResponse = generateUnSolicitSamlResponse(authToken, loggedInUser, serviceName);
        ConsumerServiceConfig consumerServiceConfig = getConsumerServiceConfig(serviceName);
        AssertionConsumerService assertionConsumerService = getFirstSPSSODescriptor(consumerServiceConfig.getEntityId()).getDefaultAssertionConsumerService();
        samlMessageStorageService.persistSamlMessageDetail(samlResponse.getID(), consumerServiceConfig.getEntityId(), Response.DEFAULT_ELEMENT_LOCAL_NAME, getMappedElementForEmailAddress(loggedInUser.getName()));
        buildAndSendSamlOutboundMessage(samlResponse, response, assertionConsumerService,
                consumerServiceConfig.getServiceUrl());
    }


    public void doSingleLogout(HttpServletRequest request, HttpServletResponse response) {
        try {
            log.debug("Process logout request");
            processLogout(request, response);
        } catch (Exception e) {
            throw new RuntimeException("Error while processing logout request. ", e);
        }
    }

    private Response generateUnSolicitSamlResponse(String token, InttraPrincipal loggedInUser, String serviceName) throws MarshallingException,
            SignatureException, MetadataProviderException, SecurityException {
        log.debug("Generate SAML Response");

        // MessageId
        String messageId = getSamlId(token);

        // Get IDP entityId
        String entityId = samlConfig.getIdp().getEntityId();

        // build status (Always SUCCESS, this method will only be called after authentication)
        Status status = buildStatus(StatusCode.SUCCESS_URI);
        // build issuer object
        Issuer issuer = buildIssuer(entityId);

        // Get consumer service config.
        ConsumerServiceConfig consumerServiceConfig = getConsumerServiceConfig(serviceName);
        SPSSODescriptor spssoDescriptor = getFirstSPSSODescriptor(consumerServiceConfig.getEntityId());
        AssertionConsumerService assertionConsumerService = spssoDescriptor.getDefaultAssertionConsumerService();

        if (assertionConsumerService == null) {
            throw new MetadataProviderException("Error while fetching service provider metadata (AssertionConsumerService not found): " + consumerServiceConfig.getEntityId());
        }

        // build & Sign Assertion.
        Assertion assertion = buildAssertion(loggedInUser, status, samlConfig.getIdp().getEntityId(), consumerServiceConfig.getEntityId(),
                assertionConsumerService.getLocation(), null);
        customizeAssertion(assertion, consumerServiceConfig.getEntityId(), loggedInUser);

        // Sign Assertion only if requested.
        if (spssoDescriptor.getWantAssertionsSigned()) {
            // fetch credentials from KeyStore using entityId
            Credential signingCredential = resolveCredential(entityId);
            signXmlObject(assertion, signingCredential);
        }


        Response response = buildSAMLObject(Response.class, Response.DEFAULT_ELEMENT_NAME);
        response.setIssuer(issuer);
        response.setID(messageId);
        response.setIssueInstant(new DateTime());
        response.getAssertions().add(assertion);
        response.setDestination(consumerServiceConfig.getServiceUrl());
        response.setStatus(status);

        return response;
    }

    private Response generateSolicitSamlResponse(String token, InttraPrincipal loggedInUser, AuthnRequest authnRequest) throws MarshallingException,
            SignatureException, MetadataProviderException, SecurityException {
        log.debug("Generate SAML Response");

        // MessageId:
        String messageId = getSamlId(token);

        // Get IDP entityId
        String issuerEntityId = samlConfig.getIdp().getEntityId();

        // build status (Always SUCCESS, this method will only be called after authentication)
        Status status = buildStatus(StatusCode.SUCCESS_URI);

        // build issuer object
        Issuer issuer = buildIssuer(issuerEntityId);

        String recipientEntityId = authnRequest.getIssuer().getValue();
        SPSSODescriptor spssoDescriptor = getFirstSPSSODescriptor(recipientEntityId);
        AssertionConsumerService assertionConsumerService = spssoDescriptor.getDefaultAssertionConsumerService();

        if (assertionConsumerService == null) {
            throw new MetadataProviderException("Error while fetching service provider metadata (AssertionConsumerService not found): " + recipientEntityId);
        }

        // build & Sign Assertion.
        Assertion assertion = buildAssertion(loggedInUser, status, issuerEntityId, recipientEntityId,
                assertionConsumerService.getLocation(), authnRequest.getID());
        customizeAssertion(assertion, recipientEntityId, loggedInUser);

        // Sign Assertion only if requested.
        if (spssoDescriptor.getWantAssertionsSigned()) {
            // fetch credentials from KeyStore using entityId
            Credential signingCredential = resolveCredential(issuerEntityId);
            signXmlObject(assertion, signingCredential);
        }

        Response response = buildSAMLObject(Response.class, Response.DEFAULT_ELEMENT_NAME);
        response.setIssuer(issuer);
        response.setID(messageId);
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

    private String getFullURL(HttpServletRequest request) {
        StringBuilder requestURL = new StringBuilder(request.getRequestURL().toString());
        return Strings.isNullOrEmpty(request.getQueryString()) ? requestURL.toString() :
                requestURL.append('?').append(request.getQueryString()).toString();
    }

    private Map<String, String> getMappedElementForEmailAddress(String emailAddress) {
        Map<String, String> mappedElements = new HashMap<>();
        mappedElements.put(EMAIL_ADDRESS, emailAddress);
        return mappedElements;
    }

    private List<Customization> getCustomizationsForEntityId(String spEntityId) {
        List<Customization> customizationList = new ArrayList<>();
        if (samlConfig.getIdp().getAssertionCustomizations() != null) {
            customizationList = samlConfig.getIdp().getAssertionCustomizations().stream().filter(Objects::nonNull)
                    .filter(assertionCustomization -> spEntityId.equalsIgnoreCase(assertionCustomization.getSpEntityId()))
                    .filter(Objects::nonNull)
                    .map(AssertionCustomization::getCustomizations)
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
        }
        return customizationList;
    }

    private void customizeAssertion(Assertion assertion, String recipientEntityId, InttraPrincipal loggedInUser) {
        List<Customization> customizationList = getCustomizationsForEntityId(recipientEntityId);
        if (customizationList != null && !customizationList.isEmpty()) {
            for (Customization customization : customizationList) {
                CustomizationHandler customizationHandler =  getCustomizationHandler(customization);
                customizationHandler.customizeAssertion(loggedInUser, assertion);
            }
        }
    }

    private CustomizationHandler getCustomizationHandler(Customization customization) {

        switch (customization.getCustomizationType()) {
            case AppendIDPNameAsSuffix:
                return new AppendIdpNameCustomizationHandler(customization);
            case ExtendedAttributes:
                return new ExtendedAttributeCustomizationHandler(customization);
            default:
                throw new IllegalArgumentException("Invalid Customization type: " + customization.getCustomizationType());
        }
    }
}
