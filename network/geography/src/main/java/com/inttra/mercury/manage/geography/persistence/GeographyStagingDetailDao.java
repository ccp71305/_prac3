package com.inttra.mercury.manage.geography.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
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

import static com.inttra.mercury.manage.geography.model.Constants.GSI_GEOGRAPHY_COUNTRY_ID_ACTION;
import static com.inttra.mercury.manage.geography.model.Constants.GSI_GEOGRAPHY_LOCATION_ID_ACTION;
import static com.inttra.mercury.manage.geography.model.Constants.GSI_GEOGRAPHY_SUBDIVISION_ID_ACTION;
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

    private Integer getTotalCountryCount(GeographyActionType geographyActionType, Integer countryId) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        if (geographyActionType.name() != null) {
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(geographyActionType.name()));
        }

        if (countryId != null) {
            expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withN(String.valueOf(countryId)));
        }
        return query(GSI_GEOGRAPHY_COUNTRY_ID_ACTION, expressionAttributeValues,
                     "geographyActionType = :hashKeyValue and countryId = :sortKeyValue",
                     DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT).size();
    }

    private Integer getTotalSubdivisionCount(GeographyActionType geographyActionType, Integer subdivisionId) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        if (geographyActionType.name() != null) {
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(geographyActionType.name()));
        }

        if (subdivisionId != null) {
            expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withN(String.valueOf(subdivisionId)));
        }
        return query(GSI_GEOGRAPHY_SUBDIVISION_ID_ACTION, expressionAttributeValues,
                     "geographyActionType = :hashKeyValue and subdivisionId = :sortKeyValue",
                     DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT).size();
    }

    private Integer getTotalLocationCount(GeographyActionType geographyActionType, Integer locationId) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        if (geographyActionType.name() != null) {
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(geographyActionType.name()));
        }

        if (locationId != null) {
            expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withN(String.valueOf(locationId)));
        }
        return query(GSI_GEOGRAPHY_LOCATION_ID_ACTION, expressionAttributeValues,
                     "geographyActionType = :hashKeyValue and locationId = :sortKeyValue",
                     DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT).size();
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


    public GeographyStagingDetails getGeographyCountryStagingDetails(GeographyActionType geographyActionType,
                                                              Integer countryId) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        if (geographyActionType.name() != null) {
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(geographyActionType.name()));
        }

        if (countryId != null) {
            expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withN(String.valueOf(countryId)));
        }
        List<GeographyStagingDetail> indexResultList = query(GSI_GEOGRAPHY_COUNTRY_ID_ACTION, expressionAttributeValues,
                                                             "geographyActionType = :hashKeyValue and countryId = :sortKeyValue",
                                                             DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);

        return GeographyStagingDetails.builder()
                .totalCount(getTotalCountryCount(geographyActionType, countryId))
                .results(findAll(getIterable(indexResultList)))
                .resultsCount(indexResultList.size())
                .lastEvaluatedKey(indexResultList.isEmpty() ? "" : indexResultList.get(indexResultList.size() - 1).getHashKey())
                .build();
    }

    public GeographyStagingDetails getGeographySubdivisionStagingDetails(GeographyActionType geographyActionType,
                                                                     Integer subdivisionId) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        if (geographyActionType.name() != null) {
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(geographyActionType.name()));
        }

        if (subdivisionId != null) {
            expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withN(String.valueOf(subdivisionId)));
        }
        List<GeographyStagingDetail> indexResultList = query(GSI_GEOGRAPHY_SUBDIVISION_ID_ACTION, expressionAttributeValues,
                                                             "geographyActionType = :hashKeyValue and subdivisionId = :sortKeyValue",
                                                             DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);

        return GeographyStagingDetails.builder()
                .totalCount(getTotalSubdivisionCount(geographyActionType, subdivisionId))
                .results(findAll(getIterable(indexResultList)))
                .resultsCount(indexResultList.size())
                .lastEvaluatedKey(indexResultList.isEmpty() ? "" : indexResultList.get(indexResultList.size() - 1).getHashKey())
                .build();
    }

    public GeographyStagingDetails getGeographyLocationStagingDetails(GeographyActionType geographyActionType,
                                                                     Integer locationId) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        if (geographyActionType.name() != null) {
            expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(geographyActionType.name()));
        }

        if (locationId != null) {
            expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withN(String.valueOf(locationId)));
        }
        List<GeographyStagingDetail> indexResultList = query(GSI_GEOGRAPHY_LOCATION_ID_ACTION, expressionAttributeValues,
                                                             "geographyActionType = :hashKeyValue and locationId = :sortKeyValue",
                                                             DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);

        return GeographyStagingDetails.builder()
                .totalCount(getTotalLocationCount(geographyActionType, locationId))
                .results(findAll(getIterable(indexResultList)))
                .resultsCount(indexResultList.size())
                .lastEvaluatedKey(indexResultList.isEmpty() ? "" : indexResultList.get(indexResultList.size() - 1).getHashKey())
                .build();
    }


    public Optional<GeographyStagingDetail> getGeographyStagingDetail(String stagingId) {
        return findOne(GeographyStagingDetail.builder().stagingId(stagingId).build());
    }

}
