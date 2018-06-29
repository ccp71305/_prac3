package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import com.inttra.mercury.users.model.UserLegalAgreement;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Singleton
@Path("users/{userId}/legalagreement")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserLegalAgreementResource {

    private final UserDao persistenceLayer;
    private final LegalAgreementDao legalAgreementDao;
    private final PTUIUserService ptuiUserService;

    @Inject
    public UserLegalAgreementResource(ApplicationConfiguration applicationConfiguration,
                        UserDao persistenceLayer, LegalAgreementDao legalAgreementDao, PTUIUserService ptuiUserService) {
        this.persistenceLayer = persistenceLayer;
        this.legalAgreementDao = legalAgreementDao;
        this.ptuiUserService = ptuiUserService;
    }

    @POST
    @Timed
    public void addUserLegalAgreement(@PathParam("userId") int userId, UserLegalAgreement userLegalAgreement) {
        User user = persistenceLayer.getUserById(userId);

        if (user == null) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);
            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            } else {
                ptuiUserService.updateUserLegalAgreement(PTUIUserDetails.builder().userId(userId).lastLegalAgreementId(userLegalAgreement.getLastLegalAgreementId()).build());
            }
        } else {
            persistenceLayer.updateUserLegalAgreement(User.builder().userId(userId).lastLegalAgreementId(userLegalAgreement.getLastLegalAgreementId()).build());
        }
    }

    @GET
    @Timed
    public UserLegalAgreement getUserLegalAgreement(@PathParam("userId") int userId) {
        User user = persistenceLayer.getUserById(userId);

        if (user == null) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);
            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            } else {
                if (ptuiUserDetails.getLastLegalAgreementId() == 0) {
                    throw new WebApplicationException(Response.Status.NOT_FOUND);
                }
                return UserLegalAgreement.builder()
                        .lastLegalAgreementId(ptuiUserDetails.getLastLegalAgreementId())
                        .lastLegalAgreementDate(ptuiUserDetails.getLastLegalAgreementDate())
                        .build();
            }
        } else {
            if (user.getLastLegalAgreementId() == 0) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            return UserLegalAgreement.builder()
                    .lastLegalAgreementId(user.getLastLegalAgreementId())
                    .lastLegalAgreementDate(user.getLastLegalAgreementDate())
                    .build();
        }
    }

    @GET
    @Timed
    @Path("/checkLatest")
    public UserLegalAgreement validateLatestUserLegalAgreement(@PathParam("userId") int userId) {
        LegalAgreement latestLegalAgreement = legalAgreementDao.getLatestLegalAgreement();

        User user = persistenceLayer.getUserById(userId);
        if (user == null) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);
            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            } else {
                if (ptuiUserDetails.getLastLegalAgreementId() == 0 || !(ptuiUserDetails.getLastLegalAgreementId() == latestLegalAgreement.getId())) {
                    throw new WebApplicationException(Response.Status.NOT_FOUND);
                }
                return UserLegalAgreement.builder().lastLegalAgreementId(ptuiUserDetails.getLastLegalAgreementId()).build();
            }
        } else {
            if (user.getLastLegalAgreementId() == 0 || !(user.getLastLegalAgreementId() == latestLegalAgreement.getId())) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            return UserLegalAgreement.builder().lastLegalAgreementId(user.getLastLegalAgreementId()).build();
        }
    }
}
