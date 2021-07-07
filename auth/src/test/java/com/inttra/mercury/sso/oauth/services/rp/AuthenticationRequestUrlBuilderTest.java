package com.inttra.mercury.sso.oauth.services.rp;

import com.google.common.base.Strings;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.nimbusds.oauth2.sdk.ResponseType;
import com.nimbusds.oauth2.sdk.Scope;
import com.nimbusds.oauth2.sdk.id.ClientID;
import com.nimbusds.oauth2.sdk.id.State;
import com.nimbusds.openid.connect.sdk.AuthenticationRequest;
import com.nimbusds.openid.connect.sdk.Nonce;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.util.List;

@Slf4j
public class AuthenticationRequestUrlBuilderTest {

    private AuthenticationRequestUrlBuilder authenticationRequestUrlBuilder;

    @Before
    public void setUp() throws Exception {
        authenticationRequestUrlBuilder = new AuthenticationRequestUrlBuilder();
    }

    @Test
    public void buildAuthRequestUri() throws URISyntaxException {
        String authorizationEndpointUri = "http://test.oauth.com/authorize";
        AuthenticationRequest authenticationRequest = buildAuthenicationRequest();
        String resultUrl = authenticationRequestUrlBuilder.buildAuthRequestUri(authorizationEndpointUri, authenticationRequest);
        Assert.assertNotNull(resultUrl);
        Assert.assertFalse(Strings.isNullOrEmpty(resultUrl));
        List<NameValuePair> params = URLEncodedUtils.parse(new URI(resultUrl), Charset.forName("UTF-8"));
        Assert.assertNotNull(params);
        Assert.assertFalse(params.isEmpty());
        validateNameValuePair(params, "scope", "openid");
        validateNameValuePair(params, "response_type", "code");
        validateNameValuePair(params, "client_id", authenticationRequest.getClientID().getValue());
        validateNameValuePair(params, "redirect_uri", authenticationRequest.getRedirectionURI().toString());
        validateNameValuePair(params, "state", authenticationRequest.getState().getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildAuthRequestUriEx1() throws URISyntaxException {
        authenticationRequestUrlBuilder.buildAuthRequestUri(null, null);
    }

    private void validateNameValuePair(List<NameValuePair> nameValuePairs, String name, String value) {
        NameValuePair nameValuePair = nameValuePairs.stream()
                .filter(nvPair -> name.equalsIgnoreCase(nvPair.getName()) && value.equalsIgnoreCase(nvPair.getValue()))
                .findFirst().orElse(null);
        if(nameValuePair == null) {
            Assert.fail(String.format(" QueryParam missing: Name: %s, Value: %s", name, value));
        }
    }

    private AuthenticationRequest buildAuthenicationRequest() throws URISyntaxException {
        ResponseType responseType = new ResponseType(ResponseType.Value.CODE);
        Scope scope = new Scope("openid");
        URI redirectUri = new URI("https://api.inttra.com/auth/oauth2/openid/authcode");
        ClientID clientID = new ClientID("testClientId");
        AuthenticationRequest.Builder builder  = new AuthenticationRequest
                .Builder(responseType, scope, clientID, redirectUri);
        builder.nonce(new Nonce(OAuthUtils.getRandomString()));
        builder.state(new State(OAuthUtils.getRandomString()));
        return builder.build();
    }
}
