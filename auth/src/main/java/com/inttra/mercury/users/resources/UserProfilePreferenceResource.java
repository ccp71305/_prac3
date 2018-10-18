package com.inttra.mercury.users.resources;


import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.persistence.mapper.aurora.UserProfilePreferencesMapper;
import com.inttra.mercury.users.model.*;
import com.inttra.mercury.users.service.UserProfilePreferencesService;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;



@Singleton
@Path("/users/preferences/profile")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserProfilePreferenceResource {

    private final UserProfilePreferencesMapper sharedLoginPreferenceDao;
    private final UserProfilePreferencesService sharedLoginPreferenceService;
    public static final String ALREADY_EXISTS_ERROR_MESSAGE = "Preference Already Exists";


    @Inject
    public UserProfilePreferenceResource(UserProfilePreferencesService argService, UserProfilePreferencesMapper argDao){
        sharedLoginPreferenceDao = argDao;
        sharedLoginPreferenceService = argService;
    }


    @GET
    @Timed
    public UserProfilePreference getPreference(@Context SecurityContext securityContext){
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        int userId = Integer.parseInt(loggedInUser.getId());
        UserProfilePreference preference = sharedLoginPreferenceService.select(userId);
        if (null==preference){
            DateTime dt = new DateTime(DateTimeZone.UTC);
            preference = UserProfilePreference.builder().
                    userId(Integer.parseInt(loggedInUser.getId())).
                    companyInfoPreference(false).
                    inttraEntitlementPreference(false).
                    userInfoPreference(false).
                    createdDate(dt.toDate()).
                    lastModifiedDate(dt.toDate()).build();
            sharedLoginPreferenceService.create(preference);
            log.info("successfully added shared login preferences for userid" + loggedInUser.getId());

        }
        return preference;
    }

    @POST
    @Timed
    public UserProfilePreference add(@Context SecurityContext securityContext, UserProfilePreference preference) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        int userId = Integer.parseInt(loggedInUser.getId());
        log.info("Adding shared login preferences for userid" + loggedInUser.getId());
        UserProfilePreference preferenceOld = sharedLoginPreferenceService.select(userId);
        if (null==preferenceOld) {
            preference.setUserId(Integer.parseInt(loggedInUser.getId()));
            DateTime dt = new DateTime(DateTimeZone.UTC);
            preference.setCreatedDate(dt.toDate());
            preference.setLastModifiedDate(dt.toDate());
            sharedLoginPreferenceService.create(preference);
            log.info("successfully added shared login preferences for userid" + loggedInUser.getId());
            return preference;
        }
        else
            throw new WebApplicationException(Response.Status.FORBIDDEN);
    }

    @PUT
    @Timed
    public UserProfilePreference update(@Context SecurityContext securityContext, UserProfilePreference preference) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        int userId = Integer.parseInt(loggedInUser.getId());
        log.info("Updating shared login preferences for userid" + loggedInUser.getId());
        UserProfilePreference preferenceOld = sharedLoginPreferenceService.select(userId);
        if (null==preferenceOld)
            throw new WebApplicationException(Response.Status.FORBIDDEN);
                else {
                    preference.setUserId(userId);
                    DateTime dt = new DateTime(DateTimeZone.UTC);
                    preference.setLastModifiedDate(dt.toDate());
                    sharedLoginPreferenceService.update(preference);
                    log.info("successfully updated shared login preferences for userid" + loggedInUser.getId());
                    return preference;
                }
    }
}
