package com.inttra.mercury.aliases.service;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.AliasesDao;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Optional;

@Singleton
@Deprecated
public class AliasesService {
    private final AliasesDao aliasesDao;

    @Inject
    public AliasesService(AliasesDao aliasesDao) {
        this.aliasesDao = aliasesDao;
    }

    public Optional<Alias> getAlias(OwnerEntityType ownerType, int ownerId, String alias, ReferencedEntityType refType) {
        return aliasesDao.getAlias(ownerType, ownerId, alias, refType);
    }

    public Optional<Alias> getPrimaryAlias(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, int refId) {
        return aliasesDao.getPrimaryAlias(ownerType, ownerId, refType, refId);
    }

    @Transactional
    public Optional<Alias> create(Alias alias) {
        ensureSinglePrime(alias);
        return aliasesDao.insert(alias);
    }

    @Transactional
    public Optional<Alias> update(Alias alias) {
        ensureSinglePrime(alias);
        return aliasesDao.update(alias);
    }


    private void ensureSinglePrime(Alias updatedAlias) {
        if (updatedAlias.isPrime()) {
            final Optional<Alias> primeAlias = aliasesDao.getPrimaryAlias(updatedAlias.getOwnerType(), updatedAlias.getOwnerId(), updatedAlias.getRefType(), updatedAlias.getRefId());
            primeAlias.filter(existingAlias -> areNotSame(updatedAlias, existingAlias))
                    .ifPresent(this::unprimeAlias);
        }
    }

    private boolean areNotSame(Alias updatedAlias, Alias existingAlias) {
        return existingAlias.getId() != updatedAlias.getId();
    }

    private void unprimeAlias(Alias primeAlias) {
        if (primeAlias.isPrime()) {
            primeAlias.setPrime(false);
            aliasesDao.update(primeAlias);
        }
    }

    public void delete(int aliasId) {
        aliasesDao.delete(aliasId);
    }
}
