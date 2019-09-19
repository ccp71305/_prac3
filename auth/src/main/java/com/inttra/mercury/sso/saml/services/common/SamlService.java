package com.inttra.mercury.sso.saml.services.common;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.opensaml.common.SignableSAMLObject;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.saml2.core.LogoutRequest;
import org.opensaml.saml2.core.LogoutResponse;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.saml2.core.impl.LogoutResponseBuilder;
import org.opensaml.saml2.metadata.Endpoint;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.RoleDescriptor;
import org.opensaml.saml2.metadata.SingleLogoutService;
import org.opensaml.saml2.metadata.SingleSignOnService;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.MessageContext;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.ws.transport.http.HttpServletRequestAdapter;
import org.opensaml.ws.transport.http.HttpServletResponseAdapter;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.security.credential.Credential;
import org.opensaml.xml.validation.ValidationException;
import org.opensaml.xml.validation.ValidatorSuite;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.namespace.QName;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildIssuer;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildSAMLObject;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildStatus;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.randomSAMLId;
import static java.util.Arrays.asList;
import static org.opensaml.xml.Configuration.getValidatorSuite;

@Slf4j
public abstract class SamlService extends CredentialService {

    private static final String SAML2_CORE_SCHEMA_VALIDATOR_SUITE_ID = "saml2-core-schema-validator";
    private static final String SAML2_CORE_SPEC_VALIDATOR_SUITE_ID = "saml2-core-spec-validator";
    private static final String TOKEN_NAME_STR = "TOKEN";
    private static final String AUTHORIZATION_STR = "Authorization";

    private SamlConfig samlConfig;
    private DecoderService decoderService;
    private EncoderService encoderService;
    private SecurityPolicyResolver securityPolicyResolver;
    private final List<ValidatorSuite> validatorSuites;
    private MetadataManager metadataManager;
    private QName peerEntityRole;
    private TokenService tokenService;


    @Inject
    protected SamlService(SamlConfig samlConfig, KeyManager keyManager, DecoderService decoderService,
                       EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver,
                       MetadataManager metadataManager, QName peerEntityRole, TokenService tokenService) {
        super(keyManager);
        this.samlConfig = samlConfig;
        this.decoderService = decoderService;
        this.encoderService = encoderService;
        this.securityPolicyResolver = securityPolicyResolver;
        this.metadataManager = metadataManager;
        this.peerEntityRole = peerEntityRole;
        this.tokenService = tokenService;
        this.validatorSuites = asList(
                getValidatorSuite(SAML2_CORE_SCHEMA_VALIDATOR_SUITE_ID),
                getValidatorSuite(SAML2_CORE_SPEC_VALIDATOR_SUITE_ID));
    }


    /**
     *  Override this method to generate metadata (EntityDescriptor)
     *  for IDP/SP
     *  Marshall the entityDescriptor object to string.
     * @return
     */
    public abstract String getMetaData();


    protected void processLogout(String hostEntityId, HttpServletRequest request, HttpServletResponse response) throws SecurityException, MetadataProviderException, MessageDecodingException, ValidationException, MessageEncodingException {
        SAMLMessageContext requestMessageContext = extractSAMLMessageContext(request, response);
        LogoutRequest logoutRequest = (LogoutRequest) requestMessageContext.getInboundSAMLMessage();
        validateSAMLMessage(logoutRequest);
        String issuerEntityId = logoutRequest.getIssuer().getValue();

        // fetch & invalidate token
        String authtoken = getAuthToken(request);
        if(StringUtils.isNotEmpty(authtoken)) {
            tokenService.invalidateToken(authtoken);
        }

        SingleLogoutService singleLogoutService = getFirstEndPoint(issuerEntityId, SingleLogoutService.class, SingleLogoutService.DEFAULT_ELEMENT_NAME);
        if(singleLogoutService == null) {
            throw new MetadataProviderException("No SingleLogoutService endpoint defined for Issuer: " + issuerEntityId);
        }

        LogoutResponse logoutResponse = buildLogOutResponse(hostEntityId, logoutRequest.getID(), singleLogoutService.getLocation());
        SAMLMessageContext responseMessageContext = buildSamlOutboundMessageContext(logoutResponse, response, singleLogoutService.getLocation(), hostEntityId, requestMessageContext.getRelayState());
        sendMessageContext(responseMessageContext, singleLogoutService.getBinding());
    }

