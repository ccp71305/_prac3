package com.inttra.mercury.alias.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Singleton
public class LocationAliasRepository {
    private final LocationAliasMapper mapper;
    private final LocationAliasReadOnlyMapper readOnlyMapper;

    @Inject
    public LocationAliasRepository(LocationAliasMapper mapper, LocationAliasReadOnlyMapper readOnlyMapper) {
        this.mapper = mapper;
        this.readOnlyMapper = readOnlyMapper;
    }

    public Optional<LocationAlias> find(int id) {
        return Optional.ofNullable(readOnlyMapper.getAliasById(id));
    }

    public Optional<LocationAlias> find(OwnerEntityType ownerType, int ownerId, String alias) {
        List<LocationAlias> result = readOnlyMapper.findByAliasName(ownerType, ownerId, alias);
        LocationAlias aliasRecord = null;
        if(result != null){
            // If only one row is return then ignore defaultLocation check.
            if(result.size() == 1){
                aliasRecord = result.get(0);
            }
            // If more then one row is return then check for the defaultLocation.
            if(result.size()>1 && result.get(0).isDefaultLocation()){
                aliasRecord = result.get(0);
            }
        }
        return Optional.ofNullable(aliasRecord);
    }

    public Optional<LocationAlias> find(OwnerEntityType ownerType, int ownerId, int refId) {
        LocationAlias result = readOnlyMapper.findByReferencedId(ownerType, ownerId, refId);
        return Optional.ofNullable(result);
    }

    public List<LocationAlias> findIfAliasExists(OwnerEntityType ownerType, int ownerId, int refId, String alias) {
        List<LocationAlias> result = readOnlyMapper.findIfAliasExists(ownerType, ownerId, refId, alias);
        return result == null ? Collections.emptyList() : result;
    }

    public List<LocationAlias> findByOwnerId(int ownerId) {
        List<LocationAlias> locationsList = readOnlyMapper.findByOwnerId(ownerId);
        return locationsList == null ? Collections.emptyList() : locationsList;
    }

    public Optional<LocationAlias> findByAliasId(int aliasId) {
        LocationAlias result = readOnlyMapper.findByAliasId(aliasId);
        return Optional.ofNullable(result);
    }

    public LocationAlias findByAliasIdForAudit(int aliasId) {
        LocationAlias result = readOnlyMapper.findByAliasId(aliasId);
        return result;
    }

    public Optional<LocationAlias> create(LocationAlias alias) {
        mapper.create(alias);
        return Optional.ofNullable(mapper.getAliasById(alias.getId()));
    }

    public Optional<LocationAlias> update(LocationAlias alias) {
        mapper.update(alias);
        return Optional.ofNullable(mapper.getAliasById(alias.getId()));
    }

    public void delete(int id) {
        mapper.delete(id);
    }
}
