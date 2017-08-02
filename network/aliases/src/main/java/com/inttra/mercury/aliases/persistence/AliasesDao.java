package com.inttra.mercury.aliases.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.mapper.AliasesMapper;

import java.util.List;

public class AliasesDao {
    private final AliasesMapper mapper;

    @Inject
    public AliasesDao(AliasesMapper mapper) {
        this.mapper = mapper;
    }

    public Alias getAlias(OwnerEntityType ownerType, int ownerId, String alias) {
        // TODO: implement fallback if no alias found for the owner, search common alias for Inttra.
        return mapper.getAlias(ownerType, ownerId, alias);
    }

    public List<Alias> queryAliases(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, int refId) {
        return mapper.queryAliases(ownerType, ownerId, refType, refId);
    }
}
