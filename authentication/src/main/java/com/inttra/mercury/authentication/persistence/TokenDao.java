package com.inttra.mercury.authentication.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.authentication.model.Token;
import com.inttra.mercury.authentication.persistence.mapper.aurora.TokenMapper;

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
}
