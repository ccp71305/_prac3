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

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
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
    @RolesAllowed({"USER_MGMT_ADMIN", "REGISTRATION_ADMIN"})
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
