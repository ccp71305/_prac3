package com.inttra.mercury.partnerships.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipMapper;
import org.mybatis.guice.transactional.Transactional;

import java.util.ArrayList;
import java.util.Date;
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

    public List<Partnership> getPartnershipDetails(Integer sourceParticipantId) {
        return partnershipMapper.selectDetail(sourceParticipantId);
    }

    @Transactional
    public List<Partnership> addParticipantPartnerships(InttraPrincipal loggedInUser, List<Partnership> partnerships) {
        List<Partnership> results = new ArrayList<>();
        partnerships.forEach(partnership -> {
            if (partnershipMapper.checkPartnershipExists(partnership) == 0) {
                partnership.setLastModifiedDateUtc(new Date());
                partnership.setLastModifiedBy(loggedInUser.getId());
                partnershipMapper.addParticipantPartnership(partnership);
                results.add(partnership);
            }
        });
        return results;
    }

    public void deleteParticipantPartnerships(Partnership partnership) {
        partnershipMapper.deleteParticipantPartnership(partnership);
    }
}
