package com.inttra.mercury.sso.oauth.services.rp;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.common.model.SSOType;
import com.inttra.mercury.sso.common.services.SSOMessageRepository;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import com.inttra.mercury.sso.oauth.services.rp.accesstoken.AccessTokenServiceProvider;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.utils.sso.SSOHelper;
import com.nimbusds.oauth2.sdk.GeneralException;
import com.nimbusds.oauth2.sdk.ResponseType;
import com.nimbusds.oauth2.sdk.Scope;
import com.nimbusds.oauth2.sdk.TokenResponse;
import com.nimbusds.oauth2.sdk.http.HTTPRequest;
import com.nimbusds.oauth2.sdk.id.ClientID;
import com.nimbusds.oauth2.sdk.id.Issuer;
import com.nimbusds.oauth2.sdk.id.State;
import com.nimbusds.openid.connect.sdk.AuthenticationErrorResponse;
import com.nimbusds.openid.connect.sdk.AuthenticationRequest;
import com.nimbusds.openid.connect.sdk.AuthenticationResponse;
import com.nimbusds.openid.connect.sdk.AuthenticationResponseParser;
import com.nimbusds.openid.connect.sdk.AuthenticationSuccessResponse;
import com.nimbusds.openid.connect.sdk.Nonce;
import com.nimbusds.openid.connect.sdk.OIDCTokenResponseParser;
import com.nimbusds.openid.connect.sdk.op.OIDCProviderMetadata;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.ParseException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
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
    private static final int SSO_MESSAGE_DETAIL_TTL_IN_SEC = 60 * 10; // 10 minutes

    @Inject
    public RelyingPartyService(OAuthMetadataService oAuthMetadataService,
                               AuthenticationRequestUrlBuilder authenticationRequestUrlBuilder,
                               SSOMessageRepository ssoMessageRepository,
                               AccessTokenServiceProvider accessTokenServiceProvider) {
        this.oAuthMetadataService = oAuthMetadataService;
        this.base64Decoder = Base64.getDecoder();
        this.authenticationRequestUrlBuilder = authenticationRequestUrlBuilder;
        this.ssoMessageRepository = ssoMessageRepository;
        this.accessTokenServiceProvider = accessTokenServiceProvider;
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
            HTTPRequest httpRequest = new HTTPRequest(HTTPRequest.Method.GET, SSOHelper.getURI(httpServletRequest));
            AuthenticationResponse authenticationResponse = AuthenticationResponseParser.parse(httpRequest);
            state = authenticationResponse.getState().getValue();
            if(authenticationResponse instanceof AuthenticationSuccessResponse) {
                log.info(String.format("StateId: %s -  Authentication Success Response received.", state));
                processAuthenticationSuccessResponse(authenticationResponse.toSuccessResponse());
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

    private void processAuthenticationSuccessResponse(AuthenticationSuccessResponse response) throws GeneralException, IOException, ParseException {
        // validate state
        SSOMessageDetail ssoMessageDetail = validateAndGetState(response.getState(), AuthenticationRequest.class.getSimpleName());

        // initiate
        OAuthMetadata oAuthMetadata = oAuthMetadataService.getAuthorizationProviderMetadata(ssoMessageDetail.getAuthenticationProviderId())
                .orElseThrow(() -> new IllegalArgumentException("No metadata found for providerId: " + ssoMessageDetail.getAuthenticationProviderId()));
        OIDCProviderMetadata providerMetadata = OAuthUtils.getProviderMetadata(oAuthMetadata);

        TokenResponse tokenResponse = accessTokenServiceProvider.getAccessTokenService(oAuthMetadata.getClientInfo())
                .getAccessToken(oAuthMetadata, response.getAuthorizationCode().getValue())

    }



    private void processAuthenticationErrorResponse(AuthenticationErrorResponse response) {

    }

    private SSOMessageDetail validateAndGetState(State state, String messageType) {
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
        Scope scope = new Scope(clientInfo.getScope());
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
        Date expiresOn = new Date();
        expiresOn.toInstant().plusSeconds(SSO_MESSAGE_DETAIL_TTL_IN_SEC);
        return SSOMessageDetail.builder()
                .messageId(messageId)
                .authenticationProviderId(issuer)
                .ssoType(SSOType.OPENIDCONNECT)
                .messageType(AuthenticationRequest.class.getSimpleName())
                .details(messageDetails)
                .expiresOn(expiresOn)
                .createdDateUtc(OffsetDateTime.now(Clock.systemUTC()))
                .build();
    }
}
