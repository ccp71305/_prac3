package com.inttra.mercury.alias.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.InttraLocationAlias;
import com.inttra.mercury.alias.model.InttraLocationAliasEntity;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

@Singleton
public class LocationAliasInttraRepository {

    private final LocationAliasInttraMapper mapper;
    private final LocationAliasReadOnlyMapper readOnlyMapper;

    @Inject
    public LocationAliasInttraRepository(LocationAliasInttraMapper mapper, LocationAliasReadOnlyMapper readOnlyMapper) {
        this.mapper = mapper;
        this.readOnlyMapper = readOnlyMapper;
    }

    public boolean isAliasExists(BigDecimal ownerEntityId, BigDecimal ownerEntityTypeId, BigDecimal entityId, String alias) {
        return (mapper.findIfAliasExists(ownerEntityId, ownerEntityTypeId, entityId, alias)) > 0;
    }

    public Optional<InttraLocationAlias> createAlias(InttraLocationAlias alias) {
        if (alias.getAliasId() == null) {
            alias.setAliasId(getAliasSequenceValue());
        }
        mapper.createAlias(alias);
        return Optional.ofNullable(getAliasById(alias.getAliasId()));
    }

    public Optional<InttraLocationAlias> updateAlias(InttraLocationAlias alias) {
        mapper.updateAlias(alias);
        return Optional.ofNullable(getAliasById(alias.getAliasId()));
    }

    public InttraLocationAlias getAliasById(BigDecimal id) {
        return mapper.getAliasById(id);
    }

    public Optional<InttraLocationAliasEntity> createAliasEntity(InttraLocationAliasEntity aliasEntity) {
        if (aliasEntity.getAliasEntityId() == null) {
            aliasEntity.setAliasEntityId(getAliasEntitySequenceValue());
        }
        aliasEntity.setDeleted(BigDecimal.valueOf(0));
        mapper.createAliasEntity(aliasEntity);
        return Optional.ofNullable(getAliasEntityById(aliasEntity.getAliasEntityId()));
    }

    public Optional<InttraLocationAliasEntity> updateAliasEntity(InttraLocationAliasEntity aliasEntity) {
        mapper.updateAliasEntity(aliasEntity);
        return Optional.ofNullable(getAliasEntityById(aliasEntity.getAliasEntityId()));
    }

    public InttraLocationAliasEntity getAliasEntityById(BigDecimal id) {
        return mapper.getAliasEntityById(id);
    }

    public BigDecimal getAliasEntitySequenceValue() {
        return new BigDecimal(mapper.getNextAliasEntitySequenceNumber());
    }

    public BigDecimal getAliasSequenceValue() {
        return new BigDecimal(mapper.getNextAliasSequenceNumber());
    }

    public InttraLocationAliasEntity getAliasEntity(int aliasTypeid, BigDecimal ownerEntityId, BigDecimal ownerEntityTypeId, BigDecimal entityId) {
        return mapper.getAliasEntityByEntityInfo(aliasTypeid, ownerEntityId, ownerEntityTypeId, entityId);
    }

    public InttraLocationAliasEntity getUIAliasEntity(int aliasTypeid, BigDecimal ownerEntityId, BigDecimal ownerEntityTypeId, BigDecimal entityId) {
        return mapper.getAliasEntityByEntityInfo(aliasTypeid, ownerEntityId, ownerEntityTypeId, entityId);
    }

    public InttraLocationAlias getAlias(String alias, BigDecimal ownerEntityId, BigDecimal entityId) {
        return mapper.getAlias(alias, ownerEntityId, entityId);
    }

    public Integer getEntityId(String cityUNCode) {
        return mapper.getEntityId(cityUNCode);
    }

    public Long getInttraCompanyId(int id) {
        return readOnlyMapper.getInttraCompanyId(id);
    }
}
