package com.inttra.mercury.auth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.model.Token;

import java.util.List;

/**
 *
 */
public class TokenDao {

    @Inject
    private TokenMapper mapper;

    public Token addToken(Token token) {
        int id = mapper.insert(token);
        return mapper.getToken(token.getAccessToken());
    }

    public Token updateToken(Token token) {
        int id = mapper.update(token);
        return mapper.getToken(token.getAccessToken());
    }

    public Token getToken(String accessToken) {
        return mapper.getToken(accessToken);
    }

    public int delete(String clientId) {
        return mapper.delete(clientId);
    }

    public List<Token> getActiveOneTimeTokensForUser(Integer userId) {
        return mapper.getActiveOneTimeTokensForUser(userId);
    }
}
