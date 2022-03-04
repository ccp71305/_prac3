package com.inttra.mercury.alias.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
public class LocationAliasService {

    private final LocationAliasMercuryService locationAliasMercuryService;
    private final LocationAliasInttraService locationAliasInttraService;

    @Inject
    public LocationAliasService(LocationAliasMercuryService locationAliasMercuryService, LocationAliasInttraService locationAliasInttraService) {
        this.locationAliasMercuryService = locationAliasMercuryService;
        this.locationAliasInttraService = locationAliasInttraService;
    }

    @Transactional
    public Optional<LocationAlias> create(LocationAlias newAlias, InttraPrincipal actor) {

        newAlias.setLastModifiedBy(actor.calcFullName());
        Optional<LocationAlias> alias = locationAliasMercuryService.create(newAlias);

        locationAliasInttraService.create(newAlias, actor.getCompanyId(), getLegacyUserId(actor));
        return alias;
    }

    @Transactional
    public Optional<LocationAlias> update(int aliasId, LocationAlias changedAlias, InttraPrincipal actor) {

        Optional<LocationAlias> oldAlias = locationAliasMercuryService.getAliasById(aliasId);

        changedAlias.setLastModifiedBy(actor.calcFullName());
        changedAlias.setId(aliasId);
        Optional<LocationAlias> alias = locationAliasMercuryService.update(changedAlias);

        if (oldAlias.isPresent() && alias.isPresent()) {
            locationAliasInttraService.update(oldAlias.get(), alias.get(), getLegacyUserId(actor));
        }
        return alias;
    }

    @Transactional
    public void delete(LocationAlias locationAlias, InttraPrincipal inttraPrincipal) {
        log.info("LocationAliasService delete() :: delete alias from network db start");
        locationAliasMercuryService.delete(locationAlias.getId());
        log.info("LocationAliasService delete() :: delete alias from network db end");
        log.info("LocationAliasService delete() :: delete alias from legacy db start");
        locationAliasInttraService.delete(locationAlias, getLegacyUserId(inttraPrincipal));
        log.info("LocationAliasService delete() :: delete alias from legacy db end");
    }


    private BigDecimal getLegacyUserId(InttraPrincipal actor) {
        if (actor.getLegacyId() != null) {
            return BigDecimal.valueOf(actor.getLegacyId());
        }
        return new BigDecimal(actor.getId());
    }
}
