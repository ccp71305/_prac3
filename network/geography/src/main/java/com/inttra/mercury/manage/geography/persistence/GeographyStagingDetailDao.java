package com.inttra.mercury.manage.geography.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.manage.geography.model.Constants.GSI_GEOGRAPHY_TYPE;
import static com.inttra.mercury.manage.geography.model.Constants.GSI_GEOGRAPHY_TYPE_FILENAME;
import static com.inttra.mercury.manage.geography.model.Constants.GSI_GEOGRAPHY_TYPE_STATUS;

@Slf4j
public class GeographyStagingDetailDao extends DynamoDBCrudRepository<GeographyStagingDetail, DynamoHashKey<String>> {

    @Inject
    public GeographyStagingDetailDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig,
                DynamoRepositoryConfig
                .builder()
                .domainType(GeographyStagingDetail.class)
                .build());
    }

    private Integer getTotalCount(GeographyType type, GeographyImportStatus importStatus) {
        return query(GSI_GEOGRAPHY_TYPE_STATUS, type.name(), importStatus.name(), "geographyType = :hashKeyValue and importStatus = :sortKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT).size();
    }

    private Integer getTotalCount(GeographyType type, String fileName) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        if (type.name() != null) {
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(type.name()));
        }

        if (fileName != null) {
            expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withS(fileName));
        }
        return query(GSI_GEOGRAPHY_TYPE_FILENAME, expressionAttributeValues,
                                                             "geographyType = :hashKeyValue and importFileLocation = :sortKeyValue",
                                                             DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT).size();
    }

    private Integer getTotalCount(GeographyType type) {
        return query(GSI_GEOGRAPHY_TYPE_STATUS, type.name(), null,
                     "geographyType = :hashKeyValue").size();
    }

    public GeographyStagingDetails getGeographyStagingDetails(GeographyType type,
                                                              GeographyImportStatus importStatus,
                                                              int limit,
                                                              String exclusiveStartKey) {
        List<GeographyStagingDetail> indexResultList = query(GSI_GEOGRAPHY_TYPE_STATUS, type.name(), importStatus.name(), "geographyType = :hashKeyValue and importStatus = :sortKeyValue", limit, exclusiveStartKey);
        return GeographyStagingDetails.builder()
                .totalCount(getTotalCount(type, importStatus))
                .results(findAll(getIterable(indexResultList)))
                .resultsCount(indexResultList.size())
                .lastEvaluatedKey(indexResultList.isEmpty() ? "" : indexResultList.get(indexResultList.size() - 1).getHashKey())
                .build();
    }


    public GeographyStagingDetails getGeographyStagingDetails(GeographyType type,
                                                              GeographyImportStatus importStatus) {
        List<GeographyStagingDetail> indexResultList = query(GSI_GEOGRAPHY_TYPE_STATUS, type.name(), importStatus.name(),
                                                             "geographyType = :hashKeyValue and importStatus = :sortKeyValue");
        return GeographyStagingDetails.builder()
                .totalCount(getTotalCount(type, importStatus))
                .results(findAll(getIterable(indexResultList)))
                .resultsCount(indexResultList.size())
                .lastEvaluatedKey(indexResultList.isEmpty() ? "" : indexResultList.get(indexResultList.size() - 1).getHashKey())
                .build();
    }

    public GeographyStagingDetails getGeographyStagingDetails(GeographyType type,
                                                              String fileName) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        if (type.name() != null) {
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(type.name()));
        }

        if (fileName != null) {
            expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withS(fileName));
        }
        List<GeographyStagingDetail> indexResultList = query(GSI_GEOGRAPHY_TYPE_FILENAME, expressionAttributeValues,
                                                             "geographyType = :hashKeyValue and importFileLocation = :sortKeyValue",
                                                             DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);

        return GeographyStagingDetails.builder()
                .totalCount(getTotalCount(type, fileName))
                .results(findAll(getIterable(indexResultList)))
                .resultsCount(indexResultList.size())
                .lastEvaluatedKey(indexResultList.isEmpty() ? "" : indexResultList.get(indexResultList.size() - 1).getHashKey())
                .build();
    }


    public Optional<GeographyStagingDetail> getGeographyStagingDetail(String stagingId) {
        return findOne(GeographyStagingDetail.builder().stagingId(stagingId).build());
    }

    public GeographyStagingDetails getGeographyStagingDetails(GeographyType type) {
        //GSI_GEOGRAPHY_TYPE,
        List<GeographyStagingDetail> indexResultList = query(GSI_GEOGRAPHY_TYPE_STATUS, type.name(), null,
                                                             "geographyType = :hashKeyValue");
        return GeographyStagingDetails.builder()
                .totalCount(getTotalCount(type))
                .results(findAll(getIterable(indexResultList)))
                .resultsCount(indexResultList.size())
                .lastEvaluatedKey(indexResultList.isEmpty() ? "" : indexResultList.get(indexResultList.size() - 1).getHashKey())
                .build();
    }
}
