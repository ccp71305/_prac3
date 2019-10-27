package com.inttra.mercury.auth.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;

public class SamlMessageDetailDao extends DynamoDBCrudRepository<SamlMessageDetail, DynamoHashKey<String>> {

    private static final int SAML_MESSAGE_DETAIL_TTL_IN_SEC = 10 * 60;
    private static final String UNDERSCORE = "_";
    @Inject
    public SamlMessageDetailDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(SamlMessageDetail.class)
                .build());
    }

    public void saveSamlMessage(String messageId, String messageType, Map<String, String> elements) {
        if (messageId.startsWith(UNDERSCORE)) {
            messageId.replace(UNDERSCORE, "");
        }
        SamlMessageDetail samlMessageDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .messageType(messageType)
                .details(elements)
                .ttlInEpochSeconds(getTTLTimeInEpochSeconds(new Date().toInstant().plusSeconds(SAML_MESSAGE_DETAIL_TTL_IN_SEC)))
                .build();
        save(samlMessageDetail);
    }

    /**
     * Saml Message id is used as Hashkey and as by standards
     * Saml messageid starts with "_". hence mechanism to remove it.
     * @param messageId String messageId
     * @return
     */
    public SamlMessageDetail getSamlMessageDetail(String messageId) {
        String hashKey = messageId;
        if (hashKey.startsWith(UNDERSCORE)) {
            hashKey.replace(UNDERSCORE, "");
        }
        return findOne(SamlMessageDetail.builder().hashKey(messageId).build()).orElse(null);
    }

    private Long getTTLTimeInEpochSeconds(Instant dateTimeInstant) {
        return ZonedDateTime.ofInstant(dateTimeInstant, ZoneOffset.UTC).toEpochSecond();
    }
}
