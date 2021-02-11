package com.inttra.mercury.alias.service;

import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.ParticipantAliasRepository;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Singleton
public class ParticipantAliasService {

    public static final String ALIAS_EXISTS_MSG = "Participant Alias already exists for the given company id, owner id and the alias name";
    public static final String UPDATE_ALIAS_EXISTS_MSG = "Participant Alias cannot be updated as another alias already exists for the given alias name";

    private final ParticipantAliasRepository aliasRepository;

    @Inject
    public ParticipantAliasService(ParticipantAliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public List<Alias> getAlias(OwnerEntityType ownerType, int ownerId, String alias) {
        return aliasRepository.find(ownerType, ownerId, alias);
    }

    public Optional<Alias> getAliasBetweenParticipants(int ownerId, int refId) {
        return getAlias(OwnerEntityType.PARTICIPANT, ownerId, refId);
    }

    public Optional<Alias> getAlias(OwnerEntityType ownerType, int ownerId, int refId) {
        return aliasRepository.find(ownerType, ownerId, refId);
    }

    public Optional<Alias> getAliasById(int aliasId) {
        return aliasRepository.findByAliasId(aliasId);
    }

    public List<Alias> getAlias(int ownerId) {
        return aliasRepository.findByOwnerId(ownerId);
    }

    @Transactional
    public Optional<Alias> create(Alias alias) {
        List<Alias> existingAlias = aliasRepository.findIfAliasExists(alias.getOwnerType(), alias.getOwnerId(), alias.getRefId(), alias.getAlias());

        if (existingAlias.size() > 0) {
            throw new WebApplicationException(ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
        } else {
            ensureSinglePrime(alias);
            ensureSingleDefaultCompany(alias);
            return aliasRepository.create(alias);
        }
    }

    @Transactional
    public Optional<Alias> update(Alias alias) {
        List<Alias> existingAlias = aliasRepository.findIfAliasExists(alias.getOwnerType(), alias.getOwnerId(), alias.getRefId(), alias.getAlias());

        if (existingAlias.size() > 0 && (!existingAlias.contains(alias))) {
            throw new WebApplicationException(UPDATE_ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
        } else {
            ensureSinglePrime(alias);
            ensureSingleDefaultCompany(alias);
            return aliasRepository.update(alias);
        }
    }


    private void ensureSinglePrime(Alias updatedAlias) {
        if (updatedAlias.isPrime()) {
            final Optional<Alias> primeAlias = aliasRepository.find(updatedAlias.getOwnerType(), updatedAlias.getOwnerId(), updatedAlias.getRefId());
            primeAlias.filter(existingAlias -> areNotSame(updatedAlias, existingAlias))
                    .ifPresent(this::removePrimaryFlag);
        }
    }

    private void ensureSingleDefaultCompany(Alias alias) {
        if (alias.isDefaultCompany()) {
            List<Alias> aliasList = aliasRepository.find(alias.getOwnerType(), alias.getOwnerId(), alias.getAlias());
            aliasList.stream()
                    .filter(Objects::nonNull)
                    .filter(aliasFromDB -> areNotSame(alias, aliasFromDB))
                    .forEach(this::removeDefaultCompanyFlag);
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

    private void removeDefaultCompanyFlag(Alias defaultCompanyAlias) {
        if (defaultCompanyAlias.isDefaultCompany()) {
            defaultCompanyAlias.setDefaultCompany(false);
            aliasRepository.update(defaultCompanyAlias);
        }
    }

    public void delete(int aliasId) {
        aliasRepository.delete(aliasId);
    }
}
