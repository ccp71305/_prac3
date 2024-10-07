package com.inttra.mercury.sso.oauth.services.rp;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.common.model.SSOType;
import com.inttra.mercury.sso.common.services.SSOMessageRepository;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OIDAuthenticationException;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import com.inttra.mercury.sso.oauth.services.rp.accesstoken.AccessTokenService;
import com.inttra.mercury.sso.oauth.services.rp.accesstoken.AccessTokenServiceProvider;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.utils.sso.SSOHelper;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.oauth2.sdk.ErrorObject;
import com.nimbusds.oauth2.sdk.GeneralException;
import com.nimbusds.oauth2.sdk.ResponseType;
import com.nimbusds.oauth2.sdk.Scope;
import com.nimbusds.oauth2.sdk.TokenResponse;
import com.nimbusds.oauth2.sdk.http.HTTPRequest;
import com.nimbusds.oauth2.sdk.id.ClientID;
import com.nimbusds.oauth2.sdk.id.State;
import com.nimbusds.openid.connect.sdk.AuthenticationErrorResponse;
import com.nimbusds.openid.connect.sdk.AuthenticationRequest;
import com.nimbusds.openid.connect.sdk.AuthenticationResponse;
import com.nimbusds.openid.connect.sdk.AuthenticationResponseParser;
import com.nimbusds.openid.connect.sdk.AuthenticationSuccessResponse;
import com.nimbusds.openid.connect.sdk.Nonce;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;
import com.nimbusds.openid.connect.sdk.op.OIDCProviderMetadata;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.parser.ParseException;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Date;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.inttra.mercury.sso.oauth.common.Constants.DESTINATION_URL;

@Slf4j
public class RelyingPartyService {

    private Base64.Decoder base64Decoder;
    private OAuthMetadataService oAuthMetadataService;
    private AuthenticationRequestUrlBuilder authenticationRequestUrlBuilder;
    private SSOMessageRepository ssoMessageRepository;
    private AccessTokenServiceProvider accessTokenServiceProvider;
    private UserService userService;
    private EnvironmentConfig environmentConfig;
    private static final int SSO_MESSAGE_DETAIL_TTL_IN_SEC = 60 * 10; // 10 minutes
    private static final List<String> ACCEPTED_OFAC_STATUSES = Arrays.asList("USER_APPROVED", "USER_ACTIVATED");
    private static final String USER_STATUS_ACTIVE = "ACTIVE";
    private static final String AUTHORIZATION_CODE = "authorization_code";

    private UIConfigurationService uiConfigurationService;


    @Inject
    public RelyingPartyService(OAuthMetadataService oAuthMetadataService,
                               AuthenticationRequestUrlBuilder authenticationRequestUrlBuilder,
                               SSOMessageRepository ssoMessageRepository,
                               AccessTokenServiceProvider accessTokenServiceProvider,
                               UserService userService,
                               EnvironmentConfig environmentConfig,
                               UIConfigurationService uiConfigurationService) {
        this.oAuthMetadataService = oAuthMetadataService;
        this.base64Decoder = Base64.getDecoder();
        this.authenticationRequestUrlBuilder = authenticationRequestUrlBuilder;
        this.ssoMessageRepository = ssoMessageRepository;
        this.accessTokenServiceProvider = accessTokenServiceProvider;
        this.userService = userService;
        this.environmentConfig = environmentConfig;
        this.uiConfigurationService = uiConfigurationService;
    }

    public void sendAuthorizationRequest(HttpServletResponse response,
                                         String referrerUrlBase64Encoded,
                                         String destinationUrlBase64Encoded) {

        String state = OAuthUtils.getRandomString(); // Add state to logs & use it to group logs per request.
        try {
            String referrerUrl = new String(base64Decoder.decode(referrerUrlBase64Encoded));
            String destinationUrl = new String(base64Decoder.decode(destinationUrlBase64Encoded));

            // get metadata for
            OAuthMetadata metadata = getOAuthMetadata(referrerUrl);
            log.info(String.format("StateId: %s - Fetch Configured metadata for ReferrerUrl %s", state, referrerUrl));

            OIDCProviderMetadata providerMetadata = OAuthUtils.getProviderMetadata(metadata);
            log.info(String.format("StateId: %s - Fetch OIDCProviderData %s (Issuer)", state, providerMetadata.getIssuer().getValue()));

            AuthenticationRequest authenticationRequest = buildAuthenticationRequest(metadata.getClientInfo(), state);
            log.info(String.format("StateId: %s - AuthenticationRequest Built", state));

            ssoMessageRepository.saveSSOMessageDetail(buildSSOMessageDetail(state, metadata.getId(), destinationUrl, authenticationRequest));
            log.info(String.format("StateId: %s - AuthenticationRequest persisted", state));

            String authorizationUrlWithRequest = authenticationRequestUrlBuilder.buildAuthRequestUri(providerMetadata.getAuthorizationEndpointURI().toString(), authenticationRequest);
            log.info(String.format("StateId: %s - AuthorizationUrl with request parameters: %s", state, authorizationUrlWithRequest));

            response.sendRedirect(authorizationUrlWithRequest);
        }
        catch (Exception ex) {
            log.error(String.format("StateId: %s - Error while sending Authentication request: %s", state, ex.getMessage()), ex);
            throw new RelyingPartyServiceException(ex.getMessage(), ex);
        }
    }

