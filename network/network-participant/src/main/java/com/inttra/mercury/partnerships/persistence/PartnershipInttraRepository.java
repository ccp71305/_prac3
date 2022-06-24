package com.inttra.mercury.partnerships.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipInttraMapper;

public class PartnershipInttraRepository {

    private final PartnershipInttraMapper partnershipInttraMapper;

    @Inject
    public PartnershipInttraRepository(PartnershipInttraMapper partnershipInttraMapper) {
        this.partnershipInttraMapper = partnershipInttraMapper;
    }

    public void addPartnership(Integer modifiedUserId, Integer companyId, Integer partnerCompanyId) {
        partnershipInttraMapper.addPartnership(modifiedUserId, companyId, partnerCompanyId);
    }

    public void deletePartnership(Integer modifiedUserId, Integer companyId, Integer partnerCompanyId) {
        partnershipInttraMapper.deletePartnership(modifiedUserId, companyId, partnerCompanyId);
    }
}
