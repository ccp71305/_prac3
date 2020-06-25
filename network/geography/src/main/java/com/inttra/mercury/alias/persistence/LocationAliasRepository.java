package com.inttra.mercury.alias.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;

import java.util.Optional;

@Singleton
public class LocationAliasRepository {
    private final LocationAliasMapper mapper;

    @Inject
    public LocationAliasRepository(LocationAliasMapper mapper) {
        this.mapper = mapper;
    }

    public Optional<LocationAlias> find(int id) {
        return Optional.ofNullable(mapper.getAliasById(id));
    }

    public Optional<LocationAlias> find(OwnerEntityType ownerType, int ownerId, String alias) {
        LocationAlias result = mapper.findByAliasName(ownerType, ownerId, alias);
        return Optional.ofNullable(result);
    }

    public Optional<LocationAlias> find(OwnerEntityType ownerType, int ownerId, int refId) {
        LocationAlias result = mapper.findByReferencedId(ownerType, ownerId, refId);
        return Optional.ofNullable(result);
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
