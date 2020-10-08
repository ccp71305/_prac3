package com.inttra.mercury.shippinginstruction.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraftDetail;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraftRequest;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.model.dynamodb.DynamoDBSIDraft;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class SIDraftDao extends DynamoDBCrudRepository<DynamoDBSIDraft, DynamoHashKey<String>> {
    private final static int DAYS_TO_EXPIRE = 400;

    @Inject
    public SIDraftDao(DynamoDBMapper dynamoDBMapper,
                      DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(DynamoDBSIDraft.class)
                        .build()
        );
    }

    // find using hashkey
    public List<DynamoDBSIDraft> findById(String id) {
        return query(id, "id = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    // Save
    public <T> SIDraftResponse save(String guid, SIDraftRequest siDraftRequest) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            DynamoDBSIDraft dynamoDBSIDraft = new DynamoDBSIDraft();
            dynamoDBSIDraft.setHashKey(guid);
            dynamoDBSIDraft.setSiDraft(siDraftRequest);
            DynamoDBSIDraft savedDraft = this.save(dynamoDBSIDraft);
            SIDraftResponse response = new SIDraftResponse();
            response.setSiDraftID(savedDraft.getHashKey());
            response.setSiDraft((SIDraftRequest)savedDraft.getSiDraft());
            return response;
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("SIDraft persistence took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    public <T> SIDraftResponse getSIDraftByID(String siDraftID){
        SIDraftResponse response = new SIDraftResponse();
        List<DynamoDBSIDraft> siDraftRecords = this.findById(siDraftID);
        if(siDraftRecords.size()>0){
            response.setSiDraftID(siDraftRecords.get(0).getHashKey());
            response.setSiDraft((SIDraftRequest)siDraftRecords.get(0).getSiDraft());
        }
        return response;
    }
}

