package com.inttra.mercury.auth.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 */
public class TokenDao extends DynamoDBCrudRepository<TokenWrapper, DynamoHashKey<String>> {
    
    @Inject
    public TokenDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(TokenWrapper.class)
                        .build()
        );
    }

    public Token addToken(Token token) {
        TokenWrapper tokenWrapper = new TokenWrapper(token);
        save(tokenWrapper);
        return token;
    }

    public Token updateToken(Token token) {
        addToken(token);
        return token;
    }

    public Token getToken(String accessToken) {
        TokenWrapper wrapper = new TokenWrapper();
        wrapper.setHashKey(accessToken);
        return findOne(wrapper).map(x -> x.getToken()).orElse(null);
    }

    public int delete(String clientId) {
        //no op not used. 
        throw new UnsupportedOperationException();
    }

    public List<Token> getActiveOneTimeTokensForUser(String principalId) {
        List<TokenWrapper> tokenWrappers = query(TokenWrapper.TOKEN_PRINCIPAL_ID, principalId, null,"principalId = :hashKeyValue");
        return tokenWrappers
                .stream()
                .map(s -> findOne(s).map(x -> x.getToken()).orElse(null))
                .collect(Collectors.toList());
    }
}
