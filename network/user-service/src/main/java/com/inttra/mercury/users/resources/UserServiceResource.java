package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.users.service.UserService;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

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
        if(Strings.isNullOrEmpty(loginName)){
            throw new BadRequestException("loginName cannot be null");
        }
        String inttraCompanyId = userService.getInttraCompanyIdForUserLogin(loginName);
        if (Strings.isNullOrEmpty(inttraCompanyId)) {
            throw new NotFoundException("No inttracompany found for loginname " + loginName);
        }

        return inttraCompanyId;
    }
}
