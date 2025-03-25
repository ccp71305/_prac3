package com.inttra.mercury.sso.saml.services.sp;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableSet;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.common.AuthKeyManager;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.common.services.UrlMappingService;
import com.inttra.mercury.sso.saml.services.common.AuthNResponseValidationRule;
import com.inttra.mercury.sso.saml.services.common.CustomHttpServletResponseAdapter;
import com.inttra.mercury.sso.saml.services.common.DecoderService;
import com.inttra.mercury.sso.saml.services.common.EncoderService;
import com.inttra.mercury.sso.saml.services.common.SamlMessageStorageService;
import com.inttra.mercury.sso.saml.services.common.SamlService;
import com.inttra.mercury.sso.saml.services.metadata.HostEvaluationService;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.utils.misc.JsonHelper;
import com.inttra.mercury.utils.sso.Constants;
import com.inttra.mercury.utils.sso.SSOHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Context;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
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
import org.opensaml.ws.transport.http.HTTPOutTransport;
import org.opensaml.ws.transport.http.HTTPTransportUtils;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.security.SecurityException;
import org.opensaml.xml.signature.SignatureException;
import org.opensaml.xml.validation.ValidationException;
import org.springframework.security.saml.context.SAMLMessageContext;
import org.springframework.security.saml.metadata.MetadataManager;
import org.springframework.security.saml.util.VelocityFactory;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

import javax.xml.namespace.QName;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.inttra.mercury.sso.cache.SSOCacheModule.ENTITY_ID_AUTH_PROVIDER_CACHE;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.buildIssuer;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.marshallToString;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.randomSAMLId;
import static com.inttra.mercury.sso.saml.services.common.SAMLMessageBuilder.signXmlObject;

@Slf4j
public class SpService extends SamlService {

    public static final String KEY_DESTINATION_URL = "DESTINATION_URL";
    public static final String KEY_RELAY_STATE = "RELAY_STATE";
    private static final String GRANT_TYPE = "password";
    private static final QName peerEntityRole = IDPSSODescriptor.DEFAULT_ELEMENT_NAME; //IDP is always peer for SP
    private static final String REDIRECT_TEMPLATE_PATH = "/sso/saml/templates/redirect.vm";
    private static final String CONTENT_TYPE_HTML = "text/html";
    private static final String PARAM_REDIRECT_URL = "redirecturl";
    private static final List<String> ACCEPTED_OFAC_STATUSES = Arrays.asList("USER_APPROVED", "USER_ACTIVATED");
    private static final String USER_STATUS_ACTIVE = "ACTIVE";


    private SamlConfig samlConfig;
    private AuthKeyManager keyManager;
    private MetadataManager metadataManager;
    private UserService userService;
    private TokenService tokenService;
    private Base64.Decoder base64Decoder;
    private SamlMessageStorageService samlMessageStorageService;

    private UIConfigurationService uiConfigurationService;

    private UrlMappingService urlMappingService;

    @Inject
    public SpService(SamlConfig samlConfig, AuthKeyManager keyManager, DecoderService decoderService,
                     EncoderService encoderService, SecurityPolicyResolver securityPolicyResolver,
                     MetadataManager metadataManager, TokenService tokenService,
                     SamlMessageStorageService samlMessageStorageService, UserService userService,
                     HostEvaluationService hostEvaluationService,
                     @Named(ENTITY_ID_AUTH_PROVIDER_CACHE) ServiceCache<String, String> entityIdAuthProviderNamesCache,UIConfigurationService uiConfigurationService,
                     UrlMappingService urlMappingService) {
        super(samlConfig, keyManager, decoderService, encoderService,
                securityPolicyResolver, metadataManager, peerEntityRole, tokenService,
                samlConfig.getSp().getEntityId(), samlMessageStorageService, userService,
                hostEvaluationService, entityIdAuthProviderNamesCache);
        this.metadataManager = metadataManager;
        this.samlConfig = samlConfig;
        this.keyManager = keyManager;
        this.customSecurityValidationRules.add(new AuthNResponseValidationRule(samlMessageStorageService));
        this.userService = userService;
        this.tokenService = tokenService;
        this.base64Decoder = Base64.getDecoder();
        this.samlMessageStorageService = samlMessageStorageService;
        this.uiConfigurationService = uiConfigurationService;
        this.urlMappingService = urlMappingService;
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
            throw new RuntimeException( "Error while generating service provider (INTTRA) metaData", e);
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
        User user = getUserFromToken(authToken);
        if (user != null && !INTTRA_AS_IDPPROVIDER.equalsIgnoreCase(user.getIdpProvider())) {
            String entityId = userService.getEntityIdForLoginName(user.getLoginName());
            if (!Strings.isNullOrEmpty(entityId)) {
                return ImmutableSet.of(entityId);
            }
        }
        return Collections.emptySet();
    }

