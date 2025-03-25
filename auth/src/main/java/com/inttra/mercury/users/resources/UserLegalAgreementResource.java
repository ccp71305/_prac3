package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserLegalAgreement;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;


import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Singleton
@Path("users/{userId}/legalagreement")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserLegalAgreementResource {

    public static final String LATEST_LEGAL = "LatestLegal";
    public static final String CACHE_FAILURE_ERROR = "Cache Failure";
    public static final String E2_PROXY_ENABLED_MESSAGE = "Access Denied";
    private final UserDao persistenceLayer;
    private final PTUIUserService ptuiUserService;
    private final UIConfigurationService uiConfigurationService;
    LoadingCache<String, Integer> cache;

    @Inject
    public UserLegalAgreementResource(UserDao persistenceLayer, LegalAgreementDao legalAgreementDao, PTUIUserService ptuiUserService, UIConfigurationService uiConfigurationService) {
        this.persistenceLayer = persistenceLayer;
        this.ptuiUserService = ptuiUserService;
        this.uiConfigurationService = uiConfigurationService;

        cache = CacheBuilder.newBuilder()
                            .expireAfterWrite(5, TimeUnit.MINUTES)
                            .build(
                                new CacheLoader<String, Integer>() {
                                    @Override
                                    public Integer load(String key) {
                                        LegalAgreement latestLegalAgreement = legalAgreementDao.getLatestLegalAgreement();
                                        return latestLegalAgreement.getId();
                                    }
                                }
                            );
    }

    @POST
    @Timed
    public void addUserLegalAgreement(@PathParam("userId") int userId, UserLegalAgreement userLegalAgreement) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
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
        PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);
        if (ptuiUserDetails == null) {
            User user = persistenceLayer.getUserById(userId);
            if (user == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            } else {
                if (user.getLastLegalAgreementId() == 0 || !(user.getLastLegalAgreementId() == getLatestLegalAgreement())) {
                    throw new WebApplicationException(Response.Status.NOT_FOUND);
                }
                return UserLegalAgreement.builder().lastLegalAgreementId(user.getLastLegalAgreementId()).build();
            }
        } else {
            if (ptuiUserDetails.getLastLegalAgreementId() == 0 || !(ptuiUserDetails.getLastLegalAgreementId() == getLatestLegalAgreement())) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            return UserLegalAgreement.builder().lastLegalAgreementId(ptuiUserDetails.getLastLegalAgreementId()).build();
        }
    }

    private Integer getLatestLegalAgreement() {
        try {
            return cache.get(LATEST_LEGAL);
        } catch (ExecutionException e) {
            throw new WebApplicationException(CACHE_FAILURE_ERROR, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }
}
