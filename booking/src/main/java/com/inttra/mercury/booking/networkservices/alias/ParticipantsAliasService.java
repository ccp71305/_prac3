package com.inttra.mercury.booking.networkservices.alias;

import com.inttra.mercury.booking.networkservices.alias.model.Alias;

import java.util.List;
import java.util.Optional;

public interface ParticipantsAliasService {

    Optional<List<Alias>> getByAliasName(String aliasName, int aliasOwnerId);

    Optional<Alias> getByParticipantId(int participantId, int aliasOwnerId);
}