    public void processAuthorizationResponse(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        String state = "";
        try{
            URI requestUri = SSOHelper.getURI(httpServletRequest);
            HTTPRequest httpRequest = new HTTPRequest(HTTPRequest.Method.GET, requestUri);
            httpRequest.setQuery(requestUri.getRawQuery());
            AuthenticationResponse authenticationResponse = AuthenticationResponseParser.parse(httpRequest);
            state = authenticationResponse.getState().getValue();
            if(authenticationResponse instanceof AuthenticationSuccessResponse) {
                log.info(String.format("StateId: %s -  Authentication Success Response received.", state));
                processAuthenticationSuccessResponse(authenticationResponse.toSuccessResponse(), httpServletResponse);
            }else {
                log.info(String.format("StateId: %s -  Authentication Error Response received.", state));
                processAuthenticationErrorResponse(authenticationResponse.toErrorResponse());
            }
        }
        catch (Exception ex) {
            log.error(String.format("StateId: %s - Error while processing Authentication response: %s", state, ex.getMessage()), ex);
            throw new RelyingPartyServiceException(ex.getMessage(), ex);
        }
    }

    /**
     * Handle RelyingParty Service Exception.
     * @param httpServletResponse
     * @param relyingPartyServiceException
     * @throws IOException
     */
    public void handleRelyingPartyServiceException(HttpServletResponse httpServletResponse, RelyingPartyServiceException relyingPartyServiceException) throws IOException {
        httpServletResponse.sendRedirect(environmentConfig.getSsoErrorUrl());
    }

    private void processAuthenticationSuccessResponse(AuthenticationSuccessResponse response, HttpServletResponse httpServletResponse) throws GeneralException, IOException, ParseException, BadJOSEException, JOSEException {
        String state = response.getState().getValue();
        // validate state
        SSOMessageDetail ssoMessageDetail = getSSOMessageDetailFromDB(response.getState(), AuthenticationRequest.class.getSimpleName());
        log.info(String.format("StateId: %s - State value validated and Message detail (persisted) obtained", state));

        // initiate
        OAuthMetadata oAuthMetadata = oAuthMetadataService.getAuthorizationProviderMetadata(ssoMessageDetail.getAuthenticationProviderId())
                .orElseThrow(() -> new IllegalArgumentException("No metadata found for providerId: " + ssoMessageDetail.getAuthenticationProviderId()));
        OIDCProviderMetadata providerMetadata = OAuthUtils.getProviderMetadata(oAuthMetadata);
        log.info(String.format("StateId: %s - Fetch provider Metadata", state));

        OAuthClientInfo decryptedClientInfo = oAuthMetadataService.decryptClientInfo(oAuthMetadata.getClientInfo());
        log.info(String.format("StateId: %s - Decrypted ClientInfo", state));

        AccessTokenService accessTokenService = accessTokenServiceProvider.getAccessTokenService(decryptedClientInfo);
        TokenResponse tokenResponse = accessTokenService.getAccessToken(decryptedClientInfo, providerMetadata.getTokenEndpointURI().toString(), response.getAuthorizationCode().getValue());
        log.info(String.format("StateId: %s - Access Token response received", state));

        if(tokenResponse.indicatesSuccess()) {
            log.info(String.format("StateId: %s - Token response success", state));
            IDTokenClaimsSet idTokenClaimsSet = accessTokenService.validateSuccessTokenResponse(tokenResponse.toSuccessResponse(), providerMetadata, oAuthMetadata.getClientInfo());
            log.info(String.format("StateId: %s - IDTokenClaimsSet obtained from Token response", state));

            if(idTokenClaimsSet == null || idTokenClaimsSet.getSubject() == null) {
                throw new OIDAuthenticationException("Invalid IDTokenClaimsSet.");
            }

            String userId = getUserId(oAuthMetadata.getClientInfo(), idTokenClaimsSet);
            log.info(String.format("StateId: %s - User: %s", state, userId));

            if(Strings.isNullOrEmpty(oAuthMetadata.getAuthenticationProviderName())) {
                throw new IllegalStateException("Authentication provider name cannot be empty for : " + oAuthMetadata.getId());
            }

            User oauthUser = userService.getSSOUserByLogin(userId, oAuthMetadata.getAuthenticationProviderName());
            if(!isValidUser(oauthUser)) {
                throw new OIDAuthenticationException("Invalid user id " + userId);
            }
            log.info(String.format("StateId: %s - Valid User Fetched- userId: %s ", state, oauthUser.getUserId()));

            Token userToken = userService.generateToken(oauthUser, AUTHORIZATION_CODE);
            log.info(String.format("StateId: %s - Token Generated", state));

            // set cookie and redirect
            httpServletResponse.addCookie(SSOHelper.getTokenCookie(userToken.getAccessToken(),uiConfigurationService.getDomainSwitchFlag()));
            httpServletResponse.addCookie(SSOHelper.getScopeCookie(userToken.getScope(),uiConfigurationService.getDomainSwitchFlag()));
            log.info("RelyingPartyService  Redirecting");
            httpServletResponse.sendRedirect(ssoMessageDetail.getDestinationUrl());

        } else {
            accessTokenService.processErrorTokenResponse(tokenResponse.toErrorResponse());
        }
    }

