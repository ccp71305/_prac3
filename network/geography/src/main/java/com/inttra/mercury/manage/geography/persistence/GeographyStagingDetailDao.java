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
import io.dropwizard.util.Strings;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.validation.constraints.NotNull;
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

    /**
     * Geography Staging Search -
     *  This search will use
     *      - GeographyType as the IndexHashKey
     *      - FileName Or ImportStatus as IndexRangeKey
     *      - if both fileName and importStatus as provided,
     *      It would use fileName as IndexRangeKey and FilterExpression to filter import status
     */
    private class GeographyStagingSearch {

        private int limit;
        private String exclusiveStartKey;

        private GeographyType geographyType;
        private String fileName;
        private GeographyImportStatus importStatus;

        private String indexName;
        private String queryExpression;
        private String filterExpression;
        private Map<String, AttributeValue> expressionAttributeValues;

        public GeographyStagingSearch(@NotNull GeographyType geographyType) {
            this.geographyType = geographyType;
            this.indexName = GSI_GEOGRAPHY_TYPE;
            build();
        }

        public GeographyStagingSearch withFileName(String fileName) {
            this.fileName = fileName;
            build();
            return this;
        }

        public GeographyStagingSearch withImportStatus(GeographyImportStatus importStatus) {
            this.importStatus = importStatus;
            build();
            return this;
        }

        public GeographyStagingSearch withLimit(int limit) {
            this.limit = limit;
            build();
            return this;
        }

        public GeographyStagingSearch withExclusiveStartKey(String exclusiveStartKey) {
            this.exclusiveStartKey = exclusiveStartKey;
            build();
            return this;
        }

        /**
         * Build Query Parameters
         */
        private void build() {
            // default settings
            expressionAttributeValues = new HashMap<>();
            this.indexName = GSI_GEOGRAPHY_TYPE;
            this.queryExpression = "geographyType = :hashKeyValue";
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(geographyType.name()));

            if (!Strings.isNullOrEmpty(fileName)) {
                this.indexName = GSI_GEOGRAPHY_TYPE_FILENAME;
                queryExpression = "geographyType = :hashKeyValue and fileName = :sortKeyValue";
                expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withS(fileName));

                /**
                 * if both fileName and import status are provided
                 * The Query will execute by GSI_GEOGRAPHY_TYPE_FILENAME and then
                 * apply filter on importStatus
                 */
                if(importStatus != null) {
                    filterExpression = "importStatus = :importStatus";
                    expressionAttributeValues.put(":importStatus", new AttributeValue().withS(importStatus.name()));
                }
            } else if (importStatus != null) {

                /**
                 * Scenario - where only importStatus is provided
                 */
                indexName = GSI_GEOGRAPHY_TYPE_STATUS;
                queryExpression = "geographyType = :hashKeyValue and importStatus = :sortKeyValue";
                expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withS(importStatus.name()));
            }
        }


        public Integer getTotalCount() {
            List<GeographyStagingDetail> indexedResults = query(indexName, expressionAttributeValues, queryExpression, filterExpression);
            return indexedResults.size();
        }

        public List<GeographyStagingDetail> getIndexedResults() {
            return query(indexName, expressionAttributeValues, queryExpression,
                    filterExpression, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT, limit, exclusiveStartKey);
        }

    }


    public GeographyStagingDetails getGeographyStagingDetails(GeographyType type, String fileName, GeographyImportStatus importStatus, int limit, String exclusiveStartKey) {
        GeographyStagingSearch search = new GeographyStagingSearch(type)
                .withFileName(fileName)
                .withImportStatus(importStatus)
                .withLimit(limit)
                .withExclusiveStartKey(exclusiveStartKey);

        List<GeographyStagingDetail> indexedResults = search.getIndexedResults();
        return  GeographyStagingDetails.builder()
                .totalCount(search.getTotalCount())
                .results(findAll(getIterable(indexedResults)))
                .resultsCount(indexedResults.size())
                .lastEvaluatedKey(indexedResults.isEmpty() ? "" : indexedResults.get(indexedResults.size() - 1).getHashKey())
                .build();
    }

    public Optional<GeographyStagingDetail> getGeographyStagingDetail(String stagingId) {
        return findOne(GeographyStagingDetail.builder().stagingId(stagingId).build());
    }

}
