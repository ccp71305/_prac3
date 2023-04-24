package com.inttra.mercury.bl.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.google.inject.Inject;
import com.inttra.mercury.bl.config.BillOfLadingConfig;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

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

    public List<EblDocument> getAllDocumentsSummery() {
        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                .withProjectionExpression("id, inttraCompanyId, inttraUserId, fromCompany, " +
                        "eblNumber, carrierScac, carrierCompanyId, shipperCompanyId, consigneeName, " +
                        "consigneeCompanyId, accessToken, viewPermissions, titleHolderName, documentId, " +
                        "documentType, portOfLoad, portOfDischarge, actionDateTime, documentDirection, " +
                        "currentStatus, status");
        return dynamoDBMapper.scan(EblDocument.class, scanExpression);
    }

}
