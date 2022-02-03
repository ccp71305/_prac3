package com.inttra.mercury.booking.networkservices.partnerships;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;

import java.util.List;

public interface PartnershipService {
    List<NetworkParticipant> getPartnershipParticipants(Integer sourceParticipantId);    
}
