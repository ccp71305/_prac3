package com.inttra.mercury.alias.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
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
    public Optional<Alias> create(Alias newAlias, InttraPrincipal actor, User user) {

        newAlias.setLastModifiedBy(actor.calcFullName());
        Optional<Alias> alias = participantAliasMercuryService.create(newAlias);

        participantAliasInttraService.create(newAlias, actor.getCompanyId(), BigDecimal.valueOf(user.getLegacyUserId()));
        return alias;

    }

    @Transactional
    public Optional<Alias> update(int aliasId, Alias changedAlias, InttraPrincipal actor, User user) {

        Optional<Alias> oldAlias = participantAliasMercuryService.getAliasById(aliasId);

        changedAlias.setLastModifiedBy(actor.calcFullName());
        changedAlias.setId(aliasId);
        Optional<Alias> alias = participantAliasMercuryService.update(changedAlias);

        if (oldAlias.isPresent() && alias.isPresent()) {
            participantAliasInttraService.update(oldAlias.get(), alias.get(), BigDecimal.valueOf(user.getLegacyUserId()));
        }
        return alias;
    }

    @Transactional
    public void delete(int aliasId, User user) {

        Optional<Alias> oldAlias = participantAliasMercuryService.getAliasById(aliasId);
        participantAliasMercuryService.delete(aliasId);

        oldAlias.ifPresent(alias -> participantAliasInttraService.delete(alias, BigDecimal.valueOf(user.getLegacyUserId())));
    }
}
