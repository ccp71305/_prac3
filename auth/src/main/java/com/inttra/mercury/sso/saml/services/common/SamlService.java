package com.inttra.mercury.sso.saml.services.common;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.users.providers.inttra.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.opensaml.common.SignableSAMLObject;
import org.opensaml.common.binding.decoding.SAMLMessageDecoder;
import org.opensaml.saml2.core.LogoutRequest;
import org.opensaml.saml2.core.LogoutResponse;
import org.opensaml.saml2.core.NameID;
import org.opensaml.saml2.core.NameIDType;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.saml2.core.impl.LogoutRequestBuilder;
import org.opensaml.saml2.core.impl.LogoutResponseBuilder;
import org.opensaml.saml2.core.impl.NameIDBuilder;
import org.opensaml.saml2.metadata.Endpoint;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.IDPSSODescriptor;
import org.opensaml.saml2.metadata.RoleDescriptor;
import org.opensaml.saml2.metadata.SPSSODescriptor;
import org.opensaml.saml2.metadata.SingleLogoutService;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.ws.security.SecurityPolicyRule;
import org.opensaml.ws.transport.http.HttpServletRequestAdapter;
import org.opensaml.ws.transport.http.HttpServletResponseAdapter;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.MarshallingException;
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
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildIssuer;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildStatus;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToString;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.randomSAMLId;
import static com.inttra.mercury.utils.misc.JsonHelper.fromJson;
import static java.util.Arrays.asList;
import static org.opensaml.xml.Configuration.getValidatorSuite;

@Slf4j
public abstract class SamlService extends CredentialService {

    private static final String SAML2_CORE_SCHEMA_VALIDATOR_SUITE_ID = "saml2-core-schema-validator";
    private static final String SAML2_CORE_SPEC_VALIDATOR_SUITE_ID = "saml2-core-spec-validator";
    private static final String TOKEN_NAME_STR = "TOKEN";
    private static final String AUTHORIZATION_STR = "Authorization";
    protected static final String INTTRA_AS_IDPPROVIDER = "INTTRA";
    private static final String SUBDOMAIN_PATTERN = ".%s";

    private SamlConfig samlConfig;
    private DecoderService decoderService;
    private EncoderService encoderService;
    private SecurityPolicyResolver securityPolicyResolver;
    private final List<ValidatorSuite> validatorSuites;
    private MetadataManager metadataManager;
    private QName peerEntityRole;
    private TokenService tokenService;
    private UserService userService;
    private String hostEntityId;
    protected List<SecurityPolicyRule> customSecurityValidationRules;
    protected Map<String, String> referrerEntityMap;
    private SamlMessageStorageService samlMessageStorageService;


    @Inject
    protected SamlService(SamlConfig samlConfig, KeyManager keyManager, DecoderService decoderService,
                       EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver,
                       MetadataManager metadataManager, QName peerEntityRole, TokenService tokenService,
                       String hostEntityId, SamlMessageStorageService samlMessageStorageService, UserService userService) {
        super(keyManager);
        this.samlConfig = samlConfig;
        this.decoderService = decoderService;
        this.encoderService = encoderService;
        this.securityPolicyResolver = securityPolicyResolver;
        this.metadataManager = metadataManager;
        this.peerEntityRole = peerEntityRole;
        this.tokenService = tokenService;
        this.hostEntityId = hostEntityId;
        this.validatorSuites = asList(
                getValidatorSuite(SAML2_CORE_SCHEMA_VALIDATOR_SUITE_ID),
                getValidatorSuite(SAML2_CORE_SPEC_VALIDATOR_SUITE_ID));
        this.customSecurityValidationRules = new ArrayList<>();
        setReferrerEntityMap();
        this.samlMessageStorageService = samlMessageStorageService;
        this.userService = userService;
    }

    public String getHostEntityId() {
        return this.hostEntityId;
    }


    /**
     *  Override this method to generate metadata (EntityDescriptor)
     *  for IDP/SP
     *  Marshall the entityDescriptor object to string.
     * @return
     */
    public abstract String getMetaData();


    /**
     * Get metadata for specific entityid
     * @param entityIdBase64Encoded
     * @return
     * @throws MetadataProviderException
     * @throws MarshallingException
     */
    public String getMetadataForEntityIdAsString(String entityIdBase64Encoded) throws MetadataProviderException, MarshallingException {
        String entityId = new String(Base64.getDecoder().decode(entityIdBase64Encoded));
        EntityDescriptor entityDescriptor = metadataManager.getEntityDescriptor(entityId);
        if(entityDescriptor == null) {
            throw new MetadataProviderException("Metadata not found for entityId: " + entityId);
        }
        return marshallToString(entityDescriptor);
    }


