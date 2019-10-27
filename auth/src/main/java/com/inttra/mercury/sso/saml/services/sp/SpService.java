package com.inttra.mercury.sso.saml.services.sp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.sso.saml.services.common.AuthNResponseValidationRule;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SamlService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.utils.misc.JsonHelper;
import com.inttra.mercury.utils.misc.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.opensaml.saml2.core.Assertion;
import org.opensaml.saml2.core.AuthnRequest;
import org.opensaml.saml2.core.NameIDPolicy;
import org.opensaml.saml2.core.NameIDType;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.Subject;
import org.opensaml.saml2.core.impl.AuthnRequestBuilder;
import org.opensaml.saml2.core.impl.NameIDPolicyBuilder;
import org.opensaml.saml2.metadata.AssertionConsumerService;
import org.opensaml.saml2.metadata.IDPSSODescriptor;
import org.opensaml.saml2.metadata.SingleSignOnService;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.signature.SignatureException;
import org.opensaml.xml.validation.ValidationException;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.Context;
import javax.xml.namespace.QName;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildIssuer;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToString;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.randomSAMLId;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.signXmlObject;

@Slf4j
public class SpService extends SamlService {

    public static final String KEY_DESTINATION_URL = "DESTINATION_URL";
    public static final String KEY_RELAY_STATE = "RELAY_STATE";

    private static final String SAML_GRANT_TYPE = "SAML_AUTHENTICATION";
    private static final String COOKIE_NAME_TOKEN = "TOKEN";
    private static final int COOKIE_EXPIRY_IN_SECONDS = 6 * 60 * 60; // 6 hrs
    private static final String COOKIE_DOMAIN = ".inttra.com";
    private static final String COOKIE_PATH = "/";
    private static final QName peerEntityRole = IDPSSODescriptor.DEFAULT_ELEMENT_NAME; //IDP is always peer for SP
    private static final String REFERRER_ENTITY_RESOURCE_PATH = "sso/saml/referrer_entityId.json";

    private SamlConfig samlConfig;
    private KeyManager keyManager;
    private MetadataManager metadataManager;
    private SamlMessageDetailDao samlMessageDetailDao;
    private Map<String, String> referrerEntityMap;
    private UserService userService;
    private TokenService tokenService;
    private Base64.Decoder base64Decoder;


    @Inject
    public SpService(SamlConfig samlConfig, KeyManager keyManager, DecoderService decoderService,
                     EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver,
                     MetadataManager metadataManager, TokenService tokenService,
                     SamlMessageDetailDao samlMessageDetailDao, UserService userService) {
        super(samlConfig, keyManager, decoderService, encoderService,
                securityPolicyResolver, metadataManager, peerEntityRole, tokenService, samlConfig.getSp().getEntityId());
        this.metadataManager = metadataManager;
        this.samlConfig = samlConfig;
        this.keyManager = keyManager;
        this.samlMessageDetailDao = samlMessageDetailDao;
        this.referrerEntityMap = getReferrerEntityMap();
        this.customSecurityValidationRules.add(new AuthNResponseValidationRule(samlMessageDetailDao));
        this.userService = userService;
        this.tokenService = tokenService;
        this.base64Decoder = Base64.getDecoder();
    }

    /**
     * Override this method to generate metadata (EntityDescriptor)
     * for IDP/SP
     * Marshall the entityDescriptor object to string.
     *
     * @return
     */
    @Override
    public String getMetaData() {
        try {
            return marshallToString(metadataManager.getEntityDescriptor(getHostEntityId()));
        } catch (Exception e) {
            throw new RuntimeException( "Error while generator IDP metaData", e);
        }
    }

    public void sendAuthNRequest(@Context HttpServletResponse response,
                                 String referrerUrlBase64Encoded,
                                 String destinationUrlBase64Encoded) throws Exception {
        String referrerUrl = new String(base64Decoder.decode(referrerUrlBase64Encoded));
        String destinationUrl = new String(base64Decoder.decode(destinationUrlBase64Encoded));
        String referrerEntityId =  getEntityIDFromReferrer(referrerUrl);
        if (!StringUtils.isNotEmpty(referrerEntityId)) {
            throw new RuntimeException("No mapping found for given refferrer url : " + referrerUrl);
        }

        String messageId = randomSAMLId();
        String relayState = randomSAMLId();
        AssertionConsumerService assertionConsumerService = getFirstEndPoint(getHostEntityId(), AssertionConsumerService.DEFAULT_ELEMENT_NAME);
        SingleSignOnService singleSignOnService = getFirstEndPoint(referrerEntityId, SingleSignOnService.DEFAULT_ELEMENT_NAME);
        AuthnRequest authnRequest = getAuthNRequest(singleSignOnService, assertionConsumerService.getLocation(), messageId);

        Map<String, String> messageDetails = new HashMap<>();
        messageDetails.put(KEY_DESTINATION_URL, destinationUrl);
        messageDetails.put(KEY_RELAY_STATE, relayState);
        samlMessageDetailDao.saveSamlMessage(messageId, AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME, messageDetails);
        buildAndSendSamlOutboundMessage(authnRequest, response, singleSignOnService, relayState);
    }

