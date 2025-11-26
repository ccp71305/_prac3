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

    /**
     * Retrieves active one-time tokens for a user by querying the GSI index.
     * Since the GSI uses KEYS_ONLY projection, this method performs a two-step process:
     * 1. Query the GSI to get hashKeys (partition keys) for the user's tokens
     * 2. Query the main table for each hashKey to get the full token data
     *
     * @param principalId the principal ID (userId or clientId)
     * @return list of tokens for the principal, empty list if none found
     */
    public List<Token> getActiveOneTimeTokensForUser(String principalId) {
        final QuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(TokenWrapper.TOKEN_PRINCIPAL_ID)
            .partitionKeyValue(CloudAttributeValue.ofString(principalId))
            .build();
        
        final List<TokenWrapper> tokenWrappers = repository.query(querySpec);
        
        // GSI has KEYS_ONLY projection, so we need to query the main table with hashKey
        // to get the full token data
        return tokenWrappers.stream()
            .map(TokenWrapper::getHashKey)
            .filter(hashKey -> hashKey != null)
            .map(this::getToken)
            .filter(token -> token != null)
            .collect(Collectors.toList());
    }
}
