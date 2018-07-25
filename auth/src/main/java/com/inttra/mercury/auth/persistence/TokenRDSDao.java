package com.inttra.mercury.auth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;

import java.util.List;

/**
 *
 */
public class TokenRDSDao implements TokenDao {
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

    public List<Token> getActiveOneTimeTokensForUser(String userId) {
        //TODO: Bug???
        return mapper.getActiveOneTimeTokensForUser(Integer.parseInt(userId));
    }
}
