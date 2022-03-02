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

        participantAliasInttraService.create(newAlias, actor.getCompanyId(), getLegacyUserId(actor));
        return alias;

    }

    @Transactional
    public Optional<Alias> update(int aliasId, Alias changedAlias, InttraPrincipal actor) {

        Optional<Alias> oldAlias = participantAliasMercuryService.getAliasById(aliasId);

        changedAlias.setLastModifiedBy(actor.calcFullName());
        changedAlias.setId(aliasId);
        Optional<Alias> alias = participantAliasMercuryService.update(changedAlias);

        if (oldAlias.isPresent() && alias.isPresent()) {
            participantAliasInttraService.update(oldAlias.get(), alias.get(), getLegacyUserId(actor));
        }
        return alias;
    }

    @Transactional
    public void delete(int aliasId, InttraPrincipal user) {

        Optional<Alias> oldAlias = participantAliasMercuryService.getAliasById(aliasId);
        participantAliasMercuryService.delete(aliasId);

        oldAlias.ifPresent(alias -> participantAliasInttraService.delete(alias, getLegacyUserId(user)));
    }

    private BigDecimal getLegacyUserId(InttraPrincipal actor) {
        if (actor.getLegacyId() != null) {
            return BigDecimal.valueOf(actor.getLegacyId());
        }
        return new BigDecimal(actor.getId());
    }
}
