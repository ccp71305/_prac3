package com.inttra.mercury.alias.service;

import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.LocationAliasRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Optional;

@Singleton
public class LocationAliasMercuryService {

    public static final String ALIAS_EXISTS_MSG = "Location Alias already exists for the given company id, owner id and the alias name";
    public static final String UPDATE_ALIAS_EXISTS_MSG = "Location Alias cannot be updated as another alias already exists for the given alias name";
    public static final String SHARED_ALIAS_UPDATE_MSG = "Location Alias selected for update is a shared alias, whose default/prime flag cannot be set to false";
    public static final String ALIAS_PRIME_UPDATE_MSG = "Location Alias cannot be updated as the prime flag cannot be set to false";
    public static final String ALIAS_NOT_FOUND = "Location Alias not found for the given id";

    private final LocationAliasRepository aliasRepository;

    @Inject
    public LocationAliasMercuryService(LocationAliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public Optional<LocationAlias> getAlias(OwnerEntityType ownerType, int ownerId, String alias) {
        return aliasRepository.find(ownerType, ownerId, alias);
    }

    public Optional<LocationAlias> getAlias(OwnerEntityType ownerType, int ownerId, int refId,boolean primeOnly) {
        Optional<LocationAlias> result = aliasRepository.find(ownerType, ownerId, refId);
        return primeOnly ? result.filter(alias1 -> alias1.isPrime()) : result;
    }

    public List<LocationAlias> getAlias(int ownerId) {
        return aliasRepository.findByOwnerId(ownerId);
    }

    public Optional<LocationAlias> getAliasById(int aliasId) {
        return aliasRepository.findByAliasId(aliasId);
    }
    public LocationAlias getAliasByIdForAudit(int aliasId) {
        return aliasRepository.findByAliasIdForAudit(aliasId);
    }
    
    public Optional<LocationAlias> create(LocationAlias alias) {
        List<LocationAlias> existingAlias = aliasRepository.findIfAliasExists(alias.getOwnerType(), alias.getOwnerId(), alias.getRefId(), alias.getAlias());

        if (!existingAlias.isEmpty()) {
            throw new WebApplicationException(ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
        } else {
            ensureSinglePrime(alias);
            ensureSingleDefault(alias);
            return aliasRepository.create(alias);
        }
    }

    public Optional<LocationAlias> update(LocationAlias alias) {
        Optional<LocationAlias> existingAlias = getAliasById(alias.getId());

        if (existingAlias.isPresent()) {
            if (existingAlias.get().isDefaultLocation() && !(alias.isDefaultLocation())) {
                throw new WebApplicationException(SHARED_ALIAS_UPDATE_MSG, Response.Status.BAD_REQUEST);
            }

            if (existingAlias.get().isPrime() && !(alias.isPrime())) {
                throw new WebApplicationException(ALIAS_PRIME_UPDATE_MSG, Response.Status.BAD_REQUEST);
            }

            if (!(alias.getAlias().equals(existingAlias.get().getAlias()))) {
                List<LocationAlias> existingAliasForOwner = aliasRepository.findIfAliasExists(alias.getOwnerType(), alias.getOwnerId(),
                        alias.getRefId(), alias.getAlias());

                if (!existingAliasForOwner.isEmpty() && (!existingAliasForOwner.contains(alias))) {
                  throw new WebApplicationException(UPDATE_ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
                }
            }

            ensureSinglePrime(alias);
            ensureSingleDefault(alias);
            return aliasRepository.update(alias);
        } else {
            throw new WebApplicationException(ALIAS_NOT_FOUND, Response.Status.NOT_FOUND);
        }
    }


    private void ensureSinglePrime(LocationAlias updatedAlias) {
        if (updatedAlias.isPrime()) {
            final Optional<LocationAlias> primeAlias = aliasRepository.find(updatedAlias.getOwnerType(), updatedAlias.getOwnerId(), updatedAlias.getRefId());
            primeAlias.filter(existingAlias -> areNotSame(updatedAlias, existingAlias))
                    .ifPresent(this::removePrimaryFlag);
        }
    }

    private boolean areNotSame(LocationAlias updatedAlias, LocationAlias existingAlias) {
        return existingAlias.getId() != updatedAlias.getId();
    }

    private void removePrimaryFlag(LocationAlias primeAlias) {
        if (primeAlias.isPrime()) {
            primeAlias.setPrime(false);
            aliasRepository.update(primeAlias);
        }
    }

    public void delete(int aliasId) {
        aliasRepository.delete(aliasId);
    }

    private void ensureSingleDefault(LocationAlias updatedAlias) {
        if (updatedAlias.isDefaultLocation()) {
            final Optional<LocationAlias> defaultAlias = aliasRepository.find(updatedAlias.getOwnerType(), updatedAlias.getOwnerId(), updatedAlias.getAlias());
            defaultAlias.filter(existingAlias -> areNotSame(updatedAlias, existingAlias))
                    .ifPresent(this::removeDefaultFlag);
        }
    }

    private void removeDefaultFlag(LocationAlias defaultAlias) {
        if (defaultAlias.isDefaultLocation()) {
            defaultAlias.setDefaultLocation(false);
            aliasRepository.update(defaultAlias);
        }
    }
}
