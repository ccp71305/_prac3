package com.inttra.mercury.alias.service;

import com.google.inject.Inject;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
public class LocationAliasService {

    private final LocationAliasMercuryService aliasMercuryService;
    private final LocationAliasInttraService aliasInttraService;

    @Inject
    public LocationAliasService(LocationAliasMercuryService aliasMercuryService, LocationAliasInttraService aliasInttraService) {
        this.aliasMercuryService = aliasMercuryService;
        this.aliasInttraService = aliasInttraService;
    }

    @Transactional
    public Optional<LocationAlias> create(LocationAlias newAlias, InttraPrincipal actor) {

        newAlias.setLastModifiedBy(actor.calcFullName());
        Optional<LocationAlias> alias = aliasMercuryService.create(newAlias);

        aliasInttraService.create(newAlias, getLegacyUserId(actor));
        return alias;
    }

    @Transactional
    public Optional<LocationAlias> update(int aliasId, LocationAlias changedAlias, InttraPrincipal actor) {

        Optional<LocationAlias> oldAlias = aliasMercuryService.getAliasById(aliasId);

        changedAlias.setLastModifiedBy(actor.calcFullName());
        changedAlias.setId(aliasId);
        Optional<LocationAlias> alias = aliasMercuryService.update(changedAlias);

        if (oldAlias.isPresent() && alias.isPresent()) {
            aliasInttraService.update(oldAlias.get(), alias.get(), getLegacyUserId(actor));
        }
        return alias;
    }

    @Transactional
    public void delete(LocationAlias locationAlias, InttraPrincipal inttraPrincipal) {
        aliasMercuryService.delete(locationAlias.getId());
        aliasInttraService.delete(locationAlias, getLegacyUserId(inttraPrincipal));
    }


    private BigDecimal getLegacyUserId(InttraPrincipal actor) {
        if (actor.getLegacyId() != null) {
            return BigDecimal.valueOf(actor.getLegacyId());
        }
        return new BigDecimal(actor.getId());
    }
}
