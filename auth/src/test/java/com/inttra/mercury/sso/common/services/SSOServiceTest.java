package com.inttra.mercury.sso.common.services;

import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import com.inttra.mercury.sso.oauth.services.common.OAuthSessionService;
import com.inttra.mercury.sso.saml.services.common.SamlSessionService;
import com.inttra.mercury.sso.saml.services.metadata.MetadataService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class SSOServiceTest {

    private SSOService ssoService;
    private UrlMappingService urlMappingService;
    private EnvironmentConfig environmentConfig;
    private SamlSessionService samlSessionService;
    private OAuthSessionService oAuthSessionService;
    private OAuthMetadataService oAuthMetadataService;
    private MetadataService samlMetadataService;

    @Before
    public void setUp() throws Exception {
        urlMappingService = mock(UrlMappingService.class);
        samlSessionService = mock(SamlSessionService.class);
        oAuthSessionService = mock(OAuthSessionService.class);
        oAuthMetadataService = mock(OAuthMetadataService.class);
        samlMetadataService = mock(MetadataService.class);

        environmentConfig = EnvironmentConfig.builder()
                .loginPortalUrl("https://login.inttra.com")
                .build();
        when(urlMappingService.getMappedUrl(anyString())).thenReturn("https://my.inttra.com/dashboard");
        ssoService = new SSOService(samlSessionService, urlMappingService, oAuthSessionService
                , oAuthMetadataService, samlMetadataService, environmentConfig);
    }

    @Test
    public void getMappedUrl() {
        String urlParams = "{ \"appName\": \"dashboard\"}";
        Assert.assertEquals("https://my.inttra.com/dashboard", ssoService.getMappedUrl(getEncodedString(urlParams)));
    }

    @Test
    public void getUserSession_NonSSOUser() throws Exception {
        String referrer = "https://staging.e2open.com";
        String urlParams = "{ \"appName\": \"dashboard\"}";
        when(samlSessionService.isSamlHost(referrer)).thenReturn(false);
        HttpServletResponse response = mock(HttpServletResponse.class);

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                String redirectUrl = invocation.getArgument(0);
                Assert.assertTrue(redirectUrl.startsWith("https://login.inttra.com"));
                return null;
            }
        }).when(response).sendRedirect(anyString());
        ssoService.getUserSession(response, getEncodedString(referrer), getEncodedString(urlParams));
        verify(samlSessionService, times(1)).isSamlHost(referrer);
        verify(urlMappingService, times(1)).getMappedUrl(getEncodedString(urlParams));
        verifyNoMoreInteractions(samlSessionService, urlMappingService);

    }

    @Test
    public void getUserSession_SSOUser() throws Exception {
        String referrer = "https://staging.e2open.com";
        String urlParams = "{ \"appName\": \"dashboard\"}";
        when(samlSessionService.isSamlHost(referrer)).thenReturn(true);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ssoService.getUserSession(response, getEncodedString(referrer), getEncodedString(urlParams));
        verify(samlSessionService, times(1)).isSamlHost(referrer);
        verify(urlMappingService, times(1)).getMappedUrl(getUrlEncodedString(urlParams));
        verify(samlSessionService, times(1)).getUserSession(response, getEncodedString(referrer), getEncodedString("https://my.inttra.com/dashboard"));
        verifyNoMoreInteractions(samlSessionService, urlMappingService);
    }

    @Test
    public void getAuthProviderNamesTest() {
        when(oAuthMetadataService.fetchAllAuthenticationProviderNames()).thenReturn(Collections.singletonList("GOOGLE"));
        when(samlMetadataService.fetchAllExternalIDPProviderNames()).thenReturn(Collections.singletonList("E2OPEN"));
        List<String> authProviderNameList = ssoService.getAuthProviderNames();
        Assert.assertNotNull(authProviderNameList);
        Assert.assertEquals(2, authProviderNameList.size());
        Assert.assertTrue(authProviderNameList.contains("GOOGLE"));
        Assert.assertTrue(authProviderNameList.contains("E2OPEN"));
        verify(oAuthMetadataService, times(1)).fetchAllAuthenticationProviderNames();
        verify(samlMetadataService, times(1)).fetchAllExternalIDPProviderNames();
        verifyNoMoreInteractions(oAuthMetadataService, samlMetadataService);
    }

    private String getEncodedString(String param) {
        return Base64.getEncoder().encodeToString(param.getBytes(StandardCharsets.UTF_8));
    }
    private String getUrlEncodedString(String param) {
        return Base64.getUrlEncoder().encodeToString(param.getBytes(StandardCharsets.UTF_8));
    }
}
