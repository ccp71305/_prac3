package com.inttra.mercury.alias.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;

import java.util.List;
import java.util.Optional;

@Singleton
public class LocationAliasRepository {
    private final LocationAliasMapper mapper;
    private final LocationAliasMapperReadOnly mapperReadOnly;

    @Inject
    public LocationAliasRepository(LocationAliasMapper mapper, LocationAliasMapperReadOnly mapperReadOnly) {
        this.mapper = mapper;
        this.mapperReadOnly = mapperReadOnly;
    }

    public Optional<LocationAlias> find(int id) {
        return Optional.ofNullable(mapper.getAliasById(id));
    }

    public Optional<LocationAlias> find(OwnerEntityType ownerType, int ownerId, String alias) {
        List<LocationAlias> result = mapper.findByAliasName(ownerType, ownerId, alias);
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
        LocationAlias result = mapper.findByReferencedId(ownerType, ownerId, refId);
        return Optional.ofNullable(result);
    }

    public Optional<LocationAlias> create(LocationAlias alias) {
        mapper.create(alias);
        System.out.println("@@@Changes are working@@@");
        LocationAlias la = mapperReadOnly.getAliasById(alias.getId());
        la.setLocationName("Changes are working");
        return Optional.ofNullable(la);
    }

    public Optional<LocationAlias> update(LocationAlias alias) {
        mapper.update(alias);
        return Optional.ofNullable(mapperReadOnly.getAliasById(alias.getId()));
    }

    public void delete(int id) {
        mapper.delete(id);
    }
}
