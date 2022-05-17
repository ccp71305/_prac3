package com.inttra.mercury.alias.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.model.InttraParticipantAlias;
import com.inttra.mercury.alias.model.InttraParticipantAliasEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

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

    public InttraParticipantAlias createAlias(InttraParticipantAlias alias) {
        if (alias.getAliasId() == null) {
            alias.setAliasId(getAliasSequenceValue());
        }
        mapper.createAlias(alias);
        return getAliasById(alias.getAliasId());
    }

    public Optional<InttraParticipantAlias> updateAlias(InttraParticipantAlias alias) {
        mapper.updateAlias(alias);
        return Optional.ofNullable(getAliasById(alias.getAliasId()));
    }

    public InttraParticipantAlias getAliasById(BigDecimal id) {
        return mapper.getAliasById(id);
    }

    public InttraParticipantAliasEntity createAliasEntity(InttraParticipantAliasEntity aliasEntity) {
        if (aliasEntity.getAliasEntityId() == null) {
            aliasEntity.setAliasEntityId(getAliasEntitySequenceValue());
        }
        aliasEntity.setDeleted(BigDecimal.valueOf(0));
        mapper.createAliasEntity(aliasEntity);
        return getAliasEntityById(aliasEntity.getAliasEntityId());
    }

    public InttraParticipantAliasEntity updateAliasEntity(InttraParticipantAliasEntity aliasEntity) {
        mapper.updateAliasEntity(aliasEntity);
        return getAliasEntityById(aliasEntity.getAliasEntityId());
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

    public InttraParticipantAlias getAlias(String alias, BigDecimal ownerEntityId, BigDecimal entityId) {
        return mapper.getAlias(alias, ownerEntityId, entityId);
    }

    public List<ESAlias> getESAliases(String companyId, String aliasFor) {
        return mapper.getESAliases(companyId, aliasFor);
    }

    public void updateEDIFlagsForAllESAlias(ESAlias esAlias) {
        mapper.updateEDIFlagsForAllESAlias(esAlias);
    }

    public void addESAlias(ESAlias esAlias) {
        mapper.insertESAlias(esAlias);
    }

    public void deactivateESAlias(ESAlias esAlias) {
        mapper.deactivateESAlias(esAlias);
    }

    public boolean esAliasPresentInDB(ESAlias esAlias) {
        return mapper.getESAliasCountInDB(esAlias) > 0;
    }
}
