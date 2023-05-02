package com.inttra.mercury.bl.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.bl.config.BillOfLadingConfig;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class EblProviderDocumentDao extends DynamoDBCrudRepository<EblDocument, DynamoHashKey<String>> {

    private final ParameterStoreLookup parameterStoreLookup;

    @Inject
    public EblProviderDocumentDao(DynamoDBMapper dynamoDBMapper,
                                  DynamoDBMapperConfig dynamoDBMapperConfig,
                                  BillOfLadingConfig billOfLadingConfig,
                                  ParameterStoreLookup parameterStoreLookup) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoRepositoryConfig
                .builder()
                .domainType(EblDocument.class)
                .build()
        );
        this.parameterStoreLookup = parameterStoreLookup;
    }

    /**
     * Optimize RCU by excluding large document bytes
     */
    public List<EblDocument> getAllDocumentsSummery() {
        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                .withProjectionExpression("id, inttraCompanyId, inttraUserId, fromCompany, " +
                        "eblNumber, carrierScac, carrierCompanyId, shipperCompanyId, consigneeName, " +
                        "consigneeCompanyId, accessToken, viewPermissions, titleHolderName, documentId, " +
                        "documentType, portOfLoad, portOfDischarge, actionDateTime, documentDirection, " +
                        "currentStatus, status");
        return dynamoDBMapper.scan(EblDocument.class, scanExpression);
    }

    /**
     * Get document by ebl number and inttra company id and filter with only under possession status
     * GSI only return the currentStatus field for later update
     */
    public List<EblDocument> findUnderPossessionByEblNumberAndInttraCompanyId(String eblNumber, String documentOwnerCompanyId) {
        Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(eblNumber));
        expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withS(String.valueOf(documentOwnerCompanyId)));
        expressionAttributeValues.put(":currentStatus", new AttributeValue().withS(DocumentStatus.UNDER_POSSESSION.name()));
        return query(EblDocument.EBL_NUMBER_INTTRA_ID_INDEX, expressionAttributeValues,
                "eblNumber = :hashKeyValue and documentOwnerCompanyId = :sortKeyValue",
                 "currentStatus = :currentStatus", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
    }

}
