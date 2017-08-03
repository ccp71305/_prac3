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
}
