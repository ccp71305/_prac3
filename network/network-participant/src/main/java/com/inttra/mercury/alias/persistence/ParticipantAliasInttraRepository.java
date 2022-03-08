package com.inttra.mercury.alias.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.InttraParticipantAlias;
import com.inttra.mercury.alias.model.InttraParticipantAliasEntity;

import java.math.BigDecimal;
import java.util.*;

@Singleton
public class ParticipantAliasInttraRepository {

    private final ParticipantAliasInttraMapper mapper;

    @Inject
    public ParticipantAliasInttraRepository(ParticipantAliasInttraMapper mapper) {
        this.mapper = mapper;
    }

    public boolean isAliasExists(BigDecimal ownerEntityId, BigDecimal ownerEntityTypeId, BigDecimal entityId, String alias) {
        return mapper.findIfAliasExists(ownerEntityId, ownerEntityTypeId, entityId, alias) > 0;
    }

    public Optional<InttraParticipantAlias> createAlias(InttraParticipantAlias alias) {
        if (alias.getAliasId() == null) {
            alias.setAliasId(getAliasSequenceValue());
        }
        mapper.createAlias(alias);
        return Optional.ofNullable(getAliasById(alias.getAliasId()));
    }

    public Optional<InttraParticipantAlias> updateAlias(InttraParticipantAlias alias) {
        mapper.updateAlias(alias);
        return Optional.ofNullable(getAliasById(alias.getAliasId()));
    }

    public InttraParticipantAlias getAliasById(BigDecimal id) {
        return mapper.getAliasById(id);
    }

    public Optional<InttraParticipantAliasEntity> createAliasEntity(InttraParticipantAliasEntity aliasEntity) {
        if (aliasEntity.getAliasEntityId() == null) {
            aliasEntity.setAliasEntityId(getAliasEntitySequenceValue());
        }
        aliasEntity.setDeleted(BigDecimal.valueOf(0));
        mapper.createAliasEntity(aliasEntity);
        return Optional.ofNullable(getAliasEntityById(aliasEntity.getAliasEntityId()));
    }

    public Optional<InttraParticipantAliasEntity> updateAliasEntity(InttraParticipantAliasEntity aliasEntity) {
        mapper.updateAliasEntity(aliasEntity);
        return Optional.ofNullable(getAliasEntityById(aliasEntity.getAliasEntityId()));
    }

    public InttraParticipantAliasEntity getAliasEntityById(BigDecimal id) {
        return mapper.getAliasEntityById(id);
    }

    public BigDecimal getAliasEntitySequenceValue() {
        return new BigDecimal(mapper.getNextAliasEntitySequenceNumber());
    }

    public BigDecimal getAliasSequenceValue() {
        return new BigDecimal(mapper.getNextAliasSequenceNumber());
    }

    public InttraParticipantAliasEntity getAliasEntity(int aliasTypeid, BigDecimal ownerEntityId, BigDecimal ownerEntityTypeId, BigDecimal entityId) {
        return mapper.getAliasEntityByEntityInfo(aliasTypeid, ownerEntityId, ownerEntityTypeId, entityId);
    }

    public InttraParticipantAliasEntity getUIAliasEntity(int aliasTypeid, BigDecimal ownerEntityId, BigDecimal ownerEntityTypeId, BigDecimal entityId) {
        return mapper.getAliasEntityByEntityInfo(aliasTypeid, ownerEntityId, ownerEntityTypeId, entityId);
    }

    public InttraParticipantAlias getAlias(String alias, BigDecimal ownerEntityId, BigDecimal entityId) {
        return mapper.getAlias(alias, ownerEntityId, entityId);
    }
}
