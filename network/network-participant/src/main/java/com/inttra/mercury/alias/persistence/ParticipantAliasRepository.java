package com.inttra.mercury.alias.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.model.ReferencedEntityType;

import java.util.Optional;

@Singleton
public class ParticipantAliasRepository {
    private final ParticipantAliasMapper mapper;

    @Inject
    public ParticipantAliasRepository(ParticipantAliasMapper mapper) {
        this.mapper = mapper;
    }

    public Optional<Alias> find(int id) {
        return Optional.ofNullable(mapper.getAliasById(id));
    }

    public Optional<Alias> find(OwnerEntityType ownerType, int ownerId, String alias, ReferencedEntityType refType) {
        Alias result = mapper.find(ownerType, ownerId, alias, refType);
        return Optional.ofNullable(result);
    }

    public Optional<Alias> find(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, int refId) {
        Alias result = mapper.find(ownerType, ownerId, refType, refId);
        return Optional.ofNullable(result);
    }

    public Optional<Alias> create(Alias alias) {
        mapper.create(alias);
        return Optional.ofNullable(mapper.getAliasById(alias.getId()));
    }

    public Optional<Alias> update(Alias alias) {
        mapper.update(alias);
        return Optional.ofNullable(mapper.getAliasById(alias.getId()));
    }

    public void delete(int id) {
        mapper.delete(id);
    }
}
