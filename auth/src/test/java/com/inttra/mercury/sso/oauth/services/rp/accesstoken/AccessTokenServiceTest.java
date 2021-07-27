package com.inttra.mercury.sso.oauth.services.rp.accesstoken;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.ClientAuthenticationMethodType;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import com.nimbusds.oauth2.sdk.TokenResponse;
import com.nimbusds.openid.connect.sdk.op.OIDCProviderMetadata;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

import static com.inttra.mercury.sso.oauth.services.misc.Utils.getTestOAuthMetadata;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class AccessTokenServiceTest {

    private SecretBasicAccessTokenService secretBasicAccessTokenService;
    private SecretPostAccessTokenService secretPostAccessTokenService;
    private Client jerseyClient;
    private SecurityContext securityContext;
    private Invocation.Builder invocationBuilder;

    @Before
    public void setUp() throws Exception {
       jerseyClient = mock(Client.class);
       secretBasicAccessTokenService = new SecretBasicAccessTokenService(jerseyClient);
       secretPostAccessTokenService = new SecretPostAccessTokenService(jerseyClient);
       securityContext = mock(SecurityContext.class);
       when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());
       WebTarget webTarget = mock(WebTarget.class);
       invocationBuilder = mock(Invocation.Builder.class);
       when(jerseyClient.target(anyString())).thenReturn(webTarget);
       when(webTarget.request(MediaType.APPLICATION_FORM_URLENCODED)).thenReturn(invocationBuilder);
       when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
    }

    @Test
    public void getAccessTokenSecret_Basic() throws Exception {
        String authorizationCode = UUID.randomUUID().toString();
        ArgumentCaptor<String> tokeurlArgumentCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Entity> entityArgumentCaptor = ArgumentCaptor.forClass(Entity.class);
        ArgumentCaptor<String> headerKeyArgumentCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> headerValueArgumentCapture = ArgumentCaptor.forClass(String.class);
        OAuthMetadata oAuthMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        oAuthMetadata.getClientInfo().setAuthenticationMethodType(ClientAuthenticationMethodType.SECRET_BASIC);
        OIDCProviderMetadata providerMetadata = OAuthUtils.getProviderMetadata(oAuthMetadata);

        String idtokenStr = ResourceHelper.getResourceAsString("sso/oauth/openid/idtoken.json");
        when(invocationBuilder.post(any(Entity.class), ArgumentMatchers.eq(String.class))).thenReturn(idtokenStr);
        TokenResponse tokenResponse = secretBasicAccessTokenService.getAccessToken(oAuthMetadata.getClientInfo(), providerMetadata.getTokenEndpointURI().toString(), authorizationCode);
        verify(jerseyClient, times(1)).target(tokeurlArgumentCapture.capture());
        verify(invocationBuilder, times(1)).post(entityArgumentCaptor.capture(), ArgumentMatchers.eq(String.class));
        verify(invocationBuilder, times(1)).header(headerKeyArgumentCapture.capture(), headerValueArgumentCapture.capture());

        Assert.assertNotNull(tokenResponse);
        Assert.assertTrue(tokenResponse.indicatesSuccess());
        Assert.assertNotNull(tokenResponse.toSuccessResponse());
        Assert.assertEquals(providerMetadata.getTokenEndpointURI().toString(), tokeurlArgumentCapture.getValue());
        String payload = (String) entityArgumentCaptor.getValue().getEntity();
        Map<String, String> params = JsonSupport.fromJson(payload, Map.class);
        Assert.assertEquals(3, params.size());
        Assert.assertEquals(authorizationCode, params.get("code"));
        Assert.assertEquals("authorization_code", params.get("grant_type"));
        Assert.assertEquals(oAuthMetadata.getClientInfo().getRedirectUri(), params.get("redirect_uri"));
        Assert.assertEquals("Authorization", headerKeyArgumentCapture.getValue());
        Assert.assertFalse(Strings.isNullOrEmpty(headerValueArgumentCapture.getValue()));
        verifyNoMoreInteractions(jerseyClient, invocationBuilder);
    }

    @Test
    public void getAccessTokenSecret_POST() throws Exception {
        String authorizationCode = UUID.randomUUID().toString();
        ArgumentCaptor<String> tokeurlArgumentCapture = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Entity> entityArgumentCaptor = ArgumentCaptor.forClass(Entity.class);

        OAuthMetadata oAuthMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        oAuthMetadata.getClientInfo().setAuthenticationMethodType(ClientAuthenticationMethodType.SECRET_POST);

        OIDCProviderMetadata providerMetadata = OAuthUtils.getProviderMetadata(oAuthMetadata);

        String idtokenStr = ResourceHelper.getResourceAsString("sso/oauth/openid/idtoken.json");
        when(invocationBuilder.post(any(Entity.class), ArgumentMatchers.eq(String.class))).thenReturn(idtokenStr);
        TokenResponse tokenResponse = secretPostAccessTokenService.getAccessToken(oAuthMetadata.getClientInfo(), providerMetadata.getTokenEndpointURI().toString(), authorizationCode);
        verify(jerseyClient, times(1)).target(tokeurlArgumentCapture.capture());
        verify(invocationBuilder, times(1)).post(entityArgumentCaptor.capture(), ArgumentMatchers.eq(String.class));

        Assert.assertNotNull(tokenResponse);
        Assert.assertTrue(tokenResponse.indicatesSuccess());
        Assert.assertNotNull(tokenResponse.toSuccessResponse());
        Assert.assertEquals(providerMetadata.getTokenEndpointURI().toString(), tokeurlArgumentCapture.getValue());
        String payload = (String) entityArgumentCaptor.getValue().getEntity();
        Map<String, String> params = JsonSupport.fromJson(payload, Map.class);
        Assert.assertEquals(5, params.size());
        Assert.assertEquals(authorizationCode, params.get("code"));
        Assert.assertEquals("authorization_code", params.get("grant_type"));
        Assert.assertEquals(oAuthMetadata.getClientInfo().getRedirectUri(), params.get("redirect_uri"));
        Assert.assertEquals(oAuthMetadata.getClientInfo().getClientId(), params.get("client_id"));
        Assert.assertEquals(oAuthMetadata.getClientInfo().getClientSecret(), params.get("client_secret"));
        verifyNoMoreInteractions(jerseyClient, invocationBuilder);
    }

    @Test
    public void getAccessToken_ErrorResponse() throws Exception {
        OAuthMetadata oAuthMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        String idtokenStr = ResourceHelper.getResourceAsString("sso/oauth/openid/idtokenerror.json");
        when(invocationBuilder.post(any(Entity.class), ArgumentMatchers.eq(String.class))).thenReturn(idtokenStr);
        TokenResponse tokenResponse = secretBasicAccessTokenService.getAccessToken(oAuthMetadata.getClientInfo(), "", UUID.randomUUID().toString());
        Assert.assertNotNull(tokenResponse);
        Assert.assertFalse(tokenResponse.indicatesSuccess());
        Assert.assertNotNull(tokenResponse.toErrorResponse());
    }

    @Test(expected = IllegalStateException.class)
    public void getAccessTokenValidateClientAuthenticationMethod1() throws Exception {
        OAuthMetadata oAuthMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        oAuthMetadata.getClientInfo().setAuthenticationMethodType(ClientAuthenticationMethodType.SECRET_BASIC);
        secretPostAccessTokenService.getAccessToken(oAuthMetadata.getClientInfo(), "", UUID.randomUUID().toString());
    }

    @Test(expected = IllegalStateException.class)
    public void getAccessTokenValidateClientAuthenticationMethod2() throws Exception {
        OAuthMetadata oAuthMetadata = getTestOAuthMetadata((InttraPrincipal) securityContext.getUserPrincipal());
        oAuthMetadata.getClientInfo().setAuthenticationMethodType(ClientAuthenticationMethodType.SECRET_POST);
        secretBasicAccessTokenService.getAccessToken(oAuthMetadata.getClientInfo(), "", UUID.randomUUID().toString());
    }

}
