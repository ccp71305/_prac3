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
import com.inttra.mercury.vas.model.dynamodb.DynamoDBRouting;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Slf4j
public class RoutingDao extends DynamoDBCrudRepository<DynamoDBRouting, DynamoHashKey<String>> {

    private final static int DAYS_TO_EXPIRE = 400;

    @Inject
    public RoutingDao(DynamoDBMapper dynamoDBMapper,
                      DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(DynamoDBRouting.class)
                        .build()
        );
    }

    public List<DynamoDBRouting> findById(String id) {
        return query(id, "id = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    public <T> void save(InttraPrincipal actor, String scacCode, T carrierResponse, RoutingsResponse inttraResponse) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            Audit audit = new Audit(actor);
            DynamoDBRouting routing = new DynamoDBRouting();
            routing.setHashKey(inttraResponse.getId());
            routing.setScacCode(scacCode);
            routing.setInttraResponse(inttraResponse);
            routing.setCarrierResponse(carrierResponse);
            routing.setAudit(audit);
            routing.setExpiresOn(calcExpiresOn(audit.getCreatedDateUtc()));
            this.save(routing);
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("Contract persistence took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    private Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(DAYS_TO_EXPIRE);
        return Date.from(expiresOn.toInstant());
    }
}
