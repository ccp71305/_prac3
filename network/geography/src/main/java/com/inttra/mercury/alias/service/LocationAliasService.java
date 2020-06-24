package com.inttra.mercury.alias.service;

import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.LocationAliasRepository;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import java.util.Optional;

@Singleton
public class LocationAliasService {
    private final LocationAliasRepository aliasRepository;

    @Inject
    public LocationAliasService(LocationAliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public Optional<Alias> getAlias(OwnerEntityType ownerType, int ownerId, String alias) {
        return aliasRepository.find(ownerType, ownerId, alias);
    }

    public Optional<Alias> getAlias(OwnerEntityType ownerType, int ownerId, int refId) {
        return aliasRepository.find(ownerType, ownerId, refId);
    }

    @Transactional
    public Optional<Alias> create(Alias alias) {
        ensureSinglePrime(alias);
        ensureSingleDefault(alias);
        return aliasRepository.create(alias);
    }

    @Transactional
    public Optional<Alias> update(Alias alias) {
        ensureSinglePrime(alias);
        ensureSingleDefault(alias);
        return aliasRepository.update(alias);
    }


    private void ensureSinglePrime(Alias updatedAlias) {
        if (updatedAlias.isPrime()) {
            final Optional<Alias> primeAlias = aliasRepository.find(updatedAlias.getOwnerType(), updatedAlias.getOwnerId(), updatedAlias.getRefId());
            primeAlias.filter(existingAlias -> areNotSame(updatedAlias, existingAlias))
                    .ifPresent(this::removePrimaryFlag);
        }
    }

    private boolean areNotSame(Alias updatedAlias, Alias existingAlias) {
        return existingAlias.getId() != updatedAlias.getId();
    }

    private void removePrimaryFlag(Alias primeAlias) {
        if (primeAlias.isPrime()) {
            primeAlias.setPrime(false);
            aliasRepository.update(primeAlias);
        }
    }

    public void delete(int aliasId) {
        aliasRepository.delete(aliasId);
    }

    private void ensureSingleDefault(Alias updatedAlias) {
        if (updatedAlias.isDefaultLocation()) {
            final Optional<Alias> defaultAlias = aliasRepository.find(updatedAlias.getOwnerType(), updatedAlias.getOwnerId(), updatedAlias.getAlias());
            defaultAlias.filter(existingAlias -> areNotSame(updatedAlias, existingAlias))
                    .ifPresent(this::removeDefaultFlag);
        }
    }

    private void removeDefaultFlag(Alias defaultAlias) {
        if (defaultAlias.isDefaultLocation()) {
            defaultAlias.setDefaultLocation(false);
            aliasRepository.update(defaultAlias);
        }
    }
}
