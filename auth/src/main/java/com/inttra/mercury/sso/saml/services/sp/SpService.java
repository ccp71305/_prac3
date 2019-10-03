package com.inttra.mercury.sso.saml.services.sp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.sso.saml.services.common.AuthNResponseValidationRule;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SamlService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.utils.misc.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.opensaml.saml2.core.AuthnRequest;
import org.opensaml.saml2.core.NameIDPolicy;
import org.opensaml.saml2.core.NameIDType;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.impl.AuthnRequestBuilder;
import org.opensaml.saml2.core.impl.NameIDPolicyBuilder;
import org.opensaml.saml2.metadata.AssertionConsumerService;
import org.opensaml.saml2.metadata.IDPSSODescriptor;
import org.opensaml.saml2.metadata.SingleSignOnService;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.ws.message.decoder.MessageDecodingException;
import org.opensaml.ws.message.encoder.MessageEncodingException;
import org.opensaml.ws.security.SecurityPolicyResolver;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.signature.SignatureException;
import org.opensaml.xml.validation.ValidationException;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.key.KeyManager;
import org.springframework.security.saml.metadata.MetadataManager;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.Context;
import javax.xml.namespace.QName;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;

import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildIssuer;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToString;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.randomSAMLId;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.signXmlObject;

@Slf4j
public class SpService extends SamlService {
    private SamlConfig samlConfig;
    private KeyManager keyManager;
    private MetadataManager metadataManager;
    private SamlMessageDetailDao samlMessageDetailDao;
    private static final QName peerEntityRole = IDPSSODescriptor.DEFAULT_ELEMENT_NAME; //IDP is always peer for SP
    public static final String KEY_DESTINATION_URL = "DESTINATION_URL";
    public static final String KEY_RELAY_STATE = "RELAY_STATE";
    private static final String REFERRER_ENTITY_RESOURCE_PATH = "sso/saml/referrer_entityId.json";
    private Map<String, String> referrerEntityMap;
    private UserService userService;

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

    public void sendAuthNRequest(@Context HttpServletResponse response, String referrer, String destinationUrl) throws MetadataProviderException,
            MarshallingException, SignatureException, MessageEncodingException, IOException, URISyntaxException {
        String referrerEntityId =  getEntityIDFromReferrer(referrer);
        if(StringUtils.isNotEmpty(referrerEntityId)) {
            throw new RuntimeException("No mapping found for given refferrer url domain and entityId : " + referrer);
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

    public void processResponseMessage(@Context HttpServletRequest httpRequest, @Context HttpServletResponse httpResponse) throws SecurityException, MetadataProviderException, MessageDecodingException, ValidationException {
        SAMLMessageContext messageContext = extractSAMLMessageContext(httpRequest, httpResponse);
        Response samlResponse = (Response) messageContext.getInboundSAMLMessage();
        validateSAMLMessage(samlResponse);

    }

    private String getEntityIDFromReferrer(String referrer) throws URISyntaxException, IOException {
        URI uri = new URI(referrer);
        String hostname = uri.getHost();
        if (hostname != null) {
            return hostname.startsWith("www.") ? hostname.substring(4) : hostname;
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

    private String get
}
