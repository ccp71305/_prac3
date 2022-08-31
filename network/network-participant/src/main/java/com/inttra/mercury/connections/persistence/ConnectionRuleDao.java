package com.inttra.mercury.connections.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class ConnectionRuleDao extends DynamoDBCrudRepository<ConnectionRule, DynamoHashKey<String>> {

    @Inject
    public ConnectionRuleDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(ConnectionRule.class)
                .build());
    }

    public List<ConnectionRule> find(int networkParticipantId, String ruleName, Boolean status) {
        Map<String, AttributeValue> attributeValueMap = new HashMap<>();
        attributeValueMap.put(":networkParticipantId", new AttributeValue().withN(String.valueOf(networkParticipantId)));
        List<ConnectionRule> connectionRules = query(ConnectionRule.NETWORK_PARTICIPANT_ID_INDEX, attributeValueMap,
                "networkParticipantId= :networkParticipantId", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);

        if(!Strings.isNullOrEmpty(ruleName)) {
            connectionRules = connectionRules.stream()
                    .filter(connectionRule -> ruleName.equalsIgnoreCase(connectionRule.getRuleName()))
                    .collect(Collectors.toList());
        }

        if(status != null) {
            connectionRules = connectionRules.stream().filter(connectionRule -> connectionRule.isActive() == status.booleanValue())
                    .collect(Collectors.toList());
        }

        return getConnectionRules(connectionRules);
    }

    private List<ConnectionRule> getConnectionRules(List<ConnectionRule> indexedResultList) {
        return indexedResultList == null || indexedResultList.isEmpty() ? Collections.emptyList() :
                findByRuleIds(indexedResultList.stream().map(ConnectionRule::getRuleId).collect(Collectors.toSet()));
    }

    public List<ConnectionRule> findByRuleIds(Set<String> rules) {
        return rules == null || rules.isEmpty() ? Collections.emptyList() :
                rules.stream()
                        .map(this::findByRuleId)
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .collect(Collectors.toList());
    }

    public Optional<ConnectionRule> findByRuleId(String ruleId) {
        return findOne(ConnectionRule.builder().ruleId(ruleId).build());
    }
}
