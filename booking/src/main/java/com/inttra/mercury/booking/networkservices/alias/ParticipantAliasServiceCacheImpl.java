package com.inttra.mercury.booking.networkservices.alias;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;

import java.util.Optional;

@Singleton
public class ParticipantAliasServiceCacheImpl implements ParticipantsAliasService {

    private ParticipantsAliasServiceImp participantsAliasService;

    @Inject
    public ParticipantAliasServiceCacheImpl(ParticipantsAliasServiceImp participantsAliasService) {
        this.participantsAliasService = participantsAliasService;
    }


    @Override
    public Optional<Alias> getByAliasName(String aliasName, int aliasOwnerId) {
        //TODO : cache impl
        return participantsAliasService.getByAliasName(aliasName, aliasOwnerId);
    }

    @Override
    public Optional<Alias> getByParticipantId(int participantId, int ownerId) {
        // TODO: cache impl
        return participantsAliasService.getByParticipantId(participantId, ownerId);
    }
}
