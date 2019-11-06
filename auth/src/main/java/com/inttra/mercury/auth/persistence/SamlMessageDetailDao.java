package com.inttra.mercury.auth.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class SamlMessageDetailDao extends DynamoDBCrudRepository<SamlMessageDetail, DynamoHashKey<String>> {

    private static final int SAML_MESSAGE_DETAIL_TTL_IN_SEC = 60 * 60;
    private static final String UNDERSCORE = "_";
    @Inject
    public SamlMessageDetailDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(SamlMessageDetail.class)
                .build());
    }

    public SamlMessageDetail saveSamlMessage(String messageId, String entityId, String messageType, Map<String, String> elements) {
        SamlMessageDetail samlMessageDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(elements)
                .ttlInEpochSeconds(getTTLTimeInEpochSeconds(new Date().toInstant().plusSeconds(SAML_MESSAGE_DETAIL_TTL_IN_SEC)))
                .build();
        return save(samlMessageDetail);
    }

    /**
     * Get Saml message detail for given messageId and EntityId
     * @param messageId MessageId
     * @param entityId Recipient's entityId
     * @return SamlMessageDetail
     */
    public SamlMessageDetail getSamlMessageDetail(String messageId, String entityId) {
        List<SamlMessageDetail> resultList = query(messageId, "hashKey = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
        if (resultList != null) {
            return resultList.stream()
                    .filter(samlMessageDetail -> entityId.equalsIgnoreCase(samlMessageDetail.getEntityId()))
                    .findFirst().orElse(null);
        }
        return null;
    }

    /**
     * Get all the saml message details for messageid
     * @param messageId messageId
     * @return List<SamlMessageDetail>
     */
    public List<SamlMessageDetail> getAllSamlMessageDetailForMessageId(String messageId) {
        List<SamlMessageDetail> resultList = query(messageId, "hashKey = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
        return resultList == null ? Collections.emptyList() : resultList;
    }

    private Long getTTLTimeInEpochSeconds(Instant dateTimeInstant) {
        return ZonedDateTime.ofInstant(dateTimeInstant, ZoneOffset.UTC).toEpochSecond();
    }
}
