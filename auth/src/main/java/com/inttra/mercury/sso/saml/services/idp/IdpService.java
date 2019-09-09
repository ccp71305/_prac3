package com.inttra.mercury.sso.saml.services.idp;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.ConsumerServiceConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SamlService;
import com.inttra.mercury.sso.saml.services.common.SamlServiceHelper;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.opensaml.common.xml.SAMLConstants;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.AuthnRequest;
import org.opensaml.saml2.core.Issuer;
import org.opensaml.saml2.core.LogoutRequest;
import org.opensaml.saml2.core.LogoutResponse;
import org.opensaml.saml2.core.NameIDType;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.Status;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.IDPSSODescriptor;
import org.opensaml.saml2.metadata.NameIDFormat;
import org.opensaml.saml2.metadata.SingleSignOnService;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.signature.Signature;
import org.opensaml.xml.signature.SignatureConstants;
import org.opensaml.xml.signature.SignatureException;
import org.opensaml.xml.signature.Signer;
import org.opensaml.xml.validation.ValidationException;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.key.KeyManager;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.List;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildAssertion;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildIssuer;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildStatus;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.getSignature;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToElement;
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

    @Inject
    public IdpService(SamlConfig samlConfig, KeyManager keyManager, DecoderService decoderService, EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver) {
        super(samlConfig, keyManager, decoderService, encoderService, securityPolicyResolver);
        this.samlConfig = samlConfig;
        this.keyManager = keyManager;
        this.decoderService = decoderService;
        this.encoderService = encoderService;
        this.securityPolicyResolver = securityPolicyResolver;
    }


    @Override
    public String getMetaData() {
        try {
            return marshallToString(getIdpEntityDescriptor());
        } catch (Exception e) {
            throw new RuntimeException( "Error while generator IDP metaData", e);
        }
    }

    //@Override
    public LogoutResponse doSingleLogout(HttpServletRequest request, HttpServletResponse response) {
        try {
            SAMLMessageContext messageContext = extractSAMLMessageContext(request, response);
            LogoutRequest logoutRequest = (LogoutRequest) messageContext.getInboundSAMLMessage();
            validateSAMLMessage(logoutRequest);
            String entityID = logoutRequest.getIssuer().getValue();

        } catch (ValidationException e) {
            e.printStackTrace();
        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (MessageDecodingException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void doSSOWithAuthnRequest(HttpServletRequest request, HttpServletResponse response, InttraPrincipal loggedInUser)
            throws MessageDecodingException, SecurityException, ValidationException, MarshallingException, SignatureException, MessageEncodingException {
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

        // build status (Always SUCCESS, this method will only by called after authentication)
        Status status = buildStatus(StatusCode.SUCCESS_URI);
        // build credentials from entityID
        Credential signingCredential = resolveCredential(entityId);
        // Issuer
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

        // build status (Always SUCCESS, this method will only by called after authentication)
        Status status = buildStatus(StatusCode.SUCCESS_URI);
        // build credentials from entityID
        Credential signingCredential = resolveCredential(entityId);
        // Issuer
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

    private EntityDescriptor getIdpEntityDescriptor() throws MarshallingException, SignatureException, SecurityException {

        X509Certificate certificate = keyManager.getCertificate(samlConfig.getIdp().getEntityId());
        Credential credential = resolveCredential(samlConfig.getIdp().getEntityId());
        Signature signature = getSignature(credential, SignatureConstants.ALGO_ID_C14N_EXCL_OMIT_COMMENTS);

        NameIDFormat nameIDFormat = buildSAMLObject(NameIDFormat.class, NameIDFormat.DEFAULT_ELEMENT_NAME);
        nameIDFormat.setFormat(NameIDType.UNSPECIFIED);


        IDPSSODescriptor idpssoDescriptor = buildSAMLObject(IDPSSODescriptor.class, IDPSSODescriptor.DEFAULT_ELEMENT_NAME);
        idpssoDescriptor.getNameIDFormats().add(nameIDFormat);
        idpssoDescriptor.addSupportedProtocol(SAMLConstants.SAML20P_NS);
        idpssoDescriptor.getSingleSignOnServices().addAll(getSingleSignOnServiceList());
        idpssoDescriptor.getKeyDescriptors().add(SamlServiceHelper.getKeyDescriptorForSigning(credential));
        idpssoDescriptor.setWantAuthnRequestsSigned(true);

        EntityDescriptor entityDescriptor = buildSAMLObject(EntityDescriptor.class, EntityDescriptor.DEFAULT_ELEMENT_NAME);
        entityDescriptor.setEntityID(samlConfig.getIdp().getEntityId());
        entityDescriptor.setID(randomSAMLId());
        entityDescriptor.setValidUntil(new DateTime(certificate.getNotAfter()));
        entityDescriptor.setSignature(signature);

        marshallToElement(entityDescriptor);
        Signer.signObject(signature);
        entityDescriptor.getRoleDescriptors().add(idpssoDescriptor);

        return entityDescriptor;
    }

    private List<SingleSignOnService> getSingleSignOnServiceList() {
        SingleSignOnService singleSignOnServiceRedirect = buildSAMLObject(SingleSignOnService.class, SingleSignOnService.DEFAULT_ELEMENT_NAME);
        singleSignOnServiceRedirect.setLocation(samlConfig.getIdp().getSingleSignOnServiceUrlRedirect());
        singleSignOnServiceRedirect.setBinding(SAMLConstants.SAML2_REDIRECT_BINDING_URI);

        SingleSignOnService singleSignOnServicePost = buildSAMLObject(SingleSignOnService.class, SingleSignOnService.DEFAULT_ELEMENT_NAME);
        singleSignOnServicePost.setLocation(samlConfig.getIdp().getSingleSignOnServiceUrlPost());
        singleSignOnServicePost.setBinding(SAMLConstants.SAML2_POST_BINDING_URI);
        return Arrays.asList(singleSignOnServiceRedirect, singleSignOnServicePost);
    }



}
