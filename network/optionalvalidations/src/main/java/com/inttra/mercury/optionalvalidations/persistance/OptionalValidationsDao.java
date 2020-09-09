package com.inttra.mercury.optionalvalidations.persistance;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;

import java.util.List;
import java.util.stream.Collectors;

public class OptionalValidationsDao extends DynamoDBCrudRepository<OptionalValidation, DynamoHashKey<String>> {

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
        List<OptionalValidation> optionalVallidations = query(OptionalValidation.getIndexName(),
                new AttributeValue().withS(moduleType.name()), new AttributeValue().withN(String.valueOf(companyId)),
                "moduleType = :hashKeyValue and inttraCompanyId = :sortKeyValue");

        if(includeInActive) {
            return optionalVallidations
                    .stream()
                    .map(s -> findOne(s).orElse(null))
                    .collect(Collectors.toList());
        }
        List <OptionalValidation> optionalValidations = optionalVallidations
                .stream()
                .map(s -> findOne(s).orElse(null))
                .filter(s -> s != null && s.getActiveFlag()) // get only Active Subscriptions.
                .collect(Collectors.toList());
        // default validationType to error if null or blank
        optionalValidations.forEach(s -> {
                if (s.getValidationType() == null || s.getValidationType().isEmpty()) {
                    s.setValidationType(OptionalValidation.OPTIONAL_VALIDATION_DEFAULT_VALIDATION_TYPE);
                }
        });
        return optionalValidations;
    }
}
