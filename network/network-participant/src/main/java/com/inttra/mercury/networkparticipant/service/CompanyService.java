package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Date;

@Slf4j
public class CompanyService {

    private InttraCompanyService inttraCompanyService;
    private MercuryCompanyService mercuryCompanyService;
    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_INACTIVE = "Inactive";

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
    public NetworkParticipant updateCompanyStatus(Integer networkparticipantid, InttraPrincipal inttraPrincipal, String status) {
        try {
            if (status == null || status.isEmpty()) {
                throw new WebApplicationException("Status is required.", Response.Status.BAD_REQUEST);
            }
            if (!(status.equalsIgnoreCase(STATUS_ACTIVE) || status.equalsIgnoreCase(STATUS_INACTIVE))) {
                throw new WebApplicationException(String.format("Invalid value for Status: %s", status), Response.Status.BAD_REQUEST);
            }
            NetworkParticipant networkParticipant = mercuryCompanyService.updateCompanyStatus(networkparticipantid, inttraPrincipal, status);
            inttraCompanyService.updateCompanyStatus(networkParticipant.getInttraCompanyId(), inttraPrincipal, status);
            return networkParticipant;
        } catch (Exception ex) {
            log.error("Error during company status update.", ex);
            throw ex;
        }
    }

    @Transactional
    public Address updateCompanyAddress(Address address, Integer networkParticipantId, InttraPrincipal inttraPrincipal) {

        if (address != null && networkParticipantId != null) {
            address.setLastModifiedDateUtc(new Date());
            address.setLastModifiedBy(inttraPrincipal.getId());

            Address updatedAddress = mercuryCompanyService.updateCompanyAddress(address, networkParticipantId);
            NetworkParticipant np = mercuryCompanyService.getNetworkParticipantById(networkParticipantId);

            inttraCompanyService.updateCompanyAddress(address, np.getInttraCompanyId());
            return updatedAddress;
        }
        throw new WebApplicationException(Response.Status.BAD_REQUEST);
    }
}
