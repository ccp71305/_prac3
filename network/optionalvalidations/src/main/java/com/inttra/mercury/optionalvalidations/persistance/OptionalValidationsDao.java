package com.inttra.mercury.optionalvalidations.persistance;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class OptionalValidationsDao extends DynamoDBCrudRepository<OptionalValidation, DynamoHashKey<String>> {

    private static final int DEFAULT_BATCH_SIZE = 25;

    @Inject
    public OptionalValidationsDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(OptionalValidation.class)
                        .build());
    }


    public List<OptionalValidation> findByModuleAndCompanyId(ModuleType moduleType, int companyId, boolean includeInActive) {
        List<OptionalValidation> optionalValidationsKeys = query(OptionalValidation.getIndexName(),
                new AttributeValue().withS(moduleType.name()), new AttributeValue().withN(String.valueOf(companyId)),
                "moduleType = :hashKeyValue and inttraCompanyId = :sortKeyValue");


        List<OptionalValidation> optionalValidationRecords = new ArrayList<>();

        for (List<OptionalValidation> batchedKeys : Lists.partition(optionalValidationsKeys, DEFAULT_BATCH_SIZE)) {
            optionalValidationRecords.addAll(findAll(batchedKeys.stream().collect(Collectors.toList())));
        }

        if(!includeInActive) {
            return optionalValidationRecords.stream()
                    .filter(Objects::nonNull)
                    .filter(optionalValidation -> optionalValidation.getActiveFlag())
                    .collect(Collectors.toList());
        }

        return optionalValidationRecords;
    }
}
