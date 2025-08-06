package com.inttra.mercury.oceanschedules.persistence.portpair;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.oceanschedules.dynamodb.SchedulesProStaging;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
@Slf4j
public class SchedulesProStagingDao extends DynamoDBCrudRepository<SchedulesProStaging, DynamoHashKey<String>> {


    @Inject
    public SchedulesProStagingDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(SchedulesProStaging.class)
                        .build()
        );
    }


    public Set<String> getExistingAPICarrierScacCodes(Set<String> scacs) {
        Set<String> existingScacs = new HashSet<>();
        for (String scac : scacs) {
            SchedulesProStaging probe = new SchedulesProStaging();
            probe.setScac(scac);
            com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression<SchedulesProStaging> queryExpression =
                    new com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression<SchedulesProStaging>()
                            .withHashKeyValues(probe)
                            .withConsistentRead(false);
            List<SchedulesProStaging> result = dynamoDBMapper.query(SchedulesProStaging.class, queryExpression);
            if (!result.isEmpty()) {
                existingScacs.add(scac);
            }
        }
        log.info("Existing SCAC codes found in SchedulesProStaging: {}", existingScacs);
        return existingScacs;
    }

}
