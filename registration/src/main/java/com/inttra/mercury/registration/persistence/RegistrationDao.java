package com.inttra.mercury.registration.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class RegistrationDao extends DynamoDBCrudRepository<RegistrationDetail, DynamoHashKey<String>> {

    @Inject
    public RegistrationDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig
                .builder()
                .domainType(RegistrationDetail.class)
                .build());
    }

    public List<RegistrationDetail> getRegistrationDetails(RegistrationStatus registrationStatus, int numberOfDaysOld, String assignedUserId) {

        String queryExpression = "";
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();

        if(registrationStatus != null) {
            addToQueryExpression(queryExpression, "status = :statusValue");
            expressionAttributeValues.put(":statusValue", new AttributeValue().withS(registrationStatus.name()));
        }

        if(numberOfDaysOld > 0) {
            addToQueryExpression(queryExpression, "submittedOn >= :submittedOn");
            expressionAttributeValues.put(":submittedOn", new AttributeValue().withS(getDateOlderThan(numberOfDaysOld).toString()));
        }

        if(!Strings.isNullOrEmpty(assignedUserId)) {
            addToQueryExpression(queryExpression, "assignedUserId >= :assignedUserIdValue");
            expressionAttributeValues.put(":assignedUserIdValue", new AttributeValue().withS(assignedUserId));
        }

        if(Strings.isNullOrEmpty(queryExpression)) {
            throw new RuntimeException("Query Expression cannot be empty");
        }

        List<RegistrationDetail> resultList = query(Constants.REG_MAIN_INDEX_NAME, expressionAttributeValues, queryExpression, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        if(resultList != null && !resultList.isEmpty()) {
            return getRegistrationDetailByIds(resultList.stream().map(RegistrationDetail::getRegistrationId).collect(Collectors.toSet()));
        }
        return Collections.emptyList();
    }

    public RegistrationDetail getRegistrationDetailByID(String registrationId) {
         List<RegistrationDetail> resultList = query(
                 registrationId, "registrationId = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
         if(resultList != null && !resultList.isEmpty()) {
             return resultList.get(0);
         }
         return null;
    }

    private List<RegistrationDetail> getRegistrationDetailByIds(Set<String> registrationIds) {
        if(registrationIds != null && !registrationIds.isEmpty()) {
            return registrationIds.stream()
                    .filter(Objects::nonNull)
                    .map(registrationId -> getRegistrationDetailByID(registrationId))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private OffsetDateTime getDateOlderThan(int numberOfDays) {
       return  OffsetDateTime.now(Clock.systemUTC()).minusDays(numberOfDays)
                .withHour(00)
                .withMinute(00)
                .withSecond(00);
    }

    private void addToQueryExpression(String queryExpression, String subQuery) {
        queryExpression = Strings.isNullOrEmpty(queryExpression) ? subQuery : queryExpression + " and " + subQuery;
    }

}
