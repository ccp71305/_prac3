package com.inttra.mercury.sso.oauth.services.rp.accesstoken;

import com.google.inject.Inject;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.nimbusds.oauth2.sdk.GeneralException;
import com.nimbusds.oauth2.sdk.TokenResponse;
import com.nimbusds.openid.connect.sdk.OIDCTokenResponse;
import com.nimbusds.openid.connect.sdk.OIDCTokenResponseParser;
import com.nimbusds.openid.connect.sdk.op.OIDCProviderMetadata;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.Map;

@Slf4j
public abstract class AccessTokenService {

    private Client jerseyClient;

    @Inject
    public AccessTokenService(Client jerseyClient) {
        this.jerseyClient = jerseyClient;
    }

    public TokenResponse getAccessToken(OAuthMetadata oAuthMetadata, String authorizationCode) throws GeneralException, IOException, net.minidev.json.parser.ParseException {
        try {
            validateAuthenticationMethodType(oAuthMetadata.getClientInfo());
            OIDCProviderMetadata providerMetadata = OAuthUtils.getProviderMetadata(oAuthMetadata);
            Map<String, String> form = getTokenRequestParameters(authorizationCode, oAuthMetadata.getClientInfo());
            WebTarget webResource = jerseyClient.target(providerMetadata.getTokenEndpointURI().toString());
            Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_FORM_URLENCODED);

            Map<String, String> headers = getHeaders(oAuthMetadata.getClientInfo());
            if(headers != null && !headers.isEmpty()) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    invocationBuilder = invocationBuilder.header(entry.getKey(), entry.getValue());
                }
            }

            String resultResponse = invocationBuilder.post(Entity.entity(form, MediaType.APPLICATION_FORM_URLENCODED_TYPE), String.class);
            JSONObject resultObject = OAuthUtils.getJsonParser().parse(resultResponse, JSONObject.class);
            return OIDCTokenResponseParser.parse(resultObject);
        }
        catch (com.nimbusds.oauth2.sdk.ParseException pex) {
            log.error("Error during parsing Token(oauth2) response: ", pex);
            throw pex;
        }
        catch (Exception ex) {
            log.error("Error during token request call. ", ex);
            throw ex;
        }
    }

    /**
     * Validate the ClientAuthenticationMethodType
     * @param clientInfo
     */
    protected abstract void validateAuthenticationMethodType(OAuthClientInfo clientInfo);

    /**
     * Get headers if required.
     * @param clientInfo
     * @return
     */
    protected abstract Map<String, String> getHeaders(OAuthClientInfo clientInfo);

    /**
     * Build form parameters
     * @param authorizationCode
     * @param clientInfo
     * @return
     */
    protected abstract Map<String, String> getTokenRequestParameters(String authorizationCode, OAuthClientInfo clientInfo);


    private void validateToken(OIDCTokenResponse tokenResponse, OIDCProviderMetadata providerMetadata) {


    }
}
