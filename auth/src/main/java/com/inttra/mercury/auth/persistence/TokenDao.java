package com.inttra.mercury.auth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.model.Token;

import java.util.List;

/**
 *
 */
public interface TokenDao {
    Token addToken(Token token);

    Token updateToken(Token token);

    Token getToken(String accessToken);

    int delete(String clientId);

    List<Token> getActiveOneTimeTokensForUser(String principalId);
}