    public boolean requiresSamlLogout(User user) {
        return user != null && !Strings.isNullOrEmpty(user.getIdpProvider()) &&
                !INTTRA_AS_IDPPROVIDER.equalsIgnoreCase(user.getIdpProvider());
    }

    public void sendAuthNRequest(@Context HttpServletResponse response,
                                 String referrerUrlBase64Encoded,
                                 String destinationUrlBase64Encoded) throws Exception {
        String referrerUrl = new String(base64Decoder.decode(referrerUrlBase64Encoded));
        String destinationUrl = new String(base64Decoder.decode(destinationUrlBase64Encoded));
        log.info("SpService : sendAuthNRequest referrerUrl {}  destinationUrl {} ",referrerUrl,destinationUrl);
        String referrerEntityId =  getEntityIDFromReferrer(referrerUrl);
        if (!StringUtils.isNotEmpty(referrerEntityId)) {
            log.error("No mapping found for given refferrer url {} ",referrerUrl);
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
        log.info("SpService : sendAuthNRequest messageDetails_DESTINATION_URL {}",destinationUrl);
        samlMessageStorageService.persistSamlMessageDetail(messageId, referrerEntityId, AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME, messageDetails);
        buildAndSendSamlOutboundMessage(authnRequest, response, singleSignOnService, relayState);
    }

    public void processResponseMessage(@Context HttpServletRequest httpRequest, @Context HttpServletResponse httpResponse) throws SecurityException, MetadataProviderException, MessageDecodingException, ValidationException, IOException {
        log.info("SpService processResponseMessage Method Entry.");
        SAMLMessageContext messageContext = extractSAMLMessageContext(httpRequest, httpResponse);
        Response samlResponse = (Response) messageContext.getInboundSAMLMessage();
        validateSAMLMessage(samlResponse);

        // NameID validation is already performed in AuthNResponseValidationRule.
        String userId = samlResponse.getAssertions().stream().filter(Objects::nonNull).map(Assertion::getSubject)
                .filter(Objects::nonNull).map(Subject::getNameID).filter(Objects::nonNull).findFirst().map(NameIDType::getValue).get();

        if (StringUtils.isEmpty(userId)) {
            throw new ValidationException("UserId is missing in nameId element");
        }

        String idpProviderName = getAuthenticationProviderNameFromEntityId(samlResponse.getIssuer().getValue()).orElse(null);
        if(Strings.isNullOrEmpty(idpProviderName)) {
            throw new ValidationException("Authentication Provider Name is not configured for: " + samlResponse.getIssuer().getValue());
        }
        User samlUser = userService.getSSOUserByLogin(userId, idpProviderName);
        if (!isValidUser(samlUser)) {
            throw new SecurityException("User not found or not active for the given userId: " + userId);
        }
        Token userToken = getToken(samlUser);
        httpResponse.addCookie(SSOHelper.getTokenCookie(userToken.getAccessToken(),uiConfigurationService.getDomainSwitchFlag()));
        httpResponse.addCookie(SSOHelper.getScopeCookie(userToken.getScope(),uiConfigurationService.getDomainSwitchFlag()));
        httpResponse.addCookie(SSOHelper.getDomainSwitchCookie(uiConfigurationService.getDomainSwitchFlag()));
        httpResponse.addCookie(SSOHelper.getDomainSwitchCookieOldDomain(uiConfigurationService.getDomainSwitchFlag()));

        log.info("SpService processResponseMessage redirecting.");
        redirectWithCookie(messageContext.getRelayState(), httpResponse,httpRequest.getRequestURL().toString(),userToken);
    }

    private boolean isValidUser(User user) {
        // UserOfacStatus is empty if the user is ofac-approved at the first attempt.
        return user != null &&  (Strings.isNullOrEmpty(user.getUserOfacStatus()) || ACCEPTED_OFAC_STATUSES.contains(user.getUserOfacStatus()))
                && USER_STATUS_ACTIVE.equalsIgnoreCase(user.getUserStatus());
    }

    public void doSingleLogout(HttpServletRequest request, HttpServletResponse response) {
        try {
            log.debug("Process logout request");
            processLogout(request, response);
        } catch (Exception e) {
            throw new RuntimeException("Error while processing logout request. ", e);
        }
    }

    private AuthnRequest getAuthNRequest(SingleSignOnService destinationSingleSignOnService,
                                         String assertionConsumerUrl, String messageId) throws MarshallingException, SignatureException, SecurityException {
        log.info("getAuthNRequest:: assertionConsumerUrl {} ",assertionConsumerUrl);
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

    private Token getToken(User user) {
        String scope = userService.getScope(user);
        return tokenService.generateToken(user, GRANT_TYPE, JsonHelper.toJson(user), scope); // Todo: GrantType
    }

    private void redirectWithCookie(String redirectUrl, HttpServletResponse response, String requestUrl, Token token) {
        try {
            log.info("redirectWithCookie: redirectUrl {} ",redirectUrl);
            // redirect to destination page.
            if(redirectUrl.contains("/sso?appName") && uiConfigurationService.getDomainSwitchFlag()) {
                log.info("SSO Url detected. {} .Domain Switch enabled Proceeding to map the url for domain change", redirectUrl);
                MultiValueMap queryParams =
                        UriComponentsBuilder.fromUriString(redirectUrl).build().getQueryParams();
                JSONObject params = new JSONObject();
                params.put("appName",queryParams.getFirst("appName"));
                if(queryParams.getFirst("func") !=null && StringUtils.isNotEmpty(queryParams.getFirst("func").toString())){
                    params.put("func",queryParams.getFirst("func"));
                }
                if(queryParams.getFirst("pathParam") !=null && StringUtils.isNotEmpty(queryParams.getFirst("pathParam").toString())){
                    params.put("pathParam",queryParams.getFirst("pathParam"));
                }
                if(queryParams.getFirst("hashParam") !=null && StringUtils.isNotEmpty(queryParams.getFirst("hashParam").toString())){
                    params.put("hashParam",queryParams.getFirst("hashParam"));
                }
                String paramsStrings = params.toJSONString();
                String base64EncodedParams = Base64.getEncoder().encodeToString(paramsStrings.getBytes(StandardCharsets.UTF_8));
                redirectUrl = urlMappingService.getMappedUrl(base64EncodedParams);
                log.info("redirectWithCookie: mapped redirectUrl {} ", redirectUrl);
                if (!requestUrl.contains(Constants.COOKIE_DOMAIN_E2OPEN)) {
                    String baseAuthUrl = requestUrl.substring(0, requestUrl.indexOf("/saml")).replace(Constants.COOKIE_DOMAIN, Constants.COOKIE_DOMAIN_E2OPEN);
                    String domainSyncRedirectURL = String.format(baseAuthUrl + "/login" + "?syncdomain=false&authorization=%s&redirectUrl=%s", token.getAccessToken(),
                            Strings.nullToEmpty(URLEncoder.encode(Base64.getEncoder().encodeToString(redirectUrl.getBytes(StandardCharsets.UTF_8)))));
                    log.info("redirectWithCookie: domainSyncRedirectURL  {} ", domainSyncRedirectURL);
                    redirectUrl = domainSyncRedirectURL;
                }
            }

            VelocityEngine velocityEngine = VelocityFactory.getEngine();
            VelocityContext context = new VelocityContext();
            context.put(PARAM_REDIRECT_URL, redirectUrl);

            HTTPOutTransport outTransport = new CustomHttpServletResponseAdapter(response, false);
            HTTPTransportUtils.addNoCacheHeaders(outTransport);
            HTTPTransportUtils.setUTF8Encoding(outTransport);
            HTTPTransportUtils.setContentType(outTransport, CONTENT_TYPE_HTML);
            Writer writer = new OutputStreamWriter(outTransport.getOutgoingStream(), StandardCharsets.UTF_8.toString());
            velocityEngine.mergeTemplate(REDIRECT_TEMPLATE_PATH, StandardCharsets.UTF_8.toString(), context,writer);
            writer.flush();

        } catch (Exception ex) {
            throw new RuntimeException("Exception while redirection to destination url: ", ex);
        }
    }
}
