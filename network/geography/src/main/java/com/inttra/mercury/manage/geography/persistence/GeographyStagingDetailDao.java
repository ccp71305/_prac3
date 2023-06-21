package com.inttra.mercury.manage.geography.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import io.dropwizard.util.Strings;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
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


    private Integer getTotalCount(GeographyType type, String fileName, GeographyImportStatus importStatus) {
        String globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE;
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

        List<GeographyStagingDetail> indexResultList = query(globalSecondaryIndexName, hashKey, sortKey, queryExpression);

        List<GeographyStagingDetail> results  = filterResultByImportStatus(indexResultList, importStatus);

        return results.size();
    }

    public GeographyStagingDetails getGeographyStagingDetails(GeographyType type, String fileName, GeographyImportStatus importStatus, int limit, String exclusiveStartKey) {
        String globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE;
        String hashKey = type.name();
        String sortKey = null;
        String queryExpression = "geographyType = :hashKeyValue";

        if (Strings.isNullOrEmpty(fileName)) {
            globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE_FILENAME;
            sortKey = fileName;
            queryExpression = queryExpression + " and importFileLocation = :sortKeyValue";
        } else if (importStatus != null) {
            globalSecondaryIndexName = GSI_GEOGRAPHY_TYPE_STATUS;
            sortKey = importStatus.name();
            queryExpression = queryExpression + " and importStatus = :sortKeyValue";
        }

        List<GeographyStagingDetail> indexResultList = query(globalSecondaryIndexName, hashKey, sortKey, queryExpression, limit, exclusiveStartKey);

        GeographyStagingDetails details =  GeographyStagingDetails.builder()
                .totalCount(getTotalCount(type, fileName, importStatus))
                .results(findAll(getIterable(indexResultList)))
                .resultsCount(indexResultList.size())
                .lastEvaluatedKey(indexResultList.isEmpty() ? "" : indexResultList.get(indexResultList.size() - 1).getHashKey())
                .build();

        if (fileName != null && !fileName.isEmpty() && importStatus != null) {
            List<GeographyStagingDetail> results = filterResultByImportStatus(details.getResults(), importStatus);
            details.setResults(results);
            details.setResultsCount(results.size());
        }

        return details;
    }

    private List<GeographyStagingDetail> filterResultByImportStatus(List<GeographyStagingDetail> result, GeographyImportStatus importStatus) {
        List<GeographyStagingDetail> finalResult = new ArrayList<>();
        for (GeographyStagingDetail geographyStagingDetail : result) {
            if (geographyStagingDetail.getImportStatus().equals(importStatus)) {
                finalResult.add(geographyStagingDetail);
            }
        }
        return finalResult;
    }

    public Optional<GeographyStagingDetail> getGeographyStagingDetail(String stagingId) {
        return findOne(GeographyStagingDetail.builder().stagingId(stagingId).build());
    }

}
