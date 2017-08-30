package com.inttra.mercury.aliases.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.mapper.AliasesMapper;

public class AliasesDao {
    private final AliasesMapper mapper;

    @Inject
    public AliasesDao(AliasesMapper mapper) {
        this.mapper = mapper;
    }

    public Alias getAlias(OwnerEntityType ownerType, int ownerId, String alias, ReferencedEntityType refType) {
        // TODO: implement fallback if no alias found for the owner, search common alias for Inttra.
        return mapper.getAlias(ownerType, ownerId, alias, refType);
    }

    public Alias getPrimaryAlias(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, int refId) {
        return mapper.queryPrimaryAliasBetween(ownerType, ownerId, refType, refId);
    }

    public Alias getAliasById(int id) {
        return mapper.getAliasById(id);
    }

    /**
     * Upsert operation. Ensures that prime alias is single for aliased entities.
     * Latest inserted prime alias will unprime previous.
     * @param alias
     * @return inserted/updated alias
     */
    public Alias upsert(Alias alias) {
        ensureSinglePrime(alias);
        mapper.upsert(alias);
        return mapper.getAliasById(alias.getId());
    }

    public void delete(int id) {
        mapper.delete(id);
    }

    private void ensureSinglePrime(Alias newAlias) {
        if (newAlias.isPrime()) {
            final Alias primaryAlias = getPrimaryAlias(newAlias.getOwnerType(), newAlias.getOwnerId(), newAlias.getRefType(), newAlias.getRefId());
            if (primaryAlias != null && primaryAlias.getId() != newAlias.getId() && primaryAlias.isPrime()) {
                primaryAlias.setPrime(false);
                mapper.upsert(primaryAlias);
            }
        }
    }
}
