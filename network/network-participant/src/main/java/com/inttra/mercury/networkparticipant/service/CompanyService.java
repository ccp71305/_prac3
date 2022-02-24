package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import javax.ws.rs.core.SecurityContext;

@Slf4j
public class CompanyService {

    private InttraCompanyService inttraCompanyService;
    private MercuryCompanyService mercuryCompanyService;

    @Inject
    public CompanyService(InttraCompanyService inttraCompanyService, MercuryCompanyService mercuryCompanyService) {
        this.inttraCompanyService = inttraCompanyService;
        this.mercuryCompanyService = mercuryCompanyService;
    }

    public long getNextInttraCompanyId() {
        return inttraCompanyService.getNextInttraCompanyId();
    }

    @Transactional
    public void createCompany(InttraPrincipal loggedInUser, CompanyCreationRequest companyCreationRequest) {

        /**\
         * For Transactional purposes, Always start in the below order
         * 1. Create Network participant in Networks
         * 2. Create Company in Oracle
         *
         * if NP fails -> NP will be rolled back
         * If Oracle fails -> Oracle  + NP will be rolled back.
         */
        try {
            mercuryCompanyService.createNetworkParticipant(loggedInUser, companyCreationRequest);
            inttraCompanyService.createInttraCompany(loggedInUser, companyCreationRequest);
        }
        catch (Exception ex) {
            log.error("Error during company creation." , ex);
            throw ex;
        }
    }

    @Transactional
    public void updateCompanyStatus(Integer inttraCompanyId, SecurityContext securityContext, String status) {
        try {
            mercuryCompanyService.updateCompanyStatus(inttraCompanyId,securityContext,status);
            inttraCompanyService.updateCompanyStatus(inttraCompanyId,securityContext,status);
        }
        catch (Exception ex) {
            log.error("Error during company status update." , ex);
            throw ex;
        }
    }
}
