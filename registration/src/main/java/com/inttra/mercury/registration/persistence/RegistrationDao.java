package com.inttra.mercury.registration.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.ProjectionType;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.services.Utils;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class RegistrationDao extends DynamoDBCrudRepository<RegistrationDetail, DynamoHashKey<String>> {

    private static final int SCAN_LIMT = 1000;
    private String exportProjections;
    private String dashboardProjections;

    @Inject
    public RegistrationDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(RegistrationDetail.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .build());

        this.exportProjections = Utils.getProjectionString(ProjectionType.EXPORT);
        this.dashboardProjections = Utils.getProjectionString(ProjectionType.DASHBOARD);
        log.info("Registrations Export projections: " + this.exportProjections);
    }

    public List<RegistrationDetail> getIndexedRegistrationDetails(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        String queryExpression = "registrationStatus = :statusValue and submittedOn >= :submittedOn";
        String filterExpression = null;
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":statusValue", new AttributeValue().withS(registrationStatus.name()));
        expressionAttributeValues.put(":submittedOn", new AttributeValue().withS(getDateOlderThan(numberOfDaysOld).toString()));


        List<RegistrationDetail> resultList = query(Constants.REG_STATUS_SUBMITTED_ON_INDEX_NAME, expressionAttributeValues, queryExpression, filterExpression, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return resultList != null ? resultList: Collections.emptyList();
    }

    public RegistrationDetail getRegistrationDetailByID(String registrationId) {
         List<RegistrationDetail> resultList = query(
                 registrationId, "registrationId = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
         if(resultList != null && !resultList.isEmpty()) {
             return resultList.get(0);
         }
         return null;
    }

    private OffsetDateTime getDateOlderThan(int numberOfDays) {
       return  OffsetDateTime.now(Clock.systemUTC()).minusDays(numberOfDays)
                .withHour(00)
                .withMinute(00)
                .withSecond(00);
    }


    public List<RegistrationDetail> findAll(List<RegistrationDetail> registrationDetailKeys) {
       return findAll(getIterable(registrationDetailKeys));
    }

    private  Iterable<DynamoHashKey<String>> getIterable(List<RegistrationDetail> registrationDetailKeys) {
        List<DynamoHashKey<String>> hashKeyList = registrationDetailKeys.stream()
                .map(key -> (DynamoHashKey<String>) key).collect(Collectors.toList());
        return new Iterable<DynamoHashKey<String>>() {
            @Override
            public Iterator<DynamoHashKey<String>> iterator() {
                return hashKeyList.iterator();
            }
        };
    }

    public List<RegistrationDetail> export() {
        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                .withLimit(SCAN_LIMT)
                .withConsistentRead(false)
                .withProjectionExpression(exportProjections);
        return dynamoDBMapper.scan(domainType, scanExpression);
    }
}