    public void processResponseMessage(@Context HttpServletRequest httpRequest, @Context HttpServletResponse httpResponse) throws SecurityException, MetadataProviderException, MessageDecodingException, ValidationException, IOException {
        SAMLMessageContext messageContext = extractSAMLMessageContext(httpRequest, httpResponse);
        Response samlResponse = (Response) messageContext.getInboundSAMLMessage();
        validateSAMLMessage(samlResponse);

        // NameID validation is already performed in AuthNResponseValidationRule.
        String userEmailAddress = samlResponse.getAssertions().stream().filter(Objects::nonNull).map(Assertion::getSubject)
                .filter(Objects::nonNull).map(Subject::getNameID).filter(Objects::nonNull).findFirst().map(NameIDType::getValue).get();

        if (StringUtils.isEmpty(userEmailAddress)) {
            throw new ValidationException("EmailAddress is missing in nameId element");
        }
        User samlUser = userService.getSamlUserByEmail(userEmailAddress);
        if (samlUser == null) {
            throw new SecurityException("User not found for the given emailAddress: " + userEmailAddress);
        }
        Token userToken = getToken(samlUser);
        httpResponse.addCookie(CreateCookie(userToken.getAccessToken()));
        httpResponse.sendRedirect(messageContext.getRelayState());
    }

    public void doSingleLogout(HttpServletRequest request, HttpServletResponse response) {
        try {
            log.debug("Process logout request");
            processLogout(request, response);
        } catch (Exception e) {
            throw new RuntimeException("Error while processing logout request. ", e);
        }
    }

    private Cookie CreateCookie(String authToken) {
        Cookie cookie = new Cookie(COOKIE_NAME_TOKEN, authToken);
        cookie.setDomain(COOKIE_DOMAIN);
        cookie.setPath(COOKIE_PATH);
        cookie.setMaxAge(COOKIE_EXPIRY_IN_SECONDS);
        return cookie;
    }

    private String getEntityIDFromReferrer(String referrer) throws URISyntaxException, IOException {
        String hostname = new URI(referrer).getHost();
        if (hostname != null) {
            hostname = hostname.startsWith("www.") ? hostname.substring(4) : hostname;
        }
        return referrerEntityMap.getOrDefault(hostname, null);
    }

    private AuthnRequest getAuthNRequest(SingleSignOnService destinationSingleSignOnService,
                                         String assertionConsumerUrl, String messageId) throws MarshallingException, SignatureException {
        NameIDPolicy nameIDPolicy = new NameIDPolicyBuilder().buildObject();
        nameIDPolicy.setAllowCreate(false);
        nameIDPolicy.setFormat(NameIDType.UNSPECIFIED);

        AuthnRequest authnRequest = new AuthnRequestBuilder().buildObject();
        authnRequest.setID(messageId);
        authnRequest.setIssueInstant(DateTime.now());
        authnRequest.setDestination(destinationSingleSignOnService.getLocation());
        authnRequest.setProtocolBinding(destinationSingleSignOnService.getBinding());
        authnRequest.setAssertionConsumerServiceURL(assertionConsumerUrl);
        authnRequest.setIssuer(buildIssuer(getHostEntityId()));
        authnRequest.setNameIDPolicy(nameIDPolicy);
        signXmlObject(authnRequest, keyManager.getCredential(getHostEntityId()));
        return authnRequest;
    }

    private Map<String, String> getReferrerEntityMap() {
        try {
            String resourceString = ResourceHelper.getResourceAsString(REFERRER_ENTITY_RESOURCE_PATH);
            return new ObjectMapper().readValue(resourceString, Map.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Token getToken(User user) {
        String scope = Joiner.on(" ").join(user.getRoles()) + " " + Joiner.on(" ").join(user.getEntitlements());
        return tokenService.generateToken(user, SAML_GRANT_TYPE, JsonHelper.toJson(user), scope); // Todo: GrantType
    }
}
