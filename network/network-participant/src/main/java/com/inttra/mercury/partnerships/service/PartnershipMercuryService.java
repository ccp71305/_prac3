package com.inttra.mercury.partnerships.service;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.persistence.PartnershipDao;

import java.util.List;

public class PartnershipMercuryService {

    private final PartnershipDao partnershipDao;

    @Inject
    public PartnershipMercuryService(PartnershipDao partnershipDao) {
        this.partnershipDao = partnershipDao;
    }

    public List<Partnership> addParticipantPartnerships(InttraPrincipal principal, List<Partnership> partnerships) {
        return partnershipDao.addParticipantPartnerships(principal, partnerships);
    }

    public void deleteParticipantPartnerships(Partnership partnership) {
        partnershipDao.deleteParticipantPartnerships(partnership);
    }
}
