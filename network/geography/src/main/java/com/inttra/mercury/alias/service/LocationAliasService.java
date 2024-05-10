package com.inttra.mercury.alias.service;

import com.google.inject.Inject;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
public class LocationAliasService {

    private final LocationAliasMercuryService aliasMercuryService;
    private final LocationAliasInttraService aliasInttraService;
    private final AuditTrailService auditTrailService;

    @Inject
    public LocationAliasService(LocationAliasMercuryService aliasMercuryService, LocationAliasInttraService aliasInttraService, AuditTrailService auditTrailService) {
        this.aliasMercuryService = aliasMercuryService;
        this.aliasInttraService = aliasInttraService;
        this.auditTrailService = auditTrailService;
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
        //getting Previous Alias before deletting
        LocationAlias locationAliasBeforeDelete = getAliasById(locationAlias.getId());
        aliasMercuryService.delete(locationAlias.getId());
        aliasInttraService.delete(locationAlias, getLegacyUserId(inttraPrincipal));

        //Adding audit trial
        auditTrailService.addAuditTrails(locationAliasBeforeDelete.getAuditTrailsOnDeletion(inttraPrincipal));

    }

    private LocationAlias getAliasById(int id) {
        return aliasMercuryService.getAliasByIdForAudit(id);
    }


    private BigDecimal getLegacyUserId(InttraPrincipal actor) {
        if (actor.getLegacyId() != null) {
            return BigDecimal.valueOf(actor.getLegacyId());
        }
        return new BigDecimal(actor.getId());
    }
}
