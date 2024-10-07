package com.inttra.mercury.sso.oauth.services.rp;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.common.model.SSOType;
import com.inttra.mercury.sso.common.services.SSOMessageRepository;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import com.inttra.mercury.sso.oauth.services.rp.accesstoken.AccessTokenService;
import com.inttra.mercury.sso.oauth.services.rp.accesstoken.AccessTokenServiceProvider;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import com.nimbusds.oauth2.sdk.AccessTokenResponse;
import com.nimbusds.oauth2.sdk.TokenErrorResponse;
import com.nimbusds.oauth2.sdk.TokenResponse;
import com.nimbusds.openid.connect.sdk.AuthenticationRequest;
import com.nimbusds.openid.connect.sdk.OIDCTokenResponseParser;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;
import com.nimbusds.openid.connect.sdk.op.OIDCProviderMetadata;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.SecurityContext;
import net.minidev.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.sso.oauth.services.misc.Utils.getTestOAuthMetadata;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_SCOPE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_TOKEN;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class RelyingPartyServiceTest {

    private OAuthMetadataService oAuthMetadataService;
    private AuthenticationRequestUrlBuilder authenticationRequestUrlBuilder;
    private SSOMessageRepository ssoMessageRepository;
    private RelyingPartyService relyingPartyService;
    private SecurityContext securityContext;
    private UserService userService;
    private AccessTokenServiceProvider accessTokenServiceProvider;
    String referrerUrlBase64Encoded = Base64.getEncoder().encodeToString("https://test.referrer.com".getBytes(StandardCharsets.UTF_8));
    String destinationUrlBase64Encoded = Base64.getEncoder().encodeToString("https://test.inttra.com".getBytes(StandardCharsets.UTF_8));
    private final String tokenValue = UUID.randomUUID().toString();

    private UIConfigurationService uiConfigurationService;

    @Before
    public void setUp() throws Exception {
        oAuthMetadataService = mock(OAuthMetadataService.class);
        authenticationRequestUrlBuilder = new AuthenticationRequestUrlBuilder();
        ssoMessageRepository = mock(SSOMessageRepository.class);
        userService = mock(UserService.class);
        accessTokenServiceProvider = mock(AccessTokenServiceProvider.class);
        uiConfigurationService= mock(UIConfigurationService.class);
        relyingPartyService = new RelyingPartyService(oAuthMetadataService, authenticationRequestUrlBuilder, ssoMessageRepository,
                accessTokenServiceProvider, userService, mock(EnvironmentConfig.class),uiConfigurationService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());
        Token token = Token.builder().accessToken(tokenValue).build();
        when(userService.generateToken(any(User.class), eq("authorization_code"))).thenReturn(token);
    }

    @Test
    public void sendAuthorizationRequest() throws Exception {
      HttpServletResponse response = mock(HttpServletResponse.class);
      OAuthMetadata providerMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
      when(oAuthMetadataService.getAuthorizationProviderMetadataForHost(anyString())).thenReturn(Optional.of(providerMetadata));
      ArgumentCaptor<SSOMessageDetail> ssoMessageDetailArgumentCaptor = ArgumentCaptor.forClass(SSOMessageDetail.class);
      ArgumentCaptor<String> redirectUrlArgumentCapture = ArgumentCaptor.forClass(String.class);
      relyingPartyService.sendAuthorizationRequest(response, referrerUrlBase64Encoded, destinationUrlBase64Encoded);

      verify(ssoMessageRepository).saveSSOMessageDetail(ssoMessageDetailArgumentCaptor.capture());
      SSOMessageDetail ssoMessageDetail = ssoMessageDetailArgumentCaptor.getValue();
        System.out.println(JsonSupport.toJson(ssoMessageDetail));
      Assert.assertNotNull(ssoMessageDetail);
      Assert.assertEquals(providerMetadata.getId(), ssoMessageDetail.getAuthenticationProviderId());
      Assert.assertEquals(SSOType.OPENIDCONNECT, ssoMessageDetail.getSsoType());
      Assert.assertEquals(AuthenticationRequest.class.getSimpleName(), ssoMessageDetail.getMessageType());
      Assert.assertNotNull(ssoMessageDetail.getDetails());
      Assert.assertFalse(ssoMessageDetail.getDetails().isEmpty());

      verify(response).sendRedirect(redirectUrlArgumentCapture.capture());
      Assert.assertFalse(Strings.isNullOrEmpty(redirectUrlArgumentCapture.getValue()));

      verify(oAuthMetadataService, times(1)).getAuthorizationProviderMetadataForHost(anyString());
      verify(ssoMessageRepository, times(1)).saveSSOMessageDetail(any(SSOMessageDetail.class));
      verify(response, times(1)).sendRedirect(anyString());
      verifyNoMoreInteractions(oAuthMetadataService, ssoMessageRepository, response);
    }

    @Test(expected = RelyingPartyServiceException.class)
    public void sendAuthorizationRequestNoProviderMetadataFound() {
        HttpServletResponse response = mock(HttpServletResponse.class);
        relyingPartyService.sendAuthorizationRequest(response, referrerUrlBase64Encoded, destinationUrlBase64Encoded);
    }

    @Test(expected = RelyingPartyServiceException.class)
    public void sendAuthorizationRequestClientInfoDetailMissing() throws Exception {
        HttpServletResponse response = mock(HttpServletResponse.class);
        OAuthMetadata providerMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        providerMetadata.getClientInfo().setScope(null);
        when(oAuthMetadataService.getAuthorizationProviderMetadataForHost(anyString())).thenReturn(Optional.of(providerMetadata));
        relyingPartyService.sendAuthorizationRequest(response, referrerUrlBase64Encoded, destinationUrlBase64Encoded);
    }

    @Test(expected = RelyingPartyServiceException.class)
    public void sendAuthorizationRequestClientInfoDetailMissing2() throws Exception {
        HttpServletResponse response = mock(HttpServletResponse.class);
        OAuthMetadata providerMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        providerMetadata.getClientInfo().setClientId(null);
        when(oAuthMetadataService.getAuthorizationProviderMetadataForHost(anyString())).thenReturn(Optional.of(providerMetadata));
        relyingPartyService.sendAuthorizationRequest(response, referrerUrlBase64Encoded, destinationUrlBase64Encoded);
    }

    @Test
    public void processAuthorizationResponse() throws Exception {
        String state = OAuthUtils.getRandomString();
        String authCode = OAuthUtils.getRandomString();
        HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
        HttpServletResponse httpServletResponse = mock(HttpServletResponse.class);
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("https://api-alpha.inttra.com/auth/oauth2"));
        String queryString = String.format("code=%s&state=%s", authCode,state);
        when(httpServletRequest.getQueryString()).thenReturn(queryString);
        SSOMessageDetail messageDetail = ResourceHelper.getJsonResource("sso/common/ssomessagedetail.json", SSOMessageDetail.class);
        messageDetail.setMessageId(state);
        when(ssoMessageRepository.getSSOMessageDetail(eq(state), eq(AuthenticationRequest.class.getSimpleName())))
                .thenReturn(Optional.of(messageDetail));
        OAuthMetadata providerMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        providerMetadata.getClientInfo().setClientId("229886501626-9ipi8jkv64irpk2ula1lqj71o1f4nepi.apps.googleusercontent.com");
        when(oAuthMetadataService.getAuthorizationProviderMetadata(anyString())).thenReturn(Optional.of(providerMetadata));
        when(oAuthMetadataService.decryptClientInfo(any(OAuthClientInfo.class))).thenReturn(providerMetadata.getClientInfo());

        AccessTokenService accessTokenService = mock(AccessTokenService.class);
        when(accessTokenServiceProvider.getAccessTokenService(any(OAuthClientInfo.class))).thenReturn(accessTokenService);

        TokenResponse tokenResponse = getSuccessTokenResponse();
        when(accessTokenService.getAccessToken(any(OAuthClientInfo.class), anyString(), eq(authCode))).thenReturn(tokenResponse);
        IDTokenClaimsSet claimsSet = getIDTokenClaimSet();
        when(accessTokenService.validateSuccessTokenResponse(any(AccessTokenResponse.class), any(OIDCProviderMetadata.class),
                any(OAuthClientInfo.class))).thenReturn(claimsSet);
        User user = User.builder().emailAddress("test@test.com").userStatus("ACTIVE").roles(Collections.emptySet()).entitlements(Collections.emptySet()).build();
        when(userService.getSSOUserByLogin(eq("test@test.com"), anyString())).thenReturn(user);
        relyingPartyService.processAuthorizationResponse(httpServletRequest, httpServletResponse);

        verify(ssoMessageRepository, times(1)).getSSOMessageDetail(anyString(), anyString());
        verify(oAuthMetadataService, times(1)).getAuthorizationProviderMetadata(anyString());
        verify(oAuthMetadataService, times(1)).decryptClientInfo(any(OAuthClientInfo.class));

        verify(accessTokenServiceProvider, times(1)).getAccessTokenService(any(OAuthClientInfo.class));
        verify(accessTokenService, times(1)).getAccessToken(any(OAuthClientInfo.class), anyString(), eq(authCode));
        verify(accessTokenService, times(1)).validateSuccessTokenResponse(any(AccessTokenResponse.class),
                any(OIDCProviderMetadata.class), any(OAuthClientInfo.class));
        verify(userService, times(1)).getSSOUserByLogin(eq(claimsSet.getSubject().getValue()), anyString());
        verify(userService, times(1)).generateToken(any(User.class), eq("authorization_code"));

        ArgumentCaptor<Cookie> cookieArgumentCaptor = ArgumentCaptor.forClass(Cookie.class);
        verify(httpServletResponse, times(2)).addCookie(cookieArgumentCaptor.capture());

        ArgumentCaptor<String> urlStringArgumentCaptor = ArgumentCaptor.forClass(String.class);
        verify(httpServletResponse, times(1)).sendRedirect(urlStringArgumentCaptor.capture());

        Assert.assertNotNull(cookieArgumentCaptor.getAllValues());
        Assert.assertEquals(2, cookieArgumentCaptor.getAllValues().size());
        Assert.assertEquals(COOKIE_NAME_TOKEN, cookieArgumentCaptor.getAllValues().get(0).getName());
        Assert.assertEquals(tokenValue, cookieArgumentCaptor.getAllValues().get(0).getValue());
        Assert.assertEquals(COOKIE_NAME_SCOPE, cookieArgumentCaptor.getAllValues().get(1).getName());


        Assert.assertFalse(Strings.isNullOrEmpty(urlStringArgumentCaptor.getValue()));
        Assert.assertTrue(messageDetail.getDestinationUrl().equalsIgnoreCase(urlStringArgumentCaptor.getValue()));
        verifyNoMoreInteractions(oAuthMetadataService, ssoMessageRepository, userService, accessTokenServiceProvider, httpServletResponse);
    }

    @Test(expected = RelyingPartyServiceException.class)
    public void processAuthorizationResponseUserNotFoundException() throws Exception {
        String state = OAuthUtils.getRandomString();
        String authCode = OAuthUtils.getRandomString();
        HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
        HttpServletResponse httpServletResponse = mock(HttpServletResponse.class);
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("https://api-alpha.inttra.com/auth/oauth2"));
        String queryString = String.format("code=%s&state=%s", authCode,state);
        when(httpServletRequest.getQueryString()).thenReturn(queryString);
        SSOMessageDetail messageDetail = ResourceHelper.getJsonResource("sso/common/ssomessagedetail.json", SSOMessageDetail.class);
        messageDetail.setMessageId(state);
        when(ssoMessageRepository.getSSOMessageDetail(eq(state), eq(AuthenticationRequest.class.getSimpleName())))
                .thenReturn(Optional.of(messageDetail));
        OAuthMetadata providerMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        providerMetadata.getClientInfo().setClientId("229886501626-9ipi8jkv64irpk2ula1lqj71o1f4nepi.apps.googleusercontent.com");
        when(oAuthMetadataService.getAuthorizationProviderMetadata(anyString())).thenReturn(Optional.of(providerMetadata));
        when(oAuthMetadataService.decryptClientInfo(any(OAuthClientInfo.class))).thenReturn(providerMetadata.getClientInfo());

        AccessTokenService accessTokenService = mock(AccessTokenService.class);
        when(accessTokenServiceProvider.getAccessTokenService(any(OAuthClientInfo.class))).thenReturn(accessTokenService);

        TokenResponse tokenResponse = getSuccessTokenResponse();
        when(accessTokenService.getAccessToken(any(OAuthClientInfo.class), anyString(), eq(authCode))).thenReturn(tokenResponse);
        IDTokenClaimsSet claimsSet = getIDTokenClaimSet();
        when(accessTokenService.validateSuccessTokenResponse(any(AccessTokenResponse.class), any(OIDCProviderMetadata.class),
                any(OAuthClientInfo.class))).thenReturn(claimsSet);
        when(userService.getSSOUserByLogin(eq("test@test.com"), anyString())).thenReturn(null);

        relyingPartyService.processAuthorizationResponse(httpServletRequest, httpServletResponse);
    }

    @Test(expected = RelyingPartyServiceException.class)
    public void processAuthorizationErrorResponse() throws Exception {
        String state = OAuthUtils.getRandomString();
        HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
        HttpServletResponse httpServletResponse = mock(HttpServletResponse.class);
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("https://api-alpha.inttra.com/auth/oauth2"));
        String queryString = String.format("error=invalid_request&state=%s", state);
        when(httpServletRequest.getQueryString()).thenReturn(queryString);
        relyingPartyService.processAuthorizationResponse(httpServletRequest, httpServletResponse);
    }

    @Test(expected = RelyingPartyServiceException.class)
    public void processTokenErrorResponse() throws Exception {
        String state = OAuthUtils.getRandomString();
        String authCode = OAuthUtils.getRandomString();
        HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
        HttpServletResponse httpServletResponse = mock(HttpServletResponse.class);
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("https://api-alpha.inttra.com/auth/oauth2"));
        String queryString = String.format("code=%s&state=%s", authCode,state);
        when(httpServletRequest.getQueryString()).thenReturn(queryString);
        SSOMessageDetail messageDetail = ResourceHelper.getJsonResource("sso/common/ssomessagedetail.json", SSOMessageDetail.class);
        messageDetail.setMessageId(state);
        when(ssoMessageRepository.getSSOMessageDetail(eq(state), eq(AuthenticationRequest.class.getSimpleName())))
                .thenReturn(Optional.of(messageDetail));
        OAuthMetadata providerMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        providerMetadata.getClientInfo().setClientId("229886501626-9ipi8jkv64irpk2ula1lqj71o1f4nepi.apps.googleusercontent.com");
        when(oAuthMetadataService.getAuthorizationProviderMetadata(anyString())).thenReturn(Optional.of(providerMetadata));

        AccessTokenService accessTokenService = mock(AccessTokenService.class);
        when(accessTokenServiceProvider.getAccessTokenService(any(OAuthClientInfo.class))).thenReturn(accessTokenService);

        TokenResponse tokenResponse = getErrorTokenResponse();
        when(accessTokenService.getAccessToken(any(OAuthClientInfo.class), anyString(), eq(authCode))).thenReturn(tokenResponse);
        doCallRealMethod().when(accessTokenService).processErrorTokenResponse(any(TokenErrorResponse.class));
        relyingPartyService.processAuthorizationResponse(httpServletRequest, httpServletResponse);

        verify(ssoMessageRepository, times(1)).getSSOMessageDetail(anyString(), anyString());
        verify(oAuthMetadataService, times(1)).getAuthorizationProviderMetadata(anyString());
        verify(accessTokenServiceProvider, times(1)).getAccessTokenService(any(OAuthClientInfo.class));
        verify(accessTokenService, times(1)).getAccessToken(any(OAuthClientInfo.class), anyString(), eq(authCode));
        verifyNoMoreInteractions(oAuthMetadataService, ssoMessageRepository, userService, accessTokenServiceProvider, httpServletResponse);
    }

    private TokenResponse getSuccessTokenResponse() throws Exception {
        String idtokenStr = ResourceHelper.getResourceAsString("sso/oauth/openid/idtoken.json");
        JSONObject idTokenJson = OAuthUtils.getJsonParser().parse(idtokenStr, JSONObject.class);
        return OIDCTokenResponseParser.parse(idTokenJson);
    }

    private TokenResponse getErrorTokenResponse() throws Exception {
        String idtokenStr = ResourceHelper.getResourceAsString("sso/oauth/openid/idtokenerror.json");
        JSONObject idTokenJson = OAuthUtils.getJsonParser().parse(idtokenStr, JSONObject.class);
        return OIDCTokenResponseParser.parse(idTokenJson);
    }

    private IDTokenClaimsSet getIDTokenClaimSet() throws Exception {
        String idclaimsetStr = ResourceHelper.getResourceAsString("sso/oauth/openid/idclaimsset.json");
        return IDTokenClaimsSet.parse(idclaimsetStr);
    }

}