    protected void processLogout(HttpServletRequest request, HttpServletResponse response) throws SecurityException, MetadataProviderException, MessageDecodingException, ValidationException, MessageEncodingException {
        SAMLMessageContext requestMessageContext = extractSAMLMessageContext(request, response);
        if (requestMessageContext.getInboundSAMLMessage() instanceof LogoutRequest) {
            processLogoutRequest(requestMessageContext, request, response);
        } else if (requestMessageContext.getInboundSAMLMessage() instanceof LogoutResponse) {
            processLogoutResponse(requestMessageContext, request, response);
        }
    }

    private void processLogoutResponse(SAMLMessageContext requestMessageContext, HttpServletRequest request, HttpServletResponse response) {
        log.debug("Logout response received.");
        //  Currently there is no functionality implemented here. Inttra logout is already performed.
    }

    private void processLogoutRequest(SAMLMessageContext requestMessageContext, HttpServletRequest request, HttpServletResponse response) throws ValidationException, MetadataProviderException, MessageEncodingException {
        LogoutRequest logoutRequest = (LogoutRequest) requestMessageContext.getInboundSAMLMessage();
        validateSAMLMessage(logoutRequest);
        String issuerEntityId = logoutRequest.getIssuer().getValue();

        // fetch & invalidate token
        String authtoken = getAuthToken(request);
        if(StringUtils.isNotEmpty(authtoken)) {
            tokenService.invalidateToken(authtoken);
        }

        SingleLogoutService singleLogoutService = getFirstEndPoint(issuerEntityId, SingleLogoutService.DEFAULT_ELEMENT_NAME);
        if(singleLogoutService == null) {
            throw new MetadataProviderException("No SingleLogoutService endpoint defined for Issuer: " + issuerEntityId);
        }

        LogoutResponse logoutResponse = buildLogOutResponse(logoutRequest.getID(), singleLogoutService.getLocation());
        buildAndSendSamlOutboundMessage(logoutResponse, response, singleLogoutService, requestMessageContext.getRelayState());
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

        // execute custom security validation
        for (SecurityPolicyRule securityPolicyRule : customSecurityValidationRules) {
            securityPolicyRule.evaluate(messageContext);
        }
        return messageContext;
    }

    protected void validateSAMLMessage(XMLObject xmlObject) throws ValidationException {
        for (ValidatorSuite validatorSuite : validatorSuites) {
            validatorSuite.validate(xmlObject);
        }
    }

    protected void buildAndSendSamlOutboundMessage(SignableSAMLObject samlObject, HttpServletResponse response,
                                                   Endpoint endPoint, String relayState) throws MessageEncodingException {
        Credential credential = resolveCredential(hostEntityId);
        HttpServletResponseAdapter outTransport = new HttpServletResponseAdapter(response, false);
        SAMLMessageContext messageContext = new SAMLMessageContext();
        messageContext.setOutboundMessageTransport(outTransport);
        messageContext.setPeerEntityEndpoint(endPoint);
        messageContext.setOutboundSAMLMessage(samlObject);
        messageContext.setOutboundSAMLMessageSigningCredential(credential);
        messageContext.setOutboundMessageIssuer(hostEntityId);
        messageContext.setRelayState(relayState);
        encoderService.getEncoder(endPoint.getBinding()).encode(messageContext);

    }

    private void populateGenericContext(HttpServletRequest request, HttpServletResponse response, SAMLMessageContext context) {
        HttpServletRequestAdapter inTransport = new HttpServletRequestAdapter(request);
        HttpServletResponseAdapter outTransport = new HttpServletResponseAdapter(response, request.isSecure());
        context.setInboundMessageTransport(inTransport);
        context.setOutboundMessageTransport(outTransport);
        context.setMetadataProvider(this.metadataManager);
        context.setPeerEntityRole(peerEntityRole);
    }


    protected String getAuthToken(HttpServletRequest request) {
        String authToken = request.getHeader(AUTHORIZATION_STR);
        if (StringUtils.isEmpty(authToken)) {
           if (request.getCookies() != null && request.getCookies().length > 0) {
               authToken = Arrays.stream(request.getCookies())
                       .filter(Objects::nonNull)
                       .filter(cookie -> TOKEN_NAME_STR.equalsIgnoreCase(cookie.getName()))
                                .map(Cookie::getValue).findFirst().orElse(null);
           }
        }
        return authToken;
    }

    private LogoutResponse buildLogOutResponse(String logoutRequestId, String destination) {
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
        if(entityDescriptor == null || entityDescriptor.getRoleDescriptors() == null || entityDescriptor.getRoleDescriptors().isEmpty()) {
            throw new MetadataProviderException("No metadata found for entityId: " + entityId);
        }
        return entityDescriptor;
    }

