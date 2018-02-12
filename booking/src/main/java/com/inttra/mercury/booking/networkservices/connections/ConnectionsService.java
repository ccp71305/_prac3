package com.inttra.mercury.booking.networkservices.connections;

import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.model.ModuleType;

import java.util.Map;
import java.util.Set;

public interface ConnectionsService {

    Map<Integer, Boolean> verify(Integer globalParticipantId,
                                 ConnectionType connectionType,
                                 ModuleType moduleType,
                                 Set<Integer> idsToVerify);

}
