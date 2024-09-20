package com.inttra.mercury.sso.oauth.services.rp.accesstoken;

import com.google.inject.Inject;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OIDAuthenticationException;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jwt.JWT;
import com.nimbusds.oauth2.sdk.AccessTokenResponse;
import com.nimbusds.oauth2.sdk.ErrorObject;
import com.nimbusds.oauth2.sdk.GeneralException;
import com.nimbusds.oauth2.sdk.TokenErrorResponse;
import com.nimbusds.oauth2.sdk.TokenResponse;
import com.nimbusds.oauth2.sdk.id.ClientID;
import com.nimbusds.openid.connect.sdk.OIDCTokenResponseParser;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;
import com.nimbusds.openid.connect.sdk.op.OIDCProviderMetadata;
import com.nimbusds.openid.connect.sdk.token.OIDCTokens;
import com.nimbusds.openid.connect.sdk.validators.IDTokenValidator;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Form;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;


import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Map;

@Slf4j
public abstract class AccessTokenService {

    private final Client jerseyClient;

    protected static final String KEY_GRANT_TYPE = "grant_type";
    protected static final String VALUE_AUTHORIZATION_CODE = "authorization_code";
    protected static final String KEY_CONTENT_TYPE = "Content-Type";
    protected static final String KEY_CODE = "code";
    protected static final String KEY_CLIENT_ID = "client_id";
    protected static final String KEY_CLIENT_SECRET = "client_secret";
    protected static final String KEY_REDIRECT_URI = "redirect_uri";

    @Inject
    public AccessTokenService(Client jerseyClient) {
        this.jerseyClient = jerseyClient;
    }

    public TokenResponse getAccessToken(OAuthClientInfo decryptedClientInfo, String tokenEndpointUri, String authorizationCode) throws GeneralException, IOException, net.minidev.json.parser.ParseException {
        try {
            validateAuthenticationMethodType(decryptedClientInfo);
            MultivaluedMap<String, String> requestParameters = getTokenRequestParameters(authorizationCode, decryptedClientInfo);
            WebTarget webResource = jerseyClient.target(tokenEndpointUri);
            Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE);

            Map<String, String> headers = getHeaders(decryptedClientInfo);
            if(headers != null && !headers.isEmpty()) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    invocationBuilder = invocationBuilder.header(entry.getKey(), entry.getValue());
                }
            }

            Entity<Form> formEntity = Entity.form(requestParameters);
            String resultResponse = invocationBuilder.post(formEntity, String.class);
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

    public IDTokenClaimsSet validateSuccessTokenResponse(AccessTokenResponse accessTokenResponse, OIDCProviderMetadata providerMetadata,
                                                         OAuthClientInfo clientInfo) throws MalformedURLException, BadJOSEException, JOSEException {
        if(accessTokenResponse == null || accessTokenResponse.getTokens() == null) {
            throw new OIDAuthenticationException("Access token cannot be empty");
        }
        OIDCTokens oidcTokens = accessTokenResponse.getTokens().toOIDCTokens();
        if(oidcTokens == null || oidcTokens.getIDToken() == null) {
            throw new OIDAuthenticationException("ID Tokens cannot be empty");
        }
        JWT idTokens = oidcTokens.getIDToken();
        IDTokenValidator idTokenValidator;
        JWSAlgorithm clientSupportedSigningAlgorithm = clientInfo.getIdTokenSigningAlgorithm();
        ClientID clientID = new ClientID(clientInfo.getClientId());

        if(clientSupportedSigningAlgorithm == null) {
            idTokenValidator = new IDTokenValidator(providerMetadata.getIssuer(), clientID);
        }
        else {
            if(!clientSupportedSigningAlgorithm.getName().equalsIgnoreCase(idTokens.getHeader().getAlgorithm().getName())) {
                throw new OIDAuthenticationException(String.format("Token Algorithm %s does not match with client configured algorithm %s", idTokens.getHeader().getAlgorithm(), clientSupportedSigningAlgorithm));
            }
            idTokenValidator = new IDTokenValidator(providerMetadata.getIssuer(), clientID, clientSupportedSigningAlgorithm, providerMetadata.getJWKSetURI().toURL());
        }

        return idTokenValidator.validate(idTokens, null);
    }

    public void processErrorTokenResponse(TokenErrorResponse tokenErrorResponse) {
        if(tokenErrorResponse != null) {
            ErrorObject errObject = tokenErrorResponse.getErrorObject();
            String errorMessage = String.format("Token error response: Code: %s , Description: %s , HttpStatusCode: %s", errObject.getCode(), errObject.getDescription(), errObject.getHTTPStatusCode());
            throw new OIDAuthenticationException(errorMessage);
        }
    }

    /**
     * Validate the ClientAuthenticationMethodType
     * @param clientInfo ClientInfo details
     */
    protected abstract void validateAuthenticationMethodType(OAuthClientInfo clientInfo);

    /**
     * Get headers if required.
     * @param clientInfo ClientInfo details
     * @return returns Header Params
     */
    protected abstract Map<String, String> getHeaders(OAuthClientInfo clientInfo);

    /**
     * Build form parameters
     * @param authorizationCode Authorization code from Authorization Provider
     * @param clientInfo Client Info details
     * @return Token parameters
     */
    protected abstract MultivaluedMap<String, String> getTokenRequestParameters(String authorizationCode, OAuthClientInfo clientInfo);

}
