package com.inttra.mercury.compliance.services;

import com.google.inject.Inject;
import com.inttra.mercury.compliance.model.ComplianceListScreenRequest;
import com.inttra.mercury.compliance.model.ComplianceListScreenResponse;
import com.inttra.mercury.compliance.model.Party;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import com.inttra.mercury.xlog.service.XlogService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ComplianceService {

    private XlogService xlogService;
    private RestrictedPartyScreeningService rpsService;

    @Inject
    public ComplianceService(RestrictedPartyScreeningService rpsService, XlogService xlogService){
        this.xlogService = xlogService;
        this.rpsService = rpsService;
    }

    public ComplianceListScreenResponse doCompliance(ComplianceListScreenRequest complianceListScreenRequest) {

    }


    private PartnerOutboundResponse validateParty(Party party) {

    }

    private PartnerInboundRequest getPartnerInboundRequest(Party party) {

    }

    private Long getInttraCompanyId(String registrationId) {

    }
}
