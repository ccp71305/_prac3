package com.inttra.mercury.auth.providers.inttra;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ContextSwitchRequest;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.TokenDao;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class TokenService {
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String INACTIVITY_TIMEOUT = "InactivityTimeout";
    public static final String FIXED_TIMEOUT = "FixedTimeout";
    public static final String ONE_TIME_USE = "OneTimeUse";
    public static final int RESOURCE_OWNER_GRANT_TOKEN_TTL = 1800;
    private static final String PASSWORD = "password";

    private final TokenDao tokenDao;

    @Inject
    public TokenService(TokenDao tokenDao) {
        this.tokenDao = tokenDao;
    }

    public Token generateToken(Client client, String grantType, String principalJSON, String scope) {
        Token token = Token.builder().clientId(client.getClientId()).grantType(grantType)
              .tokenExpiryType(client.getTokenExpiryType()).tokenTtl(client.getTokenTtl()).tokenType(TOKEN_TYPE_BEARER)
              .accessToken(generateRandomToken()).tokenGeneratedUtc(new Date())
              .tokenLastAccessUtc(new Date()).principalDetails(principalJSON)
              .scope(scope).build();
        Token savedToken = tokenDao.addToken(token);
        savedToken.setTokenType(TOKEN_TYPE_BEARER);
        return savedToken;
    }

    public Token generateToken(User user, String grantType, String principalJSON, String scope) {
        Token token = Token.builder().userId(user.getUserId()).grantType(grantType)
                .tokenExpiryType(INACTIVITY_TIMEOUT).tokenTtl(RESOURCE_OWNER_GRANT_TOKEN_TTL).tokenType(TOKEN_TYPE_BEARER)
                .accessToken(generateRandomToken()).tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date()).principalDetails(principalJSON)
                .scope(scope).build();
        Token savedToken = tokenDao.addToken(token);
        savedToken.setTokenType(TOKEN_TYPE_BEARER);
        return savedToken;
    }

    public Token generateToken(User user, String grantType) {
        Token token = Token.builder().userId(user.getUserId()).grantType(grantType)
                .tokenExpiryType(INACTIVITY_TIMEOUT).tokenTtl(RESOURCE_OWNER_GRANT_TOKEN_TTL).tokenType(TOKEN_TYPE_BEARER)
                .accessToken(generateRandomToken()).tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date()).build();
        Token savedToken = tokenDao.addToken(token);
        savedToken.setTokenType(TOKEN_TYPE_BEARER);
        return savedToken;
    }

    public Token generateOneTimeToken(User user, int tokenTTLSeconds) {
        Token token = Token.builder().userId(user.getUserId()).grantType(PASSWORD)
                .tokenExpiryType(ONE_TIME_USE).tokenTtl(tokenTTLSeconds).tokenType(TOKEN_TYPE_BEARER)
                .accessToken(generateRandomToken()).tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date()).build();
        Token savedToken = tokenDao.addToken(token);
        savedToken.setTokenType(TOKEN_TYPE_BEARER);
        return savedToken;
    }

    public Token validateToken(String authorization) {
        if (Strings.isNullOrEmpty(authorization)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        return getAndValidateToken(authorization.contains(TOKEN_TYPE_BEARER)?authorization.substring(7):authorization);
    }

    public Token setContextSwitch(String authorization, ContextSwitchRequest contextSwitchRequest) {
        Token token = tokenDao.getToken(authorization.contains(TOKEN_TYPE_BEARER)?authorization.substring(7):authorization);
        token.setSwitchCompanyId(contextSwitchRequest.getSwitchCompanyId());
        token.setSwitchLoginName(contextSwitchRequest.getSwitchLoginName());
        token.setContextSwitchType(contextSwitchRequest.getContextSwitchType().toString());
        token.setSwitchUserId(contextSwitchRequest.getSwitchUserId());
        return tokenDao.updateToken(token);
    }

    public Token restoreContextSwitch(String authorization) {
        Token token = tokenDao.getToken(authorization.contains(TOKEN_TYPE_BEARER)?authorization.substring(7):authorization);
        token.setSwitchCompanyId(null);
        token.setSwitchLoginName(null);
        token.setContextSwitchType(null);
        return tokenDao.updateToken(token);
    }

    public boolean invalidateToken(String authorization) {
        Token token = tokenDao.getToken(authorization.contains(TOKEN_TYPE_BEARER)?authorization.substring(7):authorization);
        token.setTokenTtl(0);
        tokenDao.updateToken(token);
        return true;
    }

    public boolean invalidateActiveOTTForUser(Integer userId) {
        return invalidateTokens(getActiveOneTimeTokensForUser(userId));
    }

    public void deleteTokens(String clientId) {
        tokenDao.delete(clientId);
    }

    private boolean invalidateTokens(List<Token> tokens) {
        tokens.forEach(token -> invalidateToken(token.getAccessToken()));
        return true;
    }

    public List<Token> getActiveOneTimeTokensForUser(Integer userId){
        return tokenDao.getActiveOneTimeTokensForUser(String.valueOf(userId));
    }

    private Token getAndValidateToken(String access_token) {
        Token token = tokenDao.getToken(access_token);
        if (null != token) {
            if (!token.isValid()) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
            token.setTokenLastAccessUtc(new Date());
            token.setTokenType(TOKEN_TYPE_BEARER);
            if (token.getTokenExpiryType().equals(INACTIVITY_TIMEOUT)) {
                tokenDao.updateToken(token);
            }
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        return token;
    }

    private String generateRandomToken() {
        return ( UUID.randomUUID().toString() );
    }

    public Token getToken(String authorization) {
        return tokenDao.getToken(authorization.contains(TOKEN_TYPE_BEARER) ? authorization.substring(7) :authorization);
    }
}
