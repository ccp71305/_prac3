package com.inttra.mercury.alias.service;

import com.google.inject.Inject;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.mybatis.guice.transactional.Transactional;

import java.math.BigDecimal;
import java.util.Optional;


public class ParticipantAliasService {

    private final ParticipantAliasMercuryService aliasMercuryService;
    private final ParticipantAliasInttraService aliasInttraService;

    @Inject
    public ParticipantAliasService(ParticipantAliasMercuryService aliasMercuryService, ParticipantAliasInttraService aliasInttraService) {
        this.aliasMercuryService = aliasMercuryService;
        this.aliasInttraService = aliasInttraService;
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

        Optional<Alias> oldAlias = aliasMercuryService.getAliasById(aliasId);

        changedAlias.setLastModifiedBy(actor.calcFullName());
        changedAlias.setId(aliasId);
        Optional<Alias> alias = aliasMercuryService.update(changedAlias);

        if (oldAlias.isPresent() && alias.isPresent()) {
            aliasInttraService.update(oldAlias.get(), alias.get(), getLegacyUserId(actor));
        }
        return alias;
    }

    @Transactional
    public void delete(Alias alias, InttraPrincipal inttraPrincipal) {

        aliasMercuryService.delete(alias.getId());
        aliasInttraService.delete(alias, getLegacyUserId(inttraPrincipal));
    }

    private BigDecimal getLegacyUserId(InttraPrincipal actor) {
        if (actor.getLegacyId() != null) {
            return BigDecimal.valueOf(actor.getLegacyId());
        }
        return new BigDecimal(actor.getId());
    }
}
