package com.inttra.mercury.auth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DAO for Token operations using cloud-sdk DatabaseRepository.
 *
 */
@Slf4j
public class TokenDao {
    
    private final DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> repository;

    @Inject
    public TokenDao(DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> repository) {
        this.repository = repository;
    }

    public Token addToken(Token token) {
        final TokenWrapper tokenWrapper = new TokenWrapper(token);
        repository.save(tokenWrapper);
        return token;
    }

    public Token updateToken(Token token) {
        final TokenWrapper tokenWrapper = new TokenWrapper(token);
        repository.update(tokenWrapper);
        return token;
    }

    public Token getToken(String accessToken) {
        final QuerySpec querySpec = DefaultQuerySpec.builder()
            .partitionKeyValue(CloudAttributeValue.ofString(accessToken))
            .consistentRead(true)
            .build();
        
        final List<TokenWrapper> results = repository.query(querySpec);
        return results != null && !results.isEmpty() 
            ? results.get(0).getToken() 
            : null;
    }

    public int delete(String clientId) {
        //no op not used. 
        throw new UnsupportedOperationException();
    }

    public List<Token> getActiveOneTimeTokensForUser(String principalId) {
        final QuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(TokenWrapper.TOKEN_PRINCIPAL_ID)
            .partitionKeyValue(CloudAttributeValue.ofString(principalId))
            .build();
        
        final List<TokenWrapper> tokenWrappers = repository.query(querySpec);
        return tokenWrappers.stream()
            .map(TokenWrapper::getToken)
            .collect(Collectors.toList());
    }
}
