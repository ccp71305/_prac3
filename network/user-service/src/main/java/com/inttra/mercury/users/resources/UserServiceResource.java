package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.users.service.UserService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/userservice")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class UserServiceResource {

    private UserService userService;

    @Inject
    public UserServiceResource(UserService userService) {
        this.userService = userService;
    }

    @GET
    @Path("/usercompany")
    @Timed
    public String getInttraCompanyIdForLogin(@QueryParam("loginName") String loginName) {
        return userService.getInttraCompanyIdForUserLogin(loginName);
    }
}
