package com.inttra.mercury.sso.common.services;

import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.sso.oauth.services.common.OAuthSessionService;
import com.inttra.mercury.sso.saml.services.common.SamlSessionService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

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

    @Before
    public void setUp() throws Exception {
        urlMappingService = mock(UrlMappingService.class);
        samlSessionService = mock(SamlSessionService.class);
        oAuthSessionService = mock(OAuthSessionService.class);
        environmentConfig = EnvironmentConfig.builder()
                .loginPortalUrl("https://login.inttra.com")
                .build();
        when(urlMappingService.getMappedUrl(anyString())).thenReturn("https://my.inttra.com/dashboard");
        ssoService = new SSOService(samlSessionService, urlMappingService, oAuthSessionService, environmentConfig);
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


    private String getEncodedString(String param) {
        return Base64.getEncoder().encodeToString(param.getBytes(StandardCharsets.UTF_8));
    }
    private String getUrlEncodedString(String param) {
        return Base64.getUrlEncoder().encodeToString(param.getBytes(StandardCharsets.UTF_8));
    }

}
