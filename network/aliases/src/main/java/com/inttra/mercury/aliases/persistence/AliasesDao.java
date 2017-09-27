package com.inttra.mercury.aliases.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.mapper.AliasesMapper;

import java.util.Optional;
@Deprecated
public class AliasesDao {
    private final AliasesMapper mapper;

    @Inject
    public AliasesDao(AliasesMapper mapper) {
        this.mapper = mapper;
    }

    public Optional<Alias> getAlias(OwnerEntityType ownerType, int ownerId, String alias, ReferencedEntityType refType) {
        // TODO: implement fallback if no alias found for the owner, search common alias for Inttra.
        Alias aliasDetails = mapper.getAlias(ownerType, ownerId, alias, refType);
        return Optional.ofNullable(aliasDetails);
    }

    public Optional<Alias> getPrimaryAlias(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, int refId) {
        Alias alias = mapper.queryPrimaryAliasBetween(ownerType, ownerId, refType, refId);
        return Optional.ofNullable(alias);
    }

    public Optional<Alias> getAliasById(int id) {
        return Optional.ofNullable(mapper.getAliasById(id));
    }

    public Optional<Alias> insert(Alias alias) {
        mapper.insert(alias);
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