    /**
     *
     * @param request
     * @param response
     * @return
     * @throws SecurityException
     * @throws MessageDecodingException
     * @throws MetadataProviderException
     */
    protected SAMLMessageContext extractSAMLMessageContext(HttpServletRequest request, HttpServletResponse response)
            throws SecurityException, MessageDecodingException, MetadataProviderException {
        SAMLMessageContext messageContext = new SAMLMessageContext();
        populateGenericContext(request, response, messageContext);
        messageContext.setSecurityPolicyResolver(securityPolicyResolver);
        SAMLMessageDecoder samlMessageDecoder = decoderService.getDecoder(request.getMethod());
        samlMessageDecoder.decode(messageContext);
        return messageContext;
    }

    protected void validateSAMLMessage(XMLObject xmlObject) throws ValidationException {
        for (ValidatorSuite validatorSuite : validatorSuites) {
            validatorSuite.validate(xmlObject);
        }
    }

    protected SAMLMessageContext buildSamlOutboundMessageContext(SignableSAMLObject samlObject, HttpServletResponse response, String endPointLocation, String issuerEntityId, String relayState) {
        Endpoint endpoint = buildSAMLObject(Endpoint.class, SingleSignOnService.DEFAULT_ELEMENT_NAME);
        endpoint.setLocation(endPointLocation);
        Credential credential = resolveCredential(issuerEntityId);
        HttpServletResponseAdapter outTransport = new HttpServletResponseAdapter(response, false);

        SAMLMessageContext messageContext = new SAMLMessageContext();
        messageContext.setOutboundMessageTransport(outTransport);
        messageContext.setPeerEntityEndpoint(endpoint);
        messageContext.setOutboundSAMLMessage(samlObject);
        messageContext.setOutboundSAMLMessageSigningCredential(credential);
        messageContext.setOutboundMessageIssuer(issuerEntityId);
        messageContext.setRelayState(relayState);

        return messageContext;
    }

    protected void sendMessageContext(MessageContext messageContext, String protocolbinding) throws MessageEncodingException {
        encoderService.getEncoder(protocolbinding).encode(messageContext);
    }

    private void populateGenericContext(HttpServletRequest request, HttpServletResponse response, SAMLMessageContext context) {
        HttpServletRequestAdapter inTransport = new HttpServletRequestAdapter(request);
        HttpServletResponseAdapter outTransport = new HttpServletResponseAdapter(response, request.isSecure());
        context.setInboundMessageTransport(inTransport);
        context.setOutboundMessageTransport(outTransport);
        context.setMetadataProvider(this.metadataManager);
        context.setPeerEntityRole(peerEntityRole);
    }


    private String getAuthToken(HttpServletRequest request) {
        String authToken = request.getHeader(AUTHORIZATION_STR);
        if(StringUtils.isEmpty(authToken)) {
           if(request.getCookies() != null && request.getCookies().length > 0) {
               authToken = Arrays.stream(request.getCookies())
                       .filter(Objects::nonNull)
                       .filter(cookie -> TOKEN_NAME_STR.equalsIgnoreCase(cookie.getName()))
                                .map(Cookie::getValue).findFirst().orElse(null);
           }
        }
        return authToken;
    }

    private LogoutResponse buildLogOutResponse(String hostEntityId, String logoutRequestId, String destination) {
        LogoutResponse response = new LogoutResponseBuilder().buildObject();
        response.setID(randomSAMLId());
        response.setIssueInstant(DateTime.now());
        response.setDestination(destination);
        response.setInResponseTo(logoutRequestId);
        response.setIssuer(buildIssuer(hostEntityId));
        response.setStatus(buildStatus(StatusCode.SUCCESS_URI));
        return response;
    }

    protected EntityDescriptor getEntityDesciptor(String entityId) throws MetadataProviderException {
        EntityDescriptor entityDescriptor =  metadataManager.getEntityDescriptor(entityId);
        if(entityDescriptor == null) {
            throw new MetadataProviderException("No metadata found for entityId: " + entityId);
        }
        return entityDescriptor;
    }

    protected <T extends Endpoint> T getFirstEndPoint(String entityId, Class<T> classType, QName qName) throws MetadataProviderException {
        EntityDescriptor entityDescriptor = getEntityDesciptor(entityId);
        return entityDescriptor.getRoleDescriptors().stream()
                .map(RoleDescriptor::getEndpoints)
                .flatMap(List::stream)
                .filter(endpoint -> qName.equals(endpoint.getElementQName()))
                .map(endpoint -> (T) endpoint).findFirst().orElse(null);
    }

}
