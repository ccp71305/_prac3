package com.inttra.mercury.user.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.user.model.ValidateResponse;
import com.inttra.mercury.user.service.UserService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/user")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class UserResource {

    private UserService userService;

    @Inject
    public UserResource(UserService userService) {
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

    @GET
    @Path("/registration/validate-email/{emailaddress}")
    public ValidateResponse validateEmailAddress(@PathParam("emailaddress") String emailaddress) {
        return ValidateResponse.builder().propertyToValidate("EmailAddress")
                .isValid(userService.validateUserEmailAddress(emailaddress) && !userService.emailAddressExists(emailaddress))
                .build();
    }

}
