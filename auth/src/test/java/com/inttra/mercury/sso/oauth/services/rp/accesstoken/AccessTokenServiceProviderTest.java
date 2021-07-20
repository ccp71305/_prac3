package com.inttra.mercury.sso.oauth.services.rp.accesstoken;

import com.inttra.mercury.sso.oauth.model.ClientAuthenticationMethodType;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AccessTokenServiceProviderTest {

    private SecretBasicAccessTokenService secretBasicAccessTokenService;
    private SecretPostAccessTokenService secretPostAccessTokenService;
    private AccessTokenServiceProvider accessTokenServiceProvider;
    @Before
    public void setUp() throws Exception {
        secretBasicAccessTokenService = mock(SecretBasicAccessTokenService.class);
        secretPostAccessTokenService = mock(SecretPostAccessTokenService.class);
        accessTokenServiceProvider = new AccessTokenServiceProvider(secretBasicAccessTokenService, secretPostAccessTokenService);
    }

    @Test
    public void getAccessTokenService() {
        OAuthClientInfo clientInfo = mock(OAuthClientInfo.class);
        when(clientInfo.getAuthenticationMethodType()).thenReturn(ClientAuthenticationMethodType.SECRET_BASIC);
        AccessTokenService accessTokenService = accessTokenServiceProvider.getAccessTokenService(clientInfo);
        Assert.assertNotNull(accessTokenService);
        Assert.assertTrue(accessTokenService instanceof SecretBasicAccessTokenService);

        when(clientInfo.getAuthenticationMethodType()).thenReturn(ClientAuthenticationMethodType.SECRET_POST);
        accessTokenService = accessTokenServiceProvider.getAccessTokenService(clientInfo);
        Assert.assertNotNull(accessTokenService);
        Assert.assertTrue(accessTokenService instanceof SecretPostAccessTokenService);
    }


    @Test(expected = IllegalArgumentException.class)
    public void getAccessTokenServiceEx() {
        AccessTokenService accessTokenService = accessTokenServiceProvider.getAccessTokenService(null);
    }
}