    private String getUserId(OAuthClientInfo clientInfo, IDTokenClaimsSet idTokenClaimsSet) {
        String userId = Strings.isNullOrEmpty(clientInfo.getUserIdentifierKeyName()) ?
                idTokenClaimsSet.getSubject().getValue() :
                idTokenClaimsSet.getClaim(clientInfo.getUserIdentifierKeyName(), String.class);
        if(Strings.isNullOrEmpty(userId)) {
            throw new OIDAuthenticationException("UserId not found in token claimset. UserIdentifierKeyName: " + clientInfo.getUserIdentifierKeyName());
        }
        return userId;
    }

    private boolean isValidUser(User user) {
        // UserOfacStatus is empty if the user is ofac-approved at the first attempt.
        return user != null &&  (Strings.isNullOrEmpty(user.getUserOfacStatus()) || ACCEPTED_OFAC_STATUSES.contains(user.getUserOfacStatus()))
                && USER_STATUS_ACTIVE.equalsIgnoreCase(user.getUserStatus());
    }

    private void processAuthenticationErrorResponse(AuthenticationErrorResponse response) {
        if(response != null) {
            ErrorObject errObject = response.getErrorObject();
            String errorMessage = String.format("Authentication error response: Code: %s , Description: %s , HttpStatusCode: %s", errObject.getCode(), errObject.getDescription(), errObject.getHTTPStatusCode());
            throw new OIDAuthenticationException(errorMessage);
        }
    }

    private SSOMessageDetail getSSOMessageDetailFromDB(State state, String messageType) {
        if(state == null || Strings.isNullOrEmpty(state.getValue())) {
            throw new IllegalArgumentException("State value cannot be empty");
        }
        return ssoMessageRepository.getSSOMessageDetail(state.getValue(), messageType)
                .orElseThrow(() -> new IllegalArgumentException("SSO message was not found for State: " + state.getValue()));
    }

    private OAuthMetadata getOAuthMetadata(String referrerUrl) {
        return oAuthMetadataService.getAuthorizationProviderMetadataForHost(referrerUrl)
                .filter(Objects::nonNull)
                .filter(OAuthMetadata::getActiveFlag)
                .orElseThrow(() -> new IllegalArgumentException("No Metadata found for referrer: " + referrerUrl));
    }

    private AuthenticationRequest buildAuthenticationRequest(OAuthClientInfo clientInfo, String state) throws URISyntaxException {
        if(clientInfo == null) {
            throw new IllegalStateException("ClientInfo cannot be empty. please check the configuration");
        }
        ResponseType responseType = new ResponseType(ResponseType.Value.CODE);
        Scope scope = new Scope();
        clientInfo.getScopes().forEach(scopeStr -> scope.add(scopeStr));
        URI redirectUri = new URI(clientInfo.getRedirectUri());
        ClientID clientID = new ClientID(clientInfo.getClientId());
        AuthenticationRequest.Builder builder  = new AuthenticationRequest
                .Builder(responseType, scope, clientID, redirectUri);
        builder.nonce(new Nonce(OAuthUtils.getRandomString()));
        builder.state(new State(state));
        return builder.build();
    }

    private SSOMessageDetail buildSSOMessageDetail(String messageId,
                                                   String issuer,
                                                   String destinationUrl,
                                                   AuthenticationRequest authenticationRequest) {
        Map<String, String> messageDetails = new HashMap<>();
        messageDetails.put(DESTINATION_URL, destinationUrl);
        messageDetails.put(AuthenticationRequest.class.getSimpleName(), JsonSupport.toJson(authenticationRequest));
        return SSOMessageDetail.builder()
                .messageId(messageId)
                .authenticationProviderId(issuer)
                .ssoType(SSOType.OPENIDCONNECT)
                .messageType(AuthenticationRequest.class.getSimpleName())
                .details(messageDetails)
                .expiresOn(Date.from(OffsetDateTime.now().plusSeconds(SSO_MESSAGE_DETAIL_TTL_IN_SEC).toInstant()))
                .createdDateUtc(OffsetDateTime.now(Clock.systemUTC()))
                .build();
    }
}
