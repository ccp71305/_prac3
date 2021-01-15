package com.inttra.mercury.registration.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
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

    public List<RegistrationDetail> getRegistrationDetailsForStatus(RegistrationStatus registrationStatus) {
        List<RegistrationDetail> resultList = query(Constants.REG_STATUS_INDEX_NAME, registrationStatus.name(),
                null, "status = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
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
}
