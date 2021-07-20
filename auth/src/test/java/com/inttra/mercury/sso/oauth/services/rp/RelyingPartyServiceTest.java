package com.inttra.mercury.sso.oauth.services.rp;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.common.model.SSOType;
import com.inttra.mercury.sso.common.services.SSOMessageRepository;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import com.inttra.mercury.util.ResourceHelper;
import com.nimbusds.openid.connect.sdk.AuthenticationRequest;
import net.minidev.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.SecurityContext;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
    String referrerUrlBase64Encoded = Base64.getEncoder().encodeToString("https://test.referrer.com".getBytes(StandardCharsets.UTF_8));
    String destinationUrlBase64Encoded = Base64.getEncoder().encodeToString("https://test.inttra.com".getBytes(StandardCharsets.UTF_8));

    @Before
    public void setUp() throws Exception {
        oAuthMetadataService = mock(OAuthMetadataService.class);
        authenticationRequestUrlBuilder = new AuthenticationRequestUrlBuilder();
        ssoMessageRepository = mock(SSOMessageRepository.class);
        relyingPartyService = new RelyingPartyService(oAuthMetadataService, authenticationRequestUrlBuilder, ssoMessageRepository);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());
    }

    @Test
    public void sendAuthorizationRequest() throws Exception {
      HttpServletResponse response = mock(HttpServletResponse.class);
      OAuthMetadata providerMetadata = getTestOAuthMetadata();
      when(oAuthMetadataService.getAuthorizationProviderMetadataForHost(anyString())).thenReturn(Optional.of(providerMetadata));
      ArgumentCaptor<SSOMessageDetail> ssoMessageDetailArgumentCaptor = ArgumentCaptor.forClass(SSOMessageDetail.class);
      ArgumentCaptor<String> redirectUrlArgumentCapture = ArgumentCaptor.forClass(String.class);
      relyingPartyService.sendAuthorizationRequest(response, referrerUrlBase64Encoded, destinationUrlBase64Encoded);

      verify(ssoMessageRepository).saveSSOMessageDetail(ssoMessageDetailArgumentCaptor.capture());
      SSOMessageDetail ssoMessageDetail = ssoMessageDetailArgumentCaptor.getValue();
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
        OAuthMetadata providerMetadata = getTestOAuthMetadata();
        providerMetadata.getClientInfo().setScope(null);
        when(oAuthMetadataService.getAuthorizationProviderMetadataForHost(anyString())).thenReturn(Optional.of(providerMetadata));
        relyingPartyService.sendAuthorizationRequest(response, referrerUrlBase64Encoded, destinationUrlBase64Encoded);
    }

    @Test(expected = RelyingPartyServiceException.class)
    public void sendAuthorizationRequestClientInfoDetailMissing2() throws Exception {
        HttpServletResponse response = mock(HttpServletResponse.class);
        OAuthMetadata providerMetadata = getTestOAuthMetadata();
        providerMetadata.getClientInfo().setClientId(null);
        when(oAuthMetadataService.getAuthorizationProviderMetadataForHost(anyString())).thenReturn(Optional.of(providerMetadata));
        relyingPartyService.sendAuthorizationRequest(response, referrerUrlBase64Encoded, destinationUrlBase64Encoded);
    }


    private OAuthMetadata getTestOAuthMetadata() throws Exception {
        String testProviderMetadataJson = ResourceHelper.getResourceAsString("sso/oauth/metadata/provider/metadata_google.json");
        JSONObject metadata = OAuthUtils.getJsonParser().parse(testProviderMetadataJson, JSONObject.class);
        OAuthClientInfo clientInfo = OAuthClientInfo.builder()
                .clientId("testClientId")
                .clientSecret("testClientPassword")
                .redirectUri("https://api-alpha.inttra.com/auth/oauth2")
                .scope("openid")
                .build();
        return OAuthMetadata.builder()
                .id(OAuthUtils.parseOIDCProviderMetadata(metadata).getIssuer().getValue())
                .metadataType(OAuthMetadataType.PROVIDER)
                .activeFlag(true)
                .audit(new Audit((InttraPrincipal) securityContext.getUserPrincipal()))
                .oidcMetadata(metadata)
                .isDynamic(false)
                .clientInfo(clientInfo)
                .build();
    }
}
