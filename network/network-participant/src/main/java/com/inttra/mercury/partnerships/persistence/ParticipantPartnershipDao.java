package com.inttra.mercury.partnerships.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.partnerships.model.ParticipantPartnership;
import com.inttra.mercury.partnerships.persistence.mapper.ParticipantPartnershipMapper;

import java.util.List;

public class ParticipantPartnershipDao {

    private final ParticipantPartnershipMapper participantPartnershipMapper;

    @Inject
    public ParticipantPartnershipDao(ParticipantPartnershipMapper participantPartnershipMapper) {
        this.participantPartnershipMapper = participantPartnershipMapper;
    }

    public List<ParticipantPartnership> getPartnerships(Integer sourceParticipantId) {
        return participantPartnershipMapper.select(sourceParticipantId);
    }

}
