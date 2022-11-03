package com.inttra.mercury.alias.persistence;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Singleton
public class ParticipantAliasRepository {
    private final ParticipantAliasMapper mapper;
    private final ParticipantAliasReadOnlyMapper readOnlyMapper;

    @Inject
    public ParticipantAliasRepository(ParticipantAliasMapper mapper, ParticipantAliasReadOnlyMapper readOnlyMapper) {
        this.mapper = mapper;
        this.readOnlyMapper = readOnlyMapper;
    }

    public List<Alias> find(OwnerEntityType ownerType, int ownerId, String alias) {
      return find(ownerType,ownerId, alias, false);
    }
    public List<Alias> find(OwnerEntityType ownerType, int ownerId, String alias, boolean findInPrimary) {
        return findInPrimary ? findInPrimary(ownerType, ownerId, alias) : findInReadOnly(ownerType, ownerId, alias);
    }

    private List<Alias> findInReadOnly(OwnerEntityType ownerType, int ownerId, String alias) {
        List<Alias> aliasList =  readOnlyMapper.findByAliasName(ownerType, ownerId, alias);
        return aliasList == null ? Collections.emptyList() : aliasList;
    }

    private List<Alias> findInPrimary(OwnerEntityType ownerType, int ownerId, String alias) {
        List<Alias> aliasList =  mapper.findByAliasName(ownerType, ownerId, alias);
        return aliasList == null ? Collections.emptyList() : aliasList;
    }

    public Optional<Alias> find(OwnerEntityType ownerType, int ownerId, int refId) {
        Alias result = readOnlyMapper.findByReferencedId(ownerType, ownerId, refId);
        return Optional.ofNullable(result);
    }

    public Optional<Alias> findInPrimary(OwnerEntityType ownerType, int ownerId, int refId) {
        Alias result = mapper.findByReferencedId(ownerType, ownerId, refId);
        return Optional.ofNullable(result);
    }

    public List<Alias> findIfAliasExists(OwnerEntityType ownerType, int ownerId, int refId, String alias) {
        List<Alias> resultList = mapper.findIfAliasExists(ownerType, ownerId, refId, alias);
        return resultList == null ? Collections.emptyList() : resultList;
    }

    public void updateSharedFlag(Alias alias) {
        mapper.updateSharedFlag(alias);
    }

    public List<Alias> findByOwnerId(int ownerId) {
        List<Alias> aliasList =  readOnlyMapper.findByOwnerId(ownerId);
        return aliasList == null ? Collections.emptyList() : aliasList;
    }

    public Alias findByAliasId(int aliasId) {
        return readOnlyMapper.findByAliasId(aliasId);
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

    public List<Alias> searchAliasByOwner(OwnerEntityType ownerType, int ownerId, String alias, boolean shared) {
        return mapper.searchAliasByOwner(ownerType, ownerId, padWildcard(alias), shared);
    }

    private String padWildcard(String string) {
        if (Strings.isNullOrEmpty(string)) {
            return string;
        } else {
            return "%" + string + "%";
        }
    }
}
