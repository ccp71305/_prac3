package com.inttra.mercury.partnerships.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipMapper;

import java.util.List;

public class PartnershipDao {

    private final PartnershipMapper partnershipMapper;

    @Inject
    public PartnershipDao(PartnershipMapper partnershipMapper) {
        this.partnershipMapper = partnershipMapper;
    }

    public List<Partnership> getPartnerships(Integer sourceParticipantId) {
        return partnershipMapper.select(sourceParticipantId);
    }

}
