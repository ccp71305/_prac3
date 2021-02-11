package com.inttra.mercury.alias.service;

import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.LocationAliasRepository;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;

@Singleton
public class LocationAliasService {

    public static final String ALIAS_EXISTS_MSG = "Location Alias already exists for the given company id, owner id and the alias name";
    public static final String UPDATE_ALIAS_EXISTS_MSG = "Location Alias cannot be updated as another alias already exists for the given alias name";

    private final LocationAliasRepository aliasRepository;

    @Inject
    public LocationAliasService(LocationAliasRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
    }

    public Optional<LocationAlias> getAlias(OwnerEntityType ownerType, int ownerId, String alias) {
        return aliasRepository.find(ownerType, ownerId, alias);
    }

    public Optional<LocationAlias> getAlias(OwnerEntityType ownerType, int ownerId, int refId) {
        return aliasRepository.find(ownerType, ownerId, refId);
    }

    public List<LocationAlias> getAlias(int ownerId) {
        return aliasRepository.findByOwnerId(ownerId);
    }

    public Optional<LocationAlias> getAliasById(int aliasId) {
        return aliasRepository.findByAliasId(aliasId);
    }
    
    @Transactional
    public Optional<LocationAlias> create(LocationAlias alias) {
        List<LocationAlias> existingAlias = aliasRepository.findIfAliasExists(alias.getOwnerType(), alias.getOwnerId(), alias.getRefId(), alias.getAlias());

        if (existingAlias.size() > 0) {
            throw new WebApplicationException(ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
        } else {
            ensureSinglePrime(alias);
            ensureSingleDefault(alias);
            return aliasRepository.create(alias);
        }
    }

    @Transactional
    public Optional<LocationAlias> update(LocationAlias alias) {
        List<LocationAlias> existingAlias = aliasRepository.findIfAliasExists(alias.getOwnerType(), alias.getOwnerId(), alias.getRefId(), alias.getAlias());

        if (existingAlias.size() > 0 && (!existingAlias.contains(alias))) {
            throw new WebApplicationException(UPDATE_ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
        } else {
            ensureSinglePrime(alias);
            ensureSingleDefault(alias);
            return aliasRepository.update(alias);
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
