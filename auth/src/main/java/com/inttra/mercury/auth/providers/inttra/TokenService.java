package com.inttra.mercury.auth.providers.inttra;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.SessionSwitchRequest;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.TokenDao;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.security.SecureRandom;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class TokenService {
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String INACTIVITY_TIMEOUT = "InactivityTimeout";
    public static final String FIXED_TIMEOUT = "FixedTimeout";
    public static final String ONE_TIME_USE = "OneTimeUse";
    public static final int RESOURCE_OWNER_GRANT_TOKEN_TTL = 1260;
    private static final String PASSWORD = "password";

    private final TokenDao tokenDao;
    protected static SecureRandom random = new SecureRandom();

    @Inject
    public TokenService(TokenDao tokenDao) {
        this.tokenDao = tokenDao;
    }

    public Token generateToken(Client client, String grantType, String userDetailsJSON) {
        Token token = Token.builder().clientId(client.getClientId()).grantType(grantType)
              .tokenExpiryType(client.getTokenExpiryType()).tokenTtl(client.getTokenTtl()).tokenType(TOKEN_TYPE_BEARER)
              .accessToken(generateRandomToken()).tokenGeneratedUtc(new Date())
              .tokenLastAccessUtc(new Date()).userDetails(userDetailsJSON).build();
        Token savedToken = tokenDao.addToken(token);
        savedToken.setTokenType(TOKEN_TYPE_BEARER);
        return savedToken;
    }

    public Token generateToken(User user, String grantType, String userDetailsJSON) {
        Token token = Token.builder().userId(user.getUserId()).grantType(grantType)
                .tokenExpiryType(INACTIVITY_TIMEOUT).tokenTtl(RESOURCE_OWNER_GRANT_TOKEN_TTL).tokenType(TOKEN_TYPE_BEARER)
                .accessToken(generateRandomToken()).tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date()).userDetails(userDetailsJSON).build();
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

        String access_token = authorization.contains(TOKEN_TYPE_BEARER)?authorization.substring(7):authorization;
        Token token = getToken(access_token);

        if (null == token) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else if (checkTTLExpiry(token)) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        return token;
    }

    public Token setSessionSwitch(String authorization, SessionSwitchRequest sessionSwitchRequest) {
        Token token = tokenDao.getToken(authorization.contains(TOKEN_TYPE_BEARER)?authorization.substring(7):authorization);
        token.setSessionCompanyId(sessionSwitchRequest.getSessionCompanyId());
        token.setSessionLoginName(sessionSwitchRequest.getSessionLoginName());
        token.setSessionSwitchType(sessionSwitchRequest.getSessionSwitchType().toString());
        return tokenDao.updateToken(token);
    }

    public Token restoreSessionSwitch(String authorization) {
        Token token = tokenDao.getToken(authorization.contains(TOKEN_TYPE_BEARER)?authorization.substring(7):authorization);
        token.setSessionCompanyId(null);
        token.setSessionLoginName(null);
        token.setSessionSwitchType(null);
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

    private List<Token> getActiveOneTimeTokensForUser(Integer userId){
        return tokenDao.getActiveOneTimeTokensForUser(userId);
    }

    private Token getToken(String access_token) {
        Token token = tokenDao.getToken(access_token);

        if (null != token) {
            token.setTokenLastAccessUtc(new Date());
            token.setTokenType(TOKEN_TYPE_BEARER);
            tokenDao.updateToken(token);
        }

        return token;
    }

    private boolean checkTTLExpiry(Token token) {
        if (token.getTokenExpiryType().equals(INACTIVITY_TIMEOUT)) {
            return new Date().after(addSeconds(token.getTokenLastAccessUtc(), token.getTokenTtl()));
        } else if (token.getTokenExpiryType().equals(FIXED_TIMEOUT) || token.getTokenExpiryType().equals(ONE_TIME_USE)) {
            return new Date().after(addSeconds(token.getTokenGeneratedUtc(), token.getTokenTtl()));
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private static Date addSeconds(Date date, Integer seconds) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.SECOND, seconds);
        return cal.getTime();
    }

    private String generateRandomToken() {
        return ( UUID.randomUUID().toString() );
    }
}
