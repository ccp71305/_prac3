package com.inttra.mercury.alias.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.mybatis.guice.transactional.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Singleton
public class ParticipantAliasService {

    private final ParticipantAliasMercuryService participantAliasMercuryService;
    private final ParticipantAliasInttraService participantAliasInttraService;

    @Inject
    public ParticipantAliasService(ParticipantAliasMercuryService participantAliasMercuryService, ParticipantAliasInttraService participantAliasInttraService) {
        this.participantAliasMercuryService = participantAliasMercuryService;
        this.participantAliasInttraService = participantAliasInttraService;
    }

    @Transactional
    public Optional<Alias> create(Alias newAlias, InttraPrincipal actor) {

        newAlias.setLastModifiedBy(actor.calcFullName());
        Optional<Alias> alias = participantAliasMercuryService.create(newAlias);

        // todo: passing NETWORK user id to LEGACY. need to hardcode user id in legacy.
        participantAliasInttraService.create(newAlias, actor.getCompanyId(), new BigDecimal(actor.getId()));
        return alias;

    }

    @Transactional
    public Optional<Alias> update(int aliasId, Alias changedAlias, InttraPrincipal actor) {

        Optional<Alias> oldAlias = participantAliasMercuryService.getAliasById(aliasId);

        changedAlias.setLastModifiedBy(actor.calcFullName());
        changedAlias.setId(aliasId);
        Optional<Alias> alias = participantAliasMercuryService.update(changedAlias);

        if (oldAlias.isPresent() && alias.isPresent()) {
            // todo: passing NETWORK user id to LEGACY. need to hardcode user id in legacy.
            participantAliasInttraService.update(oldAlias.get(), alias.get(), actor.getId());
        }
        return alias;
    }

    @Transactional
    public void delete(int aliasId, InttraPrincipal actor) {

        Optional<Alias> oldAlias = participantAliasMercuryService.getAliasById(aliasId);
        participantAliasMercuryService.delete(aliasId);

        // todo: passing NETWORK user id to LEGACY. need to hardcode user id in legacy.
        oldAlias.ifPresent(alias -> participantAliasInttraService.delete(alias, actor.getId()));
    }
}
