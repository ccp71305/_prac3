package com.inttra.mercury.partnerships.service;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.partnerships.model.Partnership;
import org.mybatis.guice.transactional.Transactional;

import java.util.List;

public class PartnershipService {

    private final PartnershipMercuryService partnershipMercuryService;
    private final PartnershipInttraService partnershipInttraService;

    @Inject
    public PartnershipService(
            PartnershipMercuryService partnershipMercuryService,
            PartnershipInttraService partnershipInttraService) {
        this.partnershipMercuryService = partnershipMercuryService;
        this.partnershipInttraService = partnershipInttraService;
    }

    @Transactional
    public List<Partnership> addParticipantPartnerships(InttraPrincipal principal, List<Partnership> partnerships) {

        List<Partnership> partnershipAdded = partnershipMercuryService.addParticipantPartnerships(principal, partnerships);
        partnershipInttraService.addParticipantPartnerships(principal.getLegacyId(), partnerships);

        return partnershipAdded;
    }

    @Transactional
    public void deleteParticipantPartnerships(InttraPrincipal principal, Partnership partnership) {
        partnershipMercuryService.deleteParticipantPartnerships(partnership);
        partnershipInttraService.deleteParticipantPartnerships(principal.getLegacyId(), partnership);
    }
}
