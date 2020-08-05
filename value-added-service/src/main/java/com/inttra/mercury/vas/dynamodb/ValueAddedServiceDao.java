package com.inttra.mercury.vas.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.vas.model.dynamodb.Audit;
import com.inttra.mercury.vas.model.dynamodb.DynamoDBValueAddedService;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Slf4j
public class ValueAddedServiceDao extends DynamoDBCrudRepository<DynamoDBValueAddedService, DynamoHashKey<String>> {
    private final static int DAYS_TO_EXPIRE = 400;

    @Inject
    public ValueAddedServiceDao(DynamoDBMapper dynamoDBMapper,
                                DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(DynamoDBValueAddedService.class)
                        .build()
        );
    }

    // find using hashkey
    public List<DynamoDBValueAddedService> findById(String id) {
        return query(id, "id = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    // Save
    public <T> void save(InttraPrincipal actor, String scacCode, T carrierResponse, ValueAddedServiceResponse inttraResponse) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            Audit audit = new Audit(actor);
            DynamoDBValueAddedService dynamoDBValueAddedService = new DynamoDBValueAddedService();
            dynamoDBValueAddedService.setHashKey(inttraResponse.getId());
            dynamoDBValueAddedService.setScacCode(scacCode);
            dynamoDBValueAddedService.setInttraResponse(inttraResponse);
            dynamoDBValueAddedService.setCarrierResponse(carrierResponse);
            dynamoDBValueAddedService.setAudit(audit);
            dynamoDBValueAddedService.setExpiresOn(calcExpiresOn(audit.getCreatedDateUtc()));
            this.save(dynamoDBValueAddedService);
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("VAS persistence took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    private Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(DAYS_TO_EXPIRE);
        return Date.from(expiresOn.toInstant());
    }

}

