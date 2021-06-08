package com.inttra.mercury.visibility.common.networkservices.participant;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;

import java.util.List;

@ImplementedBy(ParticipantAliasServiceImpl.class)
public interface ParticipantAliasService {
    List<Alias> getByAliasName(String aliasName, int aliasOwnerId);
    Alias getByParticipantId(int participantId, int aliasOwnerId);
}
