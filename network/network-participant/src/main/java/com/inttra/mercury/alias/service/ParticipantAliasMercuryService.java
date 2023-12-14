package com.inttra.mercury.alias.service;

import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.ParticipantAliasRepository;

import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Singleton
public class ParticipantAliasMercuryService {

    public static final String ALIAS_EXISTS_MSG = "Participant Alias already exists for the given company id, owner id and the alias name";
    public static final String UPDATE_ALIAS_EXISTS_MSG = "Participant Alias cannot be updated as another alias already exists for the given alias name";
    public static final String SHARED_ALIAS_UPDATE_MSG = "Participant Alias selected for update is a shared alias, whose default flag cannot be set to false";
    public static final String ALIAS_PRIME_UPDATE_MSG = "Participant Alias cannot be updated as the prime flag cannot be set to false";
    public static final String ALIAS_NOT_FOUND = "Participant Alias not found for the given id";

    private final ParticipantAliasRepository aliasRepository;

    @Inject
    public ParticipantAliasMercuryService(ParticipantAliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public List<Alias> getAlias(OwnerEntityType ownerType, int ownerId, String alias) {
        return aliasRepository.find(ownerType, ownerId, alias);
    }

    public List<Alias> getAlias(OwnerEntityType ownerType, int ownerId, String alias, boolean findInPrimary) {
        return aliasRepository.find(ownerType, ownerId, alias, findInPrimary);
    }

    public Optional<Alias> getAliasBetweenParticipants(int ownerId, int refId) {
        return getAlias(OwnerEntityType.PARTICIPANT, ownerId, refId);
    }

    public Optional<Alias> getAlias(OwnerEntityType ownerType, int ownerId, int refId) {
        return aliasRepository.find(ownerType, ownerId, refId);
    }

    public Alias getAliasById(int aliasId) {
        return aliasRepository.findByAliasId(aliasId);
    }

    public List<Alias> getAlias(int ownerId) {
        return aliasRepository.findByOwnerId(ownerId);
    }

    public List<Alias> searchAliasByOwner(OwnerEntityType ownerType, int ownerId, String alias, boolean shared) {
        return aliasRepository.searchAliasByOwner(ownerType, ownerId, alias, shared);
    }

    public List<Alias> findIfAliasExists(int ownerId, int refId, String alias) {
        return aliasRepository.findIfAliasExists(OwnerEntityType.PARTICIPANT, ownerId, refId, alias);
    }

    public Optional<Alias> create(Alias alias) {
        List<Alias> existingAlias = aliasRepository.findIfAliasExists(alias.getOwnerType(), alias.getOwnerId(), alias.getRefId(), alias.getAlias());

        if (!existingAlias.isEmpty()) {
            throw new WebApplicationException(ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
        } else {
            ensureSinglePrime(alias);
            ensureSingleDefaultCompany(alias);
            return aliasRepository.create(alias);
        }
    }

    public void updateAliasAsShared(Alias alias) {
        aliasRepository.updateSharedFlag(alias);
    }

    public Optional<Alias> update(Alias alias) {
        Alias existingAlias = getAliasById(alias.getId());

        if (existingAlias != null) {
            if (existingAlias.isDefaultCompany() && !(alias.isDefaultCompany())) {
                throw new WebApplicationException(SHARED_ALIAS_UPDATE_MSG, Response.Status.BAD_REQUEST);
            }

            if (existingAlias.isPrime() && !(alias.isPrime())) {
                throw new WebApplicationException(ALIAS_PRIME_UPDATE_MSG, Response.Status.BAD_REQUEST);
            }

            if (!(alias.getAlias().equals(existingAlias.getAlias()))) {
                List<Alias> existingAliasForOwner = aliasRepository.findIfAliasExists(alias.getOwnerType(), alias.getOwnerId(),
                        alias.getRefId(), alias.getAlias());

                    if (!existingAliasForOwner.isEmpty() && (!existingAliasForOwner.contains(alias))) {
                    throw new WebApplicationException(UPDATE_ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
                }
            }
            ensureSinglePrime(alias);
            ensureSingleDefaultCompany(alias);
            return aliasRepository.update(alias);
        }
        else {
            throw new WebApplicationException(ALIAS_NOT_FOUND, Response.Status.NOT_FOUND);
        }
    }


    private void ensureSinglePrime(Alias updatedAlias) {
        if (updatedAlias.isPrime()) {
            final Optional<Alias> primeAlias = aliasRepository.findInPrimary(updatedAlias.getOwnerType(), updatedAlias.getOwnerId(), updatedAlias.getRefId());
            primeAlias.filter(existingAlias -> areNotSame(updatedAlias, existingAlias))
                    .ifPresent(this::removePrimaryFlag);
        }
    }

    private void ensureSingleDefaultCompany(Alias alias) {
        if (alias.isDefaultCompany()) {
            List<Alias> aliasList = aliasRepository.find(alias.getOwnerType(), alias.getOwnerId(), alias.getAlias(), true);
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
