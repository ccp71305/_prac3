package com.inttra.mercury.alias.service;

import com.google.inject.Inject;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.mybatis.guice.transactional.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;


public class ParticipantAliasService {

    private final ParticipantAliasMercuryService aliasMercuryService;
    private final ParticipantAliasInttraService aliasInttraService;
    private final AuditTrailService auditTrailService;

    @Inject
    public ParticipantAliasService(ParticipantAliasMercuryService aliasMercuryService, ParticipantAliasInttraService aliasInttraService, AuditTrailService auditTrailService) {
        this.aliasMercuryService = aliasMercuryService;
        this.aliasInttraService = aliasInttraService;
        this.auditTrailService = auditTrailService;
    }

    @Transactional
    public Optional<Alias> create(Alias newAlias, InttraPrincipal actor) {
        newAlias.setLastModifiedBy(actor.calcFullName());
        Optional<Alias> alias = aliasMercuryService.create(newAlias);
        aliasInttraService.create(newAlias, getLegacyUserId(actor));
        return alias;

    }

    @Transactional
    public Optional<Alias> update(int aliasId, Alias changedAlias, InttraPrincipal actor) {
        Alias oldAlias = getAliasById(aliasId);
        changedAlias.setLastModifiedBy(actor.calcFullName());
        changedAlias.setId(aliasId);
        Optional<Alias> alias = aliasMercuryService.update(changedAlias);

        if (oldAlias != null && alias.isPresent()) {
            aliasInttraService.update(oldAlias, alias.get(), getLegacyUserId(actor));
        }
        return alias;
    }

    @Transactional
    public void delete(Alias alias, InttraPrincipal inttraPrincipal)  {
        //getting Previous Alias before deletting
        Alias aliasBeforDelete = getAliasById(alias.getId());

        aliasMercuryService.delete(alias.getId());
        aliasInttraService.delete(alias, getLegacyUserId(inttraPrincipal));

        // Implimenting audit trial
        auditTrailService.addAuditTrails(aliasBeforDelete.getAuditTrailsOnDeletion(inttraPrincipal));

    }

    private BigDecimal getLegacyUserId(InttraPrincipal actor) {
        if (actor.getLegacyId() != null) {
            return BigDecimal.valueOf(actor.getLegacyId());
        }
        return new BigDecimal(actor.getId());
    }

    public Optional<Alias> getParticipantAlias(Integer ownerId, Integer refParticipantId, boolean primeOnly) {
        Optional<Alias> result = aliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT,ownerId, refParticipantId);
        return primeOnly ? result.filter(alias -> alias.isPrime()) : result;
    }

    public List<Alias> getParticipantAlias(Integer ownerId, String alias) {
        return aliasMercuryService.getAlias(OwnerEntityType.PARTICIPANT,ownerId, alias);
    }

    public List<Alias> searchAliasByOwner(Integer ownerId, String alias, boolean shared) {
        return aliasMercuryService.searchAliasByOwner(OwnerEntityType.PARTICIPANT, ownerId, alias, shared);
    }

    public List<Alias> getParticipantAliasByOwner(Integer ownerId) {
        return aliasMercuryService.getAlias(ownerId);
    }

    public Alias getAliasById(int aliasId) {
        return aliasMercuryService.getAliasById(aliasId);
    }
}