    protected SPSSODescriptor getFirstSPSSODescriptor(String entityId) throws MetadataProviderException {
        return (SPSSODescriptor) getEntityDesciptor(entityId)
                .getRoleDescriptors()
                .stream()
                .filter(roleDescriptor ->  roleDescriptor instanceof SPSSODescriptor)
                .findFirst()
                .orElseThrow(() -> new MetadataProviderException("SPSSODescriptor not found for entityid: " + entityId));
    }

    protected IDPSSODescriptor getFirstIDPSSODescriptor(String entityId) throws MetadataProviderException {
        return (IDPSSODescriptor) getEntityDesciptor(entityId)
                .getRoleDescriptors()
                .stream()
                .filter(roleDescriptor ->  roleDescriptor instanceof IDPSSODescriptor)
                .findFirst()
                .orElseThrow(() -> new MetadataProviderException("IDPSSODescriptor not found for entityid: " + entityId));
    }

    protected <T extends Endpoint> T getFirstEndPoint(String entityId, QName qName) throws MetadataProviderException {
        EntityDescriptor entityDescriptor = getEntityDesciptor(entityId);
        return entityDescriptor.getRoleDescriptors().stream()
                .map(RoleDescriptor::getEndpoints)
                .flatMap(List::stream)
                .filter(endpoint -> qName.equals(endpoint.getElementQName()))
                .map(endpoint -> (T) endpoint).findFirst().orElse(null);
    }

    private void setReferrerEntityMap() {
        try {
            if(referrerEntityMap == null) {
                referrerEntityMap = new HashMap<>();
            }
            if(samlConfig.getReferEntityIds() != null) {
                samlConfig.getReferEntityIds().stream().forEach(entry -> {
                    String[] splitArr = entry.split("\\|");
                    if(splitArr != null && splitArr.length == 2) {
                        referrerEntityMap.put(splitArr[0], splitArr[1]);
                    }
                });
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    protected String getEntityIDFromReferrer(String referrer) throws URISyntaxException, IOException {
        String host = new URI(referrer).getHost();
        final  String hostName;
        if (host != null) {
            hostName = host.startsWith("www.") ? host.substring(4).toLowerCase() : host.toLowerCase();
        }
        else {
            hostName = null;
        }

        String entityId = referrerEntityMap.getOrDefault(hostName, null);
        if (Strings.isNullOrEmpty(entityId)) {
            String key = referrerEntityMap.entrySet().stream()
                    .map(Map.Entry::getKey)
                    .filter(keyVal -> hostName.endsWith(String.format(SUBDOMAIN_PATTERN, keyVal.toLowerCase())))
                    .findFirst()
                    .orElse(null);
            return referrerEntityMap.getOrDefault(key, null);
        }
        return entityId;
    }

    public void initiateSingleLogout(HttpServletRequest request, HttpServletResponse response) throws MetadataProviderException, MessageEncodingException {
        String authToken = getAuthToken(request);
        User user = getUserFromToken(authToken);
        if (user != null) {
            for (String recipientEntityId : getRecipientEntityIdsForLogout(authToken)) {
                if (!Strings.isNullOrEmpty(recipientEntityId)) {
                    SingleLogoutService singleLogoutService = getFirstEndPoint(recipientEntityId, SingleLogoutService.DEFAULT_ELEMENT_NAME);
                    if(singleLogoutService == null) {
                        throw new MetadataProviderException("No SingleLogoutService endpoint defined for Issuer: " + recipientEntityId);
                    }
                    LogoutRequest logoutRequest = getLogoutRequest(singleLogoutService.getLocation(), user.getLoginName());
                    buildAndSendSamlOutboundMessage(logoutRequest, response, singleLogoutService, randomSAMLId());
                }
            }
        }
    }

    /**
     * Get List of recipient entityId to send logoutrequest
     * @param authToken
     * @return
     */
    protected abstract Set<String> getRecipientEntityIdsForLogout(String authToken);

    private LogoutRequest getLogoutRequest(String destination, String nameIdValue) {
        NameID nameID = new NameIDBuilder().buildObject();
        nameID.setFormat(NameIDType.EMAIL);
        nameID.setValue(nameIdValue);

        LogoutRequest logoutRequest = new LogoutRequestBuilder().buildObject();
        logoutRequest.setID(randomSAMLId());
        logoutRequest.setIssuer(buildIssuer(hostEntityId));
        logoutRequest.setIssueInstant(DateTime.now());
        logoutRequest.setNameID(nameID);
        logoutRequest.setReason(LogoutRequest.USER_REASON);
        logoutRequest.setDestination(destination);
        return logoutRequest;
    }

    protected User getUserFromToken(String authToken){
        try {
            if (!Strings.isNullOrEmpty(authToken)) {
                Token token = tokenService.getToken(authToken);
                if (token != null && token.getPrincipalDetails() != null) {
                    return fromJson(token.getPrincipalDetails(), User.class);
                }
            }
        } catch (Exception ioe) {
            log.error("User Info Parse Exception", ioe);
        }
        return null;
    }
}
