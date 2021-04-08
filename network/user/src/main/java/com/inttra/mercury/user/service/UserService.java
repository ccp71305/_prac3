package com.inttra.mercury.user.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.client.AuthClient;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.user.service.email.EmailSender;
import com.inttra.mercury.user.service.rps.UserComplianceService;
import com.inttra.mercury.user.utils.EmailValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.mybatis.guice.transactional.Transactional;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class UserService {

    public static final List<String> EMAIL_TEMPLATE_LIST = Arrays.asList("ActivateUserEmailTemplate.json", "ChangePasswordConfirmationEmailTemplate.json",
            "MigrateUserEmailTemplate.json", "MigrationConfirmationEmailTemplate.json", "ResetPasswordEmailTemplate.json");

    public static final int INTTRA_COMPANY_ID = 1000;
    public static final String USER_ALREADY_EXISTS_ERROR_MESSAGE = "User Already Exists";
    public static final String MISSING_COMPANY_ID_ERROR_MESSAGE = "Missing Company Id";
    public static final String EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Email Address should be valid";
    public static final String SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Secondary Email should be valid";
    public static final String MISSING_USER_NAME = "Missing User's First or Sur Name";
    public static final String IDP_PROVIDER_INTTRA = "INTTRA";
    public static final String NEW_USER = "New";
    private EmailValidator emailValidator;
    private MercuryUserService mercuryUserService;
    private InttraUserService inttraUserService;
    private AuthClient authClient;
    private SecurityResources securityResources;
    private EmailSender emailSender;
    private UserComplianceService userComplianceService;

    @Inject
    public UserService(MercuryUserService mercuryUserService,
                       InttraUserService inttraUserService,
                       EmailValidator emailValidator,
                       EmailSender emailSender,
                       AuthClient authClient,
                       ApplicationConfiguration applicationConfiguration,
                       UserComplianceService userComplianceService) {
        this.mercuryUserService = mercuryUserService;
        this.inttraUserService = inttraUserService;
        this.emailValidator = emailValidator;
        this.authClient = authClient;
        this.securityResources = applicationConfiguration.getSecurityResources();
        this.emailSender = emailSender;
        this.userComplianceService = userComplianceService;
    }

    public User createUser(InttraPrincipal inttraPrincipal, User user, String token) {
        verifyUserCompany(inttraPrincipal, user);

        //prep user
        if (Strings.isNullOrEmpty(user.getIdpProvider())) {
            user.setIdpProvider(IDP_PROVIDER_INTTRA);
        }
        user.setUserType(NEW_USER);
        user.setCreatedBy(inttraPrincipal.getId());
        validateUserBeforeAdd(user);
        User newUser = createUser(inttraPrincipal, user);
        if(userComplianceService.doCompliance(user)) {
            sendActivationEmail(user, token);
        }
        return newUser;
    }

    private void sendActivationEmail(User newUser, String token) {
        if(!IDP_PROVIDER_INTTRA.equals(newUser.getIdpProvider())) {
            return;
        }

        Token oneTimeToken = getOneTimeTokenForUser(newUser.getUserId().toString(), token);
        String activationLink = securityResources.getResetPasswordUri() + "?token=" + oneTimeToken.getAccessToken()
                + "&activate=true" + "&redirect_url=" + Base64.encodeBase64URLSafeString(securityResources.getLandingPage().getBytes())
                + "&preferredLanguage=" + newUser.getPreferredLanguage();
        emailSender.sendUserActivationEmail(newUser.getFirstName(), newUser.getSurName(), newUser.getLoginName(),
                newUser.getEmailAddress(), activationLink, securityResources.getResetPasswordLinkExpiryDays() + " days",
                securityResources.getUserMgmtCommEmailAddress(), newUser.getPreferredLanguage());
    }

    private Token getOneTimeTokenForUser(String userId, String authorization) {

        try {
            return authClient.getOneTimeToken(authorization, userId);
        }
        catch (Exception ex) {
            log.error("Error while generating one time token for user: " + userId, ex);
            throw new RuntimeException(ex);
        }
    }

    @Transactional
    private User createUser(InttraPrincipal inttraPrincipal, User user) {
        /**
         * Skip usercreation in legacy if its legacy userId is provided (Already created).
         */
        if(user.getLegacyUserId() == null || user.getLegacyUserId() == 0) {
            User userInLegacy = inttraUserService.createUser(user);
            user.setLegacyUserId(userInLegacy.getLegacyUserId());
        }
        return mercuryUserService.createUser(inttraPrincipal, user);
    }


    public String getInttraCompanyIdForUserLogin(String loginName) {
        return mercuryUserService.getInttraCompanyIdForUserLogin(loginName);
    }

    public boolean validateUserEmailAddress(String emailAddress) {
        return emailValidator.validate(emailAddress);
    }

    public boolean emailAddressExists(String emailAddress) {
        return mercuryUserService.emailAddressExists(emailAddress);
    }

    public void validateUserBeforeAdd(User user) {
        if (Strings.isNullOrEmpty(Strings.nullToEmpty(user.getLoginName()).trim())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (mercuryUserService.checkLoginExists(user.getLoginName())) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
        }

        if (Strings.isNullOrEmpty(user.getFirstName()) || Strings.isNullOrEmpty(user.getSurName())) {
            throwUserCreationError(user, MISSING_USER_NAME);
        }

        if (user.getCompanyId() == null || user.getCompanyId() == 0) {
            throwUserCreationError(user, MISSING_COMPANY_ID_ERROR_MESSAGE);
        }

        if (Strings.isNullOrEmpty(user.getEmailAddress()) || (!emailValidator.validate(user.getEmailAddress()))) {
            throwUserCreationError(user, EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
        }

        if (!(Strings.isNullOrEmpty(user.getSecondaryEmailAddress()))) {
            if (!(validateEmailAddress(user.getSecondaryEmailAddress()))) {
                throwUserCreationError(user, SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE);
            }
        }
        // Check for legacy user
        if (mercuryUserService.getUserDetailsByLogin(user.getLoginName()) != null) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
        }
    }

    public boolean validateEmailAddress(String emailAddress) {
        return emailValidator.validate(emailAddress);
    }


    /**
     *
     *   INTTRA User         Same Company           Outcome
     *   False                False                 Forbidden
     *   True                 False                 Success
     *   True                 True                  Success
     *   False                True                  Success
     *
     * @param loggedInUser
     * @param user
     */

    private void verifyUserCompany(InttraPrincipal loggedInUser, User user) {
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)) && (!loggedInUser.getCompanyId().equals(user.getCompanyId()))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    private void throwUserCreationError(User user, String errorMessage) {
        WebApplicationException wae = new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        log.error("User Creation Failed : " + user, wae);
        throw wae;
    }

}
