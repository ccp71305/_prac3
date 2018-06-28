package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Singleton
@Path("/users/ofac")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserOfacResource {

    private final UserDao persistenceLayer;

    @Inject
    public UserOfacResource(ApplicationConfiguration applicationConfiguration, UserDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    @GET
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<UserOfacStatus> getUserOfacStatus() {
        return persistenceLayer.getUserOfacStatus();
    }

}
