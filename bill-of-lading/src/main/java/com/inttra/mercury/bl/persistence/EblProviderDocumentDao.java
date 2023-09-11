package com.inttra.mercury.bl.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.bl.model.DocumentDirection;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.bl.model.EblDocument.ACTION_DATE_TIME_FORMATTER;

@Slf4j
public class EblProviderDocumentDao extends DynamoDBCrudRepository<EblDocument, DynamoHashKey<String>> {

    @Inject
    public EblProviderDocumentDao(DynamoDBMapper dynamoDBMapper,
                                  DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoRepositoryConfig
                .builder()
                .domainType(EblDocument.class)
                .build()
        );
    }

    /**
     * Optimize RCU by excluding large document bytes
     */
    public List<EblDocument> getDocumentsSummery(int documentOwnerCompanyId, OffsetDateTime fromDate, OffsetDateTime toDate, DocumentDirection documentDirection, DocumentStatus currentStatus) {
        Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":documentOwnerCompanyId", new AttributeValue().withN(String.valueOf(documentOwnerCompanyId)));
        expressionAttributeValues.put(":fromDate", new AttributeValue().withS(fromDate.format(ACTION_DATE_TIME_FORMATTER)));
        expressionAttributeValues.put(":toDate", new AttributeValue().withS(toDate.format(ACTION_DATE_TIME_FORMATTER)));

        String filterExpression;
        if (currentStatus != null && documentDirection != null) {
            expressionAttributeValues.put(":currentStatus", new AttributeValue().withS(currentStatus.name()));
            expressionAttributeValues.put(":documentDirection", new AttributeValue().withS(documentDirection.name()));
            filterExpression = "currentStatus = :currentStatus and documentDirection = :documentDirection";
        } else if (documentDirection != null){
            expressionAttributeValues.put(":documentDirection", new AttributeValue().withS(documentDirection.name()));
            filterExpression = "documentDirection = :documentDirection";
        } else {
            filterExpression = null;
        }

        List<EblDocument> ids = query(EblDocument.INTTRA_ID_ACTION_DATE_INDEX, expressionAttributeValues,
                "documentOwnerCompanyId = :documentOwnerCompanyId and actionDateTime BETWEEN :fromDate and :toDate",
                filterExpression, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByIds(ids);
    }

    /**
     * Get document by ebl number and inttra company id and filter with only under possession status
     * GSI only return the currentStatus field for later update
     */
    public List<EblDocument> findUnderPossessionByEblNumberAndInttraCompanyId(String eblNumber, int documentOwnerCompanyId) {
        Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":eblNumber", new AttributeValue().withS(eblNumber));
        expressionAttributeValues.put(":documentOwnerCompanyId", new AttributeValue().withN(String.valueOf(documentOwnerCompanyId)));
        expressionAttributeValues.put(":currentStatus", new AttributeValue().withS(DocumentStatus.UNDER_POSSESSION.name()));
        return query(EblDocument.EBL_NUMBER_INTTRA_ID_INDEX, expressionAttributeValues,
                "eblNumber = :eblNumber and documentOwnerCompanyId = :documentOwnerCompanyId",
                 "currentStatus = :currentStatus", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
    }

    public List<EblDocument> findByEblNumber(String eblNumber) {
        Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":eblNumber", new AttributeValue().withS(eblNumber));
        List<EblDocument> ids = query(EblDocument.EBL_NUMBER_INTTRA_ID_INDEX, expressionAttributeValues,
                "eblNumber = :eblNumber",
                null, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByIds(ids);
    }

    public List<EblDocument> findByEblNumberAndInttraCompanyId(String eblNumber, int documentOwnerCompanyId) {
        Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":eblNumber", new AttributeValue().withS(eblNumber));
        expressionAttributeValues.put(":documentOwnerCompanyId", new AttributeValue().withN(String.valueOf(documentOwnerCompanyId)));
        List<EblDocument> ids = query(EblDocument.EBL_NUMBER_INTTRA_ID_INDEX, expressionAttributeValues,
                "eblNumber = :eblNumber and documentOwnerCompanyId = :documentOwnerCompanyId",
                null, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByIds(ids);
    }

    private List<EblDocument> findByIds(List<EblDocument> ids) {
        return ids.stream().map(id -> {
                DynamoDBQueryExpression<EblDocument> queryExpression = new DynamoDBQueryExpression<EblDocument>()
                        .withHashKeyValues(id)
                        .withLimit(1);
                List<EblDocument> ebl = dynamoDBMapper.query(EblDocument.class, queryExpression);
                ebl.get(0).setDocument(null);
                return ebl.get(0);
            })
            .collect(Collectors.toList());
    }

}
