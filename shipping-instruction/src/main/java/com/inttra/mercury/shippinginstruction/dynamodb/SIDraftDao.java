package com.inttra.mercury.shippinginstruction.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.model.dynamodb.DynamoDBSIDraft;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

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
    public Optional<DynamoDBSIDraft> findById(String id) {
        return findOne(DynamoDBSIDraft.builder().hashKey(id).build());
    }

    // Save
    public <T> SIDraftResponse save(String guid, SIDraft siDraft) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            DynamoDBSIDraft dynamoDBSIDraft = new DynamoDBSIDraft();
            dynamoDBSIDraft.setHashKey(guid);
            dynamoDBSIDraft.setSiDraft(siDraft);
            return mapResponse(this.save(dynamoDBSIDraft));
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("SIDraft persistence took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    public <T> SIDraftResponse getSIDraftByID(String siDraftID){
        return mapResponse(this.findById(siDraftID).orElse(null));
    }

    public <T> SIDraftResponse getSIDraftByDraftID(String draftID){
        List<DynamoDBSIDraft> drafts = this.query(DynamoDBSIDraft.DRAFT_ORACLE_DRAFT_ID_INDEX, new AttributeValue().withS(draftID), null, "draftID = :hashKeyValue");
        if (!drafts.isEmpty()) {
            Optional<DynamoDBSIDraft> draft = this.findById(drafts.get(0).getHashKey());
            if (draft.isPresent()) {
                return mapResponse(draft.get());
            }
        }
        return mapResponse(null);
    }

    // Save
    public <T> SIDraftResponse updateSIID(String siDraftID, String siID) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            DynamoDBSIDraft siDraftRecord = this.findById(siDraftID).orElse(null);
            if(siDraftRecord != null) {
                siDraftRecord.setSiID(siID);
            }
            return mapResponse(save(siDraftRecord, DynamoDBMapperConfig.SaveBehavior.UPDATE));
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("SIDraft update took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    public <T> SIDraftResponse updateDraftID(String siDraftID, String draftID) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            DynamoDBSIDraft siDraftRecord = this.findById(siDraftID).orElse(null);
            if(siDraftRecord != null) {
                siDraftRecord.setDraftID(draftID);
            }
            return mapResponse(save(siDraftRecord, DynamoDBMapperConfig.SaveBehavior.UPDATE));
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("SIDraft draftID update took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    private SIDraftResponse mapResponse(DynamoDBSIDraft siDraftRecord){
        SIDraftResponse response = new SIDraftResponse();
        if(siDraftRecord != null) {
            response.setSiDraft((SIDraft) siDraftRecord.getSiDraft());
            response.setSiDraftID(siDraftRecord.getHashKey());
            response.setSiID(siDraftRecord.getSiID());
            response.setDraftID(siDraftRecord.getDraftID());
        }
        return response;
    }
}

