package com.inttra.mercury.booking.networkservices.participantaddon;

import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;

import java.util.List;

public interface ParticipantAddOnService {

    List<ParticipantAddOn> getParticipantAddOn(Integer inttraCompanyId, String addOnType);

}
