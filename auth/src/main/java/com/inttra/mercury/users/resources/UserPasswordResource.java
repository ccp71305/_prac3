package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.misc.AuthHelper;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import java.util.List;

/**
 * Resource for User Management
 */
@Singleton
@Path("/users/password")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserPasswordResource {
    public static final String USER_STATUS_ACTIVE = "ACTIVE";
    private static final String USER_STATUS_LOCKED_OUT = "LOCKED_OUT";
    public static final String ONE_TIME_USE = "OneTimeUse";
    public static final String CFAST_ENTITLEMENT = "ContainerAllocationManagement";
    public static final int INTTRA_COMPANY_ID = 1000;
    public static final String E2_PROXY_ENABLED_MESSAGE = "Access Denied";


    private final UserService userService;
    private final TokenService tokenService;
    private final EmailSender emailSender;
    private final String resetPasswordLink;
    private final String resetPasswordLinkExpiryDays;
    private final String userMgmtCommEmailAddress;
    private final int resetTokenTTLSeconds;
    private final PTUIUserService ptuiUserService;
    private final UIConfigurationService uiConfigurationService;
    private final String shipLandingPage;

    @Inject
    public UserPasswordResource(ApplicationConfiguration applicationConfiguration, UserService userService,
                                TokenService tokenService, EmailSender emailSender,
                                PTUIUserService ptuiUserService, UIConfigurationService uiConfigurationService) {
        this.userService = userService;
        this.tokenService = tokenService;
        this.emailSender = emailSender;
        this.resetPasswordLink = applicationConfiguration.getSecurityResources().getResetPasswordUri();
        this.resetPasswordLinkExpiryDays = applicationConfiguration.getSecurityResources().getResetPasswordLinkExpiryDays();
        this.userMgmtCommEmailAddress = applicationConfiguration.getSecurityResources().getUserMgmtCommEmailAddress();
        this.shipLandingPage = applicationConfiguration.getSecurityResources().getLandingPage();
        this.resetTokenTTLSeconds = Integer.parseInt(resetPasswordLinkExpiryDays) * 24 * 60 * 60;
        this.ptuiUserService = ptuiUserService;
        this.uiConfigurationService = uiConfigurationService;
    }

    @POST
    @Timed
    @Path("/reset")
    public void resetPassword(@CookieParam("DOMAIN_SWITCH") String domainSwitch, User userReq){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            boolean domainSwitchFlag = (!Strings.isNullOrEmpty(domainSwitch) && Boolean.parseBoolean(domainSwitch)) ? true : false;

            if(Strings.isNullOrEmpty(userReq.getLoginName())) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            User user;
            try {
                user = userService.getUserByLogin(userReq.getLoginName());
            } catch (WebApplicationException wae) {
                if (wae.getResponse() != null
                        && wae.getResponse().getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                    // Return a generic success response for unknown users to prevent identity enumeration.
                    return;
                }
                log.error("Reset password request failed during user lookup", wae);
                // Intentionally mask lookup failures with a generic success response for this endpoint.
                return;
            } catch (Exception e) {
                log.error("Reset password request failed during user lookup", e);
                // Keep response uniform to avoid exposing account validity through error behavior.
                return;
            }

            if (user.getUserStatus().equals(USER_STATUS_ACTIVE) || user.getUserStatus().equals(USER_STATUS_LOCKED_OUT)) {
                try {
                    tokenService.invalidateActiveOTTForUser(user.getUserId());
                    Token token = tokenService.generateOneTimeToken(user, resetTokenTTLSeconds);

                    String resetPwdLink = resetPasswordLink
                            + "?token=" + token.getAccessToken()
                            + "&redirect_url=" + Base64.encodeBase64URLSafeString(shipLandingPage.getBytes())
                            + "&preferredLanguage=" + user.getPreferredLanguage()
                            + "&userName=" + Base64.encodeBase64URLSafeString(Strings.nullToEmpty(user.getLoginName()).getBytes());

                    // change reset password link based on domain switch flag
                    resetPwdLink = AuthHelper.prepUrlForDomainSwitch(resetPwdLink, domainSwitchFlag);

                    emailSender.sendResetPwdEmail(user.getFirstName(), user.getSurName(), user.getLoginName(),
                            user.getEmailAddress(), resetPwdLink, resetPasswordLinkExpiryDays + " days",
                            userMgmtCommEmailAddress, user.getPreferredLanguage());
                } catch (Exception e) {
                    log.error("Reset Password Failure for user: " + user.getLoginName(), e);
                }
            }
        }
    }

    @POST
    @Timed
    @Path("/change")
    public void changePassword(ChangePasswordRequest changePasswordRequest){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            changePasswordRequest.setNewPassword(Strings.nullToEmpty(changePasswordRequest.getNewPassword())); // set null to empty

            if (Strings.isNullOrEmpty(changePasswordRequest.getOldPassword())) {
                if (Strings.isNullOrEmpty(changePasswordRequest.getToken())) {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                } else {
                    Token tokenObj = tokenService.validateToken(changePasswordRequest.getToken());
                    if (tokenObj.getTokenExpiryType().equals(ONE_TIME_USE)) {
                        User user = userService.getUserById(tokenObj.getUserId());
                        changePasswordRequest.setLoginName(user.getLoginName());

                        // validate password
                        validatePassword(changePasswordRequest.getNewPassword(),  user);
                        if (user.isLegacyUser()) {
                            ptuiUserService.setPassword(changePasswordRequest);
                        } else {
                            userService.setPassword(changePasswordRequest);
                        }
                        tokenService.invalidateToken(changePasswordRequest.getToken());
                        emailSender.sendChangePwdConfirmationEmail(user.getFirstName(), user.getSurName(), user.getLoginName(), user.getEmailAddress(), userMgmtCommEmailAddress, user.getPreferredLanguage());
                    } else {
                        throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                    }
                }
            } else {
                if (Strings.isNullOrEmpty(changePasswordRequest.getLoginName())) {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                }
                User user = userService.getUserByLogin(changePasswordRequest.getLoginName());
                validatePassword(changePasswordRequest.getNewPassword(),  user);
                try {
                    if (user.isLegacyUser()) {
                        ptuiUserService.validateLogin(changePasswordRequest.getLoginName(), changePasswordRequest.getOldPassword());
                        ptuiUserService.setPassword(changePasswordRequest);
                    } else {
                        userService.validateUserLogin(changePasswordRequest.getLoginName(), changePasswordRequest.getOldPassword());
                        userService.setPassword(changePasswordRequest);
                    }
                } catch (WebApplicationException wae) {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                }

                emailSender.sendChangePwdConfirmationEmail(user.getFirstName(), user.getSurName(), user.getLoginName(), user.getEmailAddress(), userMgmtCommEmailAddress, user.getPreferredLanguage());
            }
        }
    }

    @POST
    @Timed
    @Path("/set")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void setPassword(@Context SecurityContext securityContext, ChangePasswordRequest changePasswordRequest){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            if (Strings.isNullOrEmpty(changePasswordRequest.getLoginName()) ||
                    Strings.isNullOrEmpty(changePasswordRequest.getNewPassword())) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            User user = userService.getUserByLogin(changePasswordRequest.getLoginName());
            validatePassword(changePasswordRequest.getNewPassword(),  user);
            verifyUserCompany(loggedInUser, user);

            if (user.isLegacyUser()) {
                ptuiUserService.setPassword(changePasswordRequest);
                ptuiUserService.unlockUser(changePasswordRequest.getLoginName());
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }
    }

    /***
     * Validate password, this endpoint is reserved for first time password validation only.
     * @param authRequest
     * @return
     */
    @POST
    @Timed
    @Path("/validate")
    public List<PasswordValidation> validatePassword(AuthRequest authRequest) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            if (authRequest == null) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            return userService.validatePassword(authRequest.getPassword(),  null);
        }
    }

    /***
     * Validate password reset, this endpoint is reserved for validating password during reset.
     * @param authRequest
     * @return
     */
    @POST
    @Timed
    @Path("/validate-reset")
    public List<PasswordValidation> validatePasswordReset(@Context SecurityContext context, AuthRequest authRequest) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
            if (authRequest == null || Strings.isNullOrEmpty(authRequest.getUsername()) || !(inttraPrincipal instanceof User)) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            User user = userService.getUserByLogin(authRequest.getUsername());
            if(!userService.isLoggedInUserSameAsUserToManage(inttraPrincipal, user)) {
                throw new ForbiddenException("Logged In User is not allowed to change the password for this user.");
            }
            return userService.validatePassword(authRequest.getPassword(),  user);
        }
    }

    private void verifyUserCompany(InttraPrincipal loggedInUser, User user) {
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)) && (!loggedInUser.getCompanyId().equals(user.getCompanyId()))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    private void validatePassword(String newPassword,  User recipientUser)  {
        List<PasswordValidation> passwordValidations = userService.validatePassword(newPassword, recipientUser);
        if(passwordValidations != null && !passwordValidations.stream().allMatch(PasswordValidation::isValidationStatus))  {
            throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST).entity(passwordValidations).build());
        }
    }

}
