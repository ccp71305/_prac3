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
import java.util.stream.Collectors;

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

    private Integer getTotalCount(GeographyType type, String fileName, GeographyImportStatus importStatus) {
        String globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE_STATUS;
        String hashKey = type.name();
        String sortKey = null;
        String queryExpression = "geographyType = :hashKeyValue";

        if (fileName != null && !fileName.isEmpty()) {
            globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE_FILENAME;
            sortKey = fileName;
            queryExpression = queryExpression + " and importFileLocation = :sortKeyValue";
        } else if (importStatus != null) {
            globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE_STATUS;
            sortKey = importStatus.name();
            queryExpression = queryExpression + " and importStatus = :sortKeyValue";
        }

        return query(globalSecondaryIndexName, hashKey, sortKey, queryExpression).size();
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

    public GeographyStagingDetails getGeographyStagingDetails(GeographyType type, String fileName, GeographyImportStatus importStatus, int limit, String exclusiveStartKey) {
        String globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE_STATUS;
        String hashKey = type.name();
        String sortKey = null;
        String queryExpression = "geographyType = :hashKeyValue";

        if (fileName != null && !fileName.isEmpty()) {
            globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE_FILENAME;
            sortKey = fileName;
            queryExpression = queryExpression + " and importFileLocation = :sortKeyValue";
        } else if (importStatus != null) {
            globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE_STATUS;
            sortKey = importStatus.name();
            queryExpression = queryExpression + " and importStatus = :sortKeyValue";
        }

        List<GeographyStagingDetail> indexResultList = query(globalSecondaryIndexName, hashKey, sortKey, queryExpression, limit, exclusiveStartKey);
        return GeographyStagingDetails.builder()
                .totalCount(getTotalCount(type, fileName, importStatus))
                .results(findAll(getIterable(indexResultList)))
                .resultsCount(indexResultList.size())
                .lastEvaluatedKey(indexResultList.isEmpty() ? "" : indexResultList.get(indexResultList.size() - 1).getHashKey())
                .build();
    }
}
