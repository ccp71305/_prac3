package com.inttra.mercury.alias.service;

import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.model.ReferencedEntityType;
import com.inttra.mercury.alias.persistence.ParticipantAliasRepository;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import java.util.Optional;

@Singleton
public class ParticipantAliasService {
    private final ParticipantAliasRepository aliasRepository;

    @Inject
    public ParticipantAliasService(ParticipantAliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public Optional<Alias> getAlias(OwnerEntityType ownerType, int ownerId, String alias, ReferencedEntityType refType) {
        return aliasRepository.find(ownerType, ownerId, alias, refType);
    }

    public Optional<Alias> getAliasBetweenParticipants(int ownerId, int refId) {
        return getAlias(OwnerEntityType.PARTICIPANT, ownerId, ReferencedEntityType.PARTICIPANT, refId);
    }

    public Optional<Alias> getAlias(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, int refId) {
        return aliasRepository.find(ownerType, ownerId, refType, refId);
    }

    @Transactional
    public Optional<Alias> create(Alias alias) {
        ensureSinglePrime(alias);
        return aliasRepository.create(alias);
    }

    @Transactional
    public Optional<Alias> update(Alias alias) {
        ensureSinglePrime(alias);
        return aliasRepository.update(alias);
    }


    private void ensureSinglePrime(Alias updatedAlias) {
        if (updatedAlias.isPrime()) {
            final Optional<Alias> primeAlias = aliasRepository.find(updatedAlias.getOwnerType(), updatedAlias.getOwnerId(), updatedAlias.getRefType(), updatedAlias.getRefId());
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
}
