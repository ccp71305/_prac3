package com.inttra.mercury.user.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.model.CookieConsentAttributeType;
import com.inttra.mercury.user.model.ValidateResponse;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.service.UserService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.Map;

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

    @POST
    @Path("/create")
    @RolesAllowed({"NETWORK_ADMIN", "REGISTRATION_ADMIN"})
    public User createUser(@Context SecurityContext securityContext, @NotNull User newUser, @NotNull @HeaderParam("Authorization") String authorization) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return userService.createUser(loggedInUser, newUser, authorization);
    }

    @POST
    @Path("/sso/create")
    @RolesAllowed({"SSO_ADMIN"})
    public User createSSOUser(@Context SecurityContext securityContext, @NotNull User newUser, @NotNull @HeaderParam("Authorization") String authorization) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return userService.createSSOUser(loggedInUser, newUser, authorization);
    }

    @GET
    @Timed
    @Path("/{userId}")
    public User getUser(@Context SecurityContext securityContext, @PathParam("userId") Integer userId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return userService.getUser(loggedInUser, userId);
    }

    @POST
    @Timed
    @Path("/linkeduser")
    @RolesAllowed({"SSO_ADMIN"})
    public LinkedUser addLinkedUser(@Context SecurityContext securityContext, @Valid @NotNull LinkedUser linkedUser) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        if(linkedUser.getId() > 0) { // Update flow
            return userService.updateLinkedUser(loggedInUser, linkedUser);
        }
        else {
            return userService.addLinkedUser(loggedInUser, linkedUser.getUserId(), linkedUser.getLinkedUserId());
        }
    }

    @DELETE
    @Timed
    @Path("/linkeduser")
    @RolesAllowed({"SSO_ADMIN"})
    public void deleteLinkedUser(int id) {
        userService.deleteLinkedUser(id);
    }

    @GET
    @Timed
    @Path("/linkeduser")
    public LinkedUser getLinkedUserById(int id) {
        return userService.getLinkedUserById(id);
    }

    @PUT
    @Timed
    @Path("/paycargolegal/{status}")
    public boolean updatePayCargoLegal(@Context SecurityContext securityContext, @PathParam("status") LegalAgreementStatus status) {
        User user = (User) securityContext.getUserPrincipal();
        return userService.updatePayCargoLegal(user, status==LegalAgreementStatus.accepted);
    }

    @POST
    @Timed
    @Path("/cookieconsent/{userId}")
    public void upsertCookieConsent(@Context SecurityContext securityContext, @Valid @Positive @PathParam("userId") int userId,
                                    @NotEmpty Map<CookieConsentAttributeType, Object> consentAttributes) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        userService.upsertCookieConsentAttributes(inttraPrincipal, userId, consentAttributes);
    }

    @GET
    @Timed
    @Path("/cookieconsent/{userId}")
    public Map<CookieConsentAttributeType, Object> getCookieConsent(@Context SecurityContext securityContext, @Valid @Positive @PathParam("userId") int userId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return userService.getCookieConsentAttributes(inttraPrincipal, userId);
    }
}
