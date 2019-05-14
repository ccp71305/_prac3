package com.inttra.mercury.common.networkservices.alias;

import com.inttra.mercury.common.networkservices.alias.model.Alias;

import java.util.Optional;

public interface ParticipantsAliasService {

    Optional<Alias> getByAliasName(String aliasName, int aliasOwnerId);

    Optional<Alias> getByParticipantId(int participantId, int aliasOwnerId);
}
