package com.inttra.mercury.booking.networkservices.alias;

import com.inttra.mercury.booking.model.Common.Artifacts.Alias;

import java.util.Optional;

public interface ParticipantsAliasService {

    Optional<Alias> getByParticipantId(String aliasId, int participantId);

}