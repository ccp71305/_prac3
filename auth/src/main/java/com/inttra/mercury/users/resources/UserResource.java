package com.inttra.mercury.users.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.excel.impl.csv.CSVWriter;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserExport;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.InttraCurrentUser;
import com.inttra.mercury.users.model.MergeUserRequest;
import com.inttra.mercury.users.model.MigrateUserRequest;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.model.ValidateEmailAddressResponse;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.misc.AuthHelper;
import com.inttra.mercury.utils.misc.Constants;
import jakarta.annotation.security.RolesAllowed;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

import static com.inttra.mercury.users.providers.inttra.UserService.IDP_PROVIDER_INTTRA;

/**
 * Resource for User Management
 */
@Singleton
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class UserResource {

    public static final String USER_ALREADY_EXISTS_ERROR_MESSAGE = "User Already Exists";

    public static final String ONE_TIME_USE = "OneTimeUse";
    public static final String CARRIER_ROLES_CATEGORY = "CARRIER";
    private static final int DAY_IN_MS = 1000 * 60 * 60 * 24;
    public static final int INTTRA_COMPANY_ID = 1000;
    public static final String INTTRA_ROLES_CATEGORY = "INTTRA";
    public static final String [] COMPANY_CARRIER_FUNCTION = {"Carrier_VO","Carrier_NVO"};
    public static final String CUSTOMER_ROLES_CATEGORY = "CUSTOMER";
    public static final String USER_STATUS_STAGED = "STAGED";
    public static final String USER_STATUS_SUSPENDED = "SUSPENDED";
    public static final String USER_STATUS_DELETED = "DELETED";
    public static final String NEW_USER = "New";
    public static final String MIGRATED_USER = "Migrated";
    public static final String NETWORK_ADMIN = "NETWORK_ADMIN";
    public static final String COMPANY_USER_ADMIN = "COMPANY_USER_ADMIN";
    public static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";
    public static final String USER_MGMT_ADMIN_ROLE = "USER_MGMT_ADMIN";
    public static final List<String> EBL_PROVIDER_ROLES = Arrays.asList("EBL_REG", "EBL_TRANSACT");
    private static final int MAX_ITERATIONS_FOR_EXPORTS = 100;
    public static final String E2_PROXY_ENABLED_MESSAGE = "Access Denied";

    private final UserDao persistenceLayer;
    private final UserService userService;
    private final EntitlementsService entitlementsService;
    private final TokenService tokenService;
    private final PTUIUserService ptuiUserService;
    private final UIConfigurationService uiConfigurationService;
    private final String resetPasswordLink;
    private final int resetTokenTTLSeconds;
    private final String resetPasswordLinkExpiryDays;
    private final String shipLandingPage;
    private final EmailSender emailSender;
    private final String userMgmtCommEmailAddress;




    @Inject
    public UserResource(UserDao persistenceLayer, UserService userService, EntitlementsService entitlementsService,
                        TokenService tokenService, PTUIUserService ptuiUserService, UIConfigurationService uiConfigurationService,
                        ApplicationConfiguration applicationConfiguration,EmailSender emailSender) {
        this.persistenceLayer = persistenceLayer;
        this.userService = userService;
        this.entitlementsService = entitlementsService;
        this.tokenService = tokenService;
        this.ptuiUserService = ptuiUserService;
        this.uiConfigurationService = uiConfigurationService;
        this.resetPasswordLink = applicationConfiguration.getSecurityResources().getResetPasswordUri();
        this.resetPasswordLinkExpiryDays = applicationConfiguration.getSecurityResources().getResetPasswordLinkExpiryDays();
        this.resetTokenTTLSeconds = Integer.parseInt(resetPasswordLinkExpiryDays) * 24 * 60 * 60;
        this.shipLandingPage = applicationConfiguration.getSecurityResources().getLandingPage();
        this.emailSender = emailSender;
        this.userMgmtCommEmailAddress = applicationConfiguration.getSecurityResources().getUserMgmtCommEmailAddress();

    }

    /**
     *
     * 1. User can retrieve his own info. Logged in user = userId Param
     * 2. INTTRA users with Network Admin Role can see all users.
     * 3. INTTRA users with Company Admin Role can see all users.
     * 4. Users with Company User Admin Role can see users only from their company.
     *
     * @param securityContext
     * @param userId
     * @return
     */
    @GET
    @Timed
    @Path("/{userId}")
    public User getUser(@Context SecurityContext securityContext, @PathParam("userId") Integer userId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();

        if (loggedInUser.getId().equals(String.valueOf(userId))) {
            //TODO Can't we just return the securityContext User?
            return userService.getUserById(userId);
        }

        if (loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)
                && (loggedInUser.getRoles().contains(NETWORK_ADMIN) || loggedInUser.getRoles().contains(COMPANY_USER_ADMIN))) {
            return userService.getUserById(userId);
        }

        if (loggedInUser.getRoles().contains(COMPANY_USER_ADMIN)) {
            User user = userService.getUserById(userId);
            // check if loggedin user has same company or parent company of searched user.
            if (loggedInUser.getCompanyId().equals(user.getCompanyId())
                    || persistenceLayer.validateChildCompany(loggedInUser.getCompanyId(), user.getCompanyId())) {
                return user;
            }
        }
        throw new WebApplicationException(Response.Status.FORBIDDEN);
    }

    @POST
    @Timed
    @RolesAllowed({"USER_MGMT_ADMIN", "COMPANY_USER_ADMIN"})
    public User addUser(@Context SecurityContext securityContext, User user) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            verifyUserCompany(loggedInUser, user);
            if (user.getCompanyId().equals(INTTRA_COMPANY_ID)){
                if(user.getRoles().contains(COMPANY_USER_ADMIN)){
                    throw new IllegalArgumentException("User is not allowed to add the company user admin role");
                }
            }

            if (Strings.isNullOrEmpty(user.getIdpProvider())) {
                user.setIdpProvider(IDP_PROVIDER_INTTRA);
            }
            userService.validateRolesBeforeAdding(user);
            userService.validateUserBeforeAdd(user);
            user.setUserType(NEW_USER);
            user.setCreatedBy(loggedInUser.getId());

            User newUser = userService.createUser(user);
            userService.checkOFACHit(newUser, loggedInUser.getId());
            userService.sendActivationEmail(newUser, false);
            log.info("User Created : " + newUser);
            if (user.getLinkedCompanies() != null && user.getLinkedCompanies().size() > 0) {
                newUser.setLinkedCompanies(user.getLinkedCompanies());
                userService.linkCompanies(newUser, user.getLegacyRoles(), loggedInUser.getId());
            }
            return newUser;
        }
    }

    /**
     *
     * 1. User can update his own info. Logged in user = userId Param
     * 2. INTTRA users with USER_MGMT_ADMIN_ROLE can update all users.
     * 3. INTTRA users with Company Admin Role can update all users.
     * 4. Users with Company User Admin Role can update users only from their company.
     *
     * Additionally only INTTRA users w/ Network Admin can update Staged / Suspended users.
     *
     * @param securityContext
     * @param userId
     * @return
     */
    @PUT
    @Timed
    @Path("/{userId}")
    public User updateUser(@Context SecurityContext securityContext, User user, @PathParam("userId") int userId) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            user.setLastModifiedBy(loggedInUser.getId());
            user.setLastModifiedDateUtc(new Date());

            User requestedUser = userService.getUserById(userId);

            boolean allowed = false;

            // INTTRA users w/ Admin Privs
            if (loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)
                    && loggedInUser.getRoles().contains(USER_MGMT_ADMIN_ROLE)) {
                allowed = true;
            }

            //INTTRA/Non INTTRA Users that are updating themselves or another user when they have company admin.
            if ((loggedInUser.getId().equals(String.valueOf(requestedUser.getUserId()))
                    || loggedInUser.getRoles().contains(COMPANY_USER_ADMIN))
                    && (loggedInUser.getCompanyId().equals(requestedUser.getCompanyId())
                    || persistenceLayer.validateChildCompany(loggedInUser.getCompanyId(), requestedUser.getCompanyId()))) {
                // Do not allow updates to STAGED/SUSPENDED/DELETED users by any one other than INTTRA users w/ Network Admin privs.
                if (requestedUser.getUserStatus().equals(USER_STATUS_STAGED)
                        || requestedUser.getUserStatus().equals(USER_STATUS_SUSPENDED)
                        || requestedUser.getUserStatus().equals(USER_STATUS_DELETED)) {
                    throw new WebApplicationException(Response.Status.FORBIDDEN);
                }

                allowed = true;
            }

            boolean updateIdpProvider = false;
            // IDP provider updates are only allowed for users with USER_MGMT_ADMIN role.
            if(allowed &&
                    !Strings.isNullOrEmpty(user.getIdpProvider())
                    && !Strings.nullToEmpty(requestedUser.getIdpProvider()).equalsIgnoreCase(user.getIdpProvider())) {
                // IDP provider has changed , so need update

                // Allowed only when user has USER_ADMIN_ROLE  (INTTRA COMPANY)
                if(!(loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID) && loggedInUser.getRoles().contains(USER_MGMT_ADMIN_ROLE))) {
                    throw new WebApplicationException("User not authorized to change the IDPProvider",  Response.Status.FORBIDDEN);
                }
                updateIdpProvider = true;
            }

            if (!allowed) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }

            User updatedUser = userService.updateUser(user, requestedUser);
            if(updateIdpProvider) {
                user.setUserId(updatedUser.getUserId());
                updatedUser = userService.updateIdpProvider(user);
            }


            if (!userService.checkOFACHit(updatedUser, loggedInUser.getId())) {
                if (USER_STATUS_STAGED.equals(updatedUser.getUserStatus())) {
                    userService.sendActivationEmail(updatedUser, true);
                }
                if (USER_STATUS_SUSPENDED.equals(updatedUser.getUserStatus())) {
                    unsuspendUser(securityContext, updatedUser);
                }
            }

            return userService.getUserById(userId);
        }
    }

    @DELETE
    @Timed
    @Path("/{userId}")
    @RolesAllowed({"USER_MGMT_ADMIN", "COMPANY_USER_ADMIN"})
    public void deleteUser(@Context SecurityContext securityContext, @PathParam("userId") Integer userId) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            User user = userService.getUserById(userId);

            verifyUserCompany(loggedInUser, user);

            if (user.isLegacyUser()) {
                ptuiUserService.softDeleteUser(userId, loggedInUser.getId());
            } else {
                userService.softDeleteUser(userId, loggedInUser.getId());
            }
        }
    }

    @DELETE
    @Timed
    @Path("/{userId}/remove")
    @RolesAllowed({"USER_MGMT_ADMIN"})
    public void removeUser(@Context SecurityContext securityContext, @PathParam("userId") Integer userId) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else{
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            User user = userService.getUserById(userId);

            verifyIfInttraUser(loggedInUser);

            if (user.isLegacyUser()) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            } else {
                userService.deleteUser(userId);
                log.info("User " + user.getLoginName() + " of Company " + user.getCompanyId() + " Hard Deleted by " + loggedInUser.getId());
            }
        }

    }

    @POST
    @Timed
    @Path("/migrate")
    public void migrateUser(@Context SecurityContext securityContext, MigrateUserRequest migrateUserRequest, @QueryParam("manualMigration") Boolean manualMigration) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();

            if (migrateUserRequest == null
                    || Strings.isNullOrEmpty(migrateUserRequest.getLoginName())
                    || Strings.isNullOrEmpty(migrateUserRequest.getNewLoginName())
                    || (!userService.validateEmailAddress(migrateUserRequest.getNewLoginName()))) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            User userToMigrate = userService.getUserByLogin(migrateUserRequest.getLoginName());
            validatePassword(migrateUserRequest.getNewPassword(), userToMigrate);

            Integer legacyUserIdToMigrate = userToMigrate.getUserId();

            if (!userToMigrate.isLegacyUser() || userToMigrate.getMigrated()) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            userToMigrate.setUserType(MIGRATED_USER);
            userToMigrate.setLoginName(migrateUserRequest.getNewLoginName());
            userToMigrate.setPassword(migrateUserRequest.getNewPassword());
            userToMigrate.setRoles(userService.getRolesForMigratedUser(userToMigrate.getCompanyId(), userToMigrate.isLegacyAdmin()));
            userToMigrate.setCreatedDateUtc(new Date());
            userToMigrate.setCreatedBy(loggedInUser.getId());

            if (Strings.isNullOrEmpty(migrateUserRequest.getEmailAddress())) {
                userToMigrate.setEmailAddress(migrateUserRequest.getNewLoginName());
            } else {
                userToMigrate.setEmailAddress(migrateUserRequest.getEmailAddress());
            }

            userService.validateUserBeforeAdd(userToMigrate);

            User newUser = userService.createInttraUser(userToMigrate);
            ptuiUserService.mergeUser(newUser, legacyUserIdToMigrate);
            if(manualMigration != null && manualMigration){
                log.info("manualMigration flag is set to true, activating and resetting password for user : " + newUser.getLoginName());
                 //no migration email, set status to active ,trigger reset password email
                  userService.unlockUser(newUser.getLoginName());             
                  ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest();
                  changePasswordRequest.setLoginName(newUser.getLoginName());
                  
                      Token token = tokenService.generateOneTimeToken(newUser, resetTokenTTLSeconds);

                    String resetPwdLink = resetPasswordLink
                            + "?token=" + token.getAccessToken()
                            + "&redirect_url=" + org.apache.commons.codec.binary.Base64.encodeBase64URLSafeString(shipLandingPage.getBytes())
                            + "&redirect_url=" + org.apache.commons.codec.binary.Base64.encodeBase64URLSafeString(shipLandingPage.getBytes())
                            + "&preferredLanguage=" + newUser.getPreferredLanguage()
                            + "&userName=" + org.apache.commons.codec.binary.Base64.encodeBase64URLSafeString(Strings.nullToEmpty(newUser.getLoginName()).getBytes());

                    // change reset password link based on domain switch flag
                    resetPwdLink = AuthHelper.prepUrlForDomainSwitch(resetPwdLink, uiConfigurationService.getDomainSwitchFlag());

                    emailSender.sendResetPwdEmail(newUser.getFirstName(), newUser.getSurName(), newUser.getLoginName(),
                            newUser.getEmailAddress(), resetPwdLink, resetPasswordLinkExpiryDays + " days",
                            userMgmtCommEmailAddress, newUser.getPreferredLanguage());
            } else {
                userService.sendMigrationEmail(newUser, false);
            }

            log.info("User Migrated : " + newUser);
        }
    }

    @POST
    @Timed
    @Path("/merge")
    public void mergeUser(@Context SecurityContext securityContext, MergeUserRequest mergeUserRequest){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            User loggedInUser = (User) securityContext.getUserPrincipal();

            if (mergeUserRequest == null
                    || Strings.isNullOrEmpty(mergeUserRequest.getLegacyLoginName())
                    || Strings.isNullOrEmpty(mergeUserRequest.getLegacyPassword())
                    || loggedInUser.isLegacyUser()) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            User legacyUserIdToMerge;
            try {
                legacyUserIdToMerge = ptuiUserService.validateLogin(
                        mergeUserRequest.getLegacyLoginName(), mergeUserRequest.getLegacyPassword());
            } catch (WebApplicationException wae) {
                if (wae.getResponse().getStatus() == Response.Status.UNAUTHORIZED.getStatusCode()) {
                    throw new WebApplicationException("Invalid Login Credentials", Response.Status.BAD_REQUEST);
                }
                throw wae;
            }

            if (!legacyUserIdToMerge.isLegacyUser() || legacyUserIdToMerge.getMigrated()) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            if (!mergeUserRequest.isSkipValidation()) {
                if (!persistenceLayer.validateRelatedCompany(loggedInUser.getNetworkParticipantId(), legacyUserIdToMerge.getNetworkParticipantId())) {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                }
            }

            List<UserCompany> userCompanies = userService.getUserCompanies(loggedInUser.getUserId());
            Optional<UserCompany> userLinkedCompany = userCompanies.stream().filter(userCompany -> userCompany.getInttraCompanyId().equals(legacyUserIdToMerge.getCompanyId())).findAny();

            User mergedUser;
            if (userLinkedCompany.isPresent()) {
                Integer legacyUserId = userLinkedCompany.get().getLegacyUserId();
                if (legacyUserId != null && !legacyUserId.equals(0)) {
                    ptuiUserService.unlinkUser(legacyUserId);
                }
                mergedUser = ptuiUserService.mergeUser(loggedInUser, legacyUserIdToMerge.getUserId());
            } else {
                mergedUser = ptuiUserService.mergeUser(loggedInUser, legacyUserIdToMerge.getUserId());
                userService.addUserCompany(loggedInUser.getUserId(), legacyUserIdToMerge.getCompanyId());
            }

            if (mergedUser == null || (!mergedUser.getMigrated())) {
                throw new WebApplicationException(Response.Status.EXPECTATION_FAILED);
            }

            log.info("User Merged : " + mergedUser);
        }
    }

    @GET
    @Timed
    @Path("/validate")
    public void validateLogin(@QueryParam("login") String loginName){
        if (!userService.validateEmailAddress(loginName)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        if (userService.checkLoginExists(loginName)) {
            throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.FOUND);
        }
    }

    @POST
    @Timed
    @Path("/registration/validate")
    public ValidateEmailAddressResponse validateEmailForRegistration(String emailAddress){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            return userService.validateEmailAddressForRegistration(emailAddress);
        }
    }

    @POST
    @Timed
    @Path("/activate")
    public void activateUser(ChangePasswordRequest changePasswordRequest){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            if (Strings.isNullOrEmpty(changePasswordRequest.getToken())) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            Token tokenObj = tokenService.validateToken(changePasswordRequest.getToken());
            User user = persistenceLayer.getUserById(tokenObj.getUserId());

            if (tokenObj.getTokenExpiryType().equals(ONE_TIME_USE)) {
                if (Strings.isNullOrEmpty(changePasswordRequest.getNewPassword())) {
                    if (user.isLegacyUser()) {
                        throw new WebApplicationException(Response.Status.BAD_REQUEST);
                    } else {
                        userService.unlockUser(user.getLoginName());
                        userService.sendMigrationConfirmationEmail(user);
                    }
                } else {
                    validatePassword(changePasswordRequest.getNewPassword(), user);
                    changePasswordRequest.setLoginName(user.getLoginName());
                    if (user.isLegacyUser()) {
                        ptuiUserService.setPassword(changePasswordRequest);
                        ptuiUserService.unlockUser(changePasswordRequest.getLoginName());
                    } else {
                        userService.activateUser(changePasswordRequest);
                    }
                    userService.sendChangePwdConfEmail(user);
                }
                tokenService.invalidateToken(changePasswordRequest.getToken());
            } else {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        }
    }

    @POST
    @Timed
    @Path("/activate/resend")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void resendActivationEmail(ChangePasswordRequest changePasswordRequest){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            if (changePasswordRequest == null || Strings.isNullOrEmpty(changePasswordRequest.getLoginName())) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            User user = userService.getUserByLogin(changePasswordRequest.getLoginName());
            if ((!Strings.isNullOrEmpty(user.getUserStatus())) && user.getUserStatus().equals(USER_STATUS_STAGED)) {
                if (MIGRATED_USER.equals(user.getUserType())) {
                    userService.sendMigrationEmail(user, true);
                } else {
                    userService.sendActivationEmail(user, true);
                }
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }
    }

    @POST
    @Timed
    @Path("/migrate/resend")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void resendMigrationEmail(MigrateUserRequest migrateUserRequest){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            if (migrateUserRequest == null || Strings.isNullOrEmpty(migrateUserRequest.getLoginName())) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            User user = userService.getUserByLogin(migrateUserRequest.getLoginName());
            if ((!Strings.isNullOrEmpty(user.getUserStatus())) && user.getUserStatus().equals(USER_STATUS_STAGED)) {
                userService.sendMigrationEmail(user, true);
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }
    }

    @POST
    @Timed
    @Path("/unlock")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void unlockUser(@Context SecurityContext securityContext, User user){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            User targetUser = userService.getUserByLogin(user.getLoginName());
            verifyUserCompany(loggedInUser, targetUser);

            if (targetUser.isLegacyUser()) {
                ptuiUserService.unlockUser(user.getLoginName());
            } else {
                userService.unlockUser(user.getLoginName());
            }
        }
    }

    @POST
    @Timed
    @Path("/suspend")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void suspendUser(@Context SecurityContext securityContext, User user){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            User targetUser = userService.getUserById(user.getUserId());

            verifyUserCompany(loggedInUser, targetUser);

            if (targetUser.isLegacyUser()) {
                ptuiUserService.suspendUser(user.getLegacyUserId());
            } else {
                userService.suspendUser(user.getUserId());
            }
            userService.updateAuditForSuspendOrUnsuspend(targetUser, loggedInUser.getId());
        }
    }

    @POST
    @Timed
    @Path("/unsuspend")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void unsuspendUser(@Context SecurityContext securityContext, User user){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            User targetUser = userService.getUserById(user.getUserId());
            verifyUserCompany(loggedInUser, targetUser);

            if (targetUser.isLegacyUser()) {
                ptuiUserService.unsuspend(user.getLegacyUserId());
            } else {
                userService.unsuspendUser(user.getUserId());
            }
            userService.updateAuditForSuspendOrUnsuspend(targetUser, loggedInUser.getId());
        }
    }

    @POST
    @Timed
    @Path("/undelete")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void undeleteUser(@Context SecurityContext securityContext, User user){
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            User targetUser = userService.getUserById(user.getUserId());
            verifyUserCompany(loggedInUser, targetUser);

            User userUndeleted = targetUser.isLegacyUser() ? ptuiUserService.undelete(user.getUserId())
                    : userService.undeleteUser(user.getUserId());
            // Once undeleted, Check for OFAC -  OFAC history is not saved, hence check again.
            userService.checkOFACHit(userUndeleted, loggedInUser.getId());

            // Activation emails should be triggered only for Cloud User(s) with INTTRA as IDP Provider.
            if (!userUndeleted.isLegacyUser() && IDP_PROVIDER_INTTRA.equals(userUndeleted.getIdpProvider())) {
                userService.sendActivationEmail(userUndeleted, false);
            }
        }
    }

    @GET
    @Timed
    @Path("/{userId}/companies")
    public List<UserCompany> getUserCompanies(@PathParam("userId") int userId) {
        return persistenceLayer.getUserCompanies(userId);
    }

    @POST
    @Timed
    @Path("/{userId}/companies")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<UserCompany> linkCompanies(@Context SecurityContext securityContext,
                              @PathParam("userId") int userId,
                              List<UserCompany> userCompanies) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();

            if (userCompanies == null || userCompanies.size() == 0) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            userCompanies.forEach(userCompany -> {
                userCompany.setUserId(userId);
                userCompany.setLastModifiedBy(loggedInUser.getId());
                if (null == userCompany.getPreferred()) {
                    userCompany.setPreferred(false);
                }
            });

            if (userCompanies.stream().filter(t -> t.getPreferred().equals(true)).count() != 1) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }

            return userService.addUserCompanies(loggedInUser, userId, userCompanies);
        }
    }

    @GET
    @Timed
    @Path("/list")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<User> listUsersForACompany(@Context SecurityContext securityContext,
                                           @QueryParam("inttraCompanyId") Integer inttraCompanyId,
                                           @QueryParam("includeChild") boolean includeChild,
                                           @QueryParam("globalId") Integer globalId,
                                           @QueryParam("firstName") String firstName,
                                           @QueryParam("surName") String surName,
                                           @QueryParam("login") String login,
                                           @QueryParam("emailAddress") String emailAddress,
                                           @QueryParam("status") String status,
                                           @QueryParam("daysSinceLogin") Integer daysSinceLogin,
                                           @QueryParam("ofacStatus") String ofacStatus,
                                           @QueryParam("legacyUser") Boolean legacyUser,
                                           @QueryParam("offset") Integer offset) {

        if ((inttraCompanyId == null || inttraCompanyId.equals(0)) && Strings.isNullOrEmpty(firstName)
                && (inttraCompanyId == null && includeChild)
                && Strings.isNullOrEmpty(surName)
                && Strings.isNullOrEmpty(login) && Strings.isNullOrEmpty(emailAddress)
                && (globalId == null || globalId.equals(0)) || (offset != null && offset <0)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();

        if (!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)) {
            inttraCompanyId = loggedInUser.getCompanyId();
        }

        // create company id list which having parent company id and all children ids
        List<Integer> companyIds = new ArrayList<>();
        if (null != inttraCompanyId) {
            companyIds.add(inttraCompanyId);
            companyIds.addAll(includeChild ? userService.getChildrenInttraCompanyIds(inttraCompanyId)
                                            : Collections.emptyList());
        }

        UserSearchRequest userSearchRequest = UserSearchRequest.builder()
                                                .companyId(inttraCompanyId)
                                                .globalId(globalId)
                                                .firstName(padWildcard(firstName))
                                                .surName(padWildcard(surName))
                                                .loginName(padWildcard(login))
                                                .emailAddress(padWildcard(emailAddress))
                                                .status(status)
                                                .ofacStatus(ofacStatus)
                                                .legacyUser(legacyUser)
                                                .inttraCompanyIdList(companyIds)
                                                .offset(offset)
                                                .build();
        List<User> userList = new ArrayList<User>();
        if(legacyUser != null && offset != null){
            userList = !legacyUser ? userService.searchUser(userSearchRequest) : ptuiUserService.searchUsers(userSearchRequest);
        }else {
            userList = userService.searchUser(userSearchRequest);
            List<User> legacyUserList = ptuiUserService.searchUsers(userSearchRequest);
            userList.addAll(legacyUserList);
        }


        if (daysSinceLogin != null && !daysSinceLogin.equals(0)) {
            userList = userList.stream().filter(user -> {
                if (user.getLastLogin() != null) {
                    return user.getLastLogin().after(new Date(System.currentTimeMillis() - (daysSinceLogin * DAY_IN_MS)));
                } else {
                    return false;
                }
            }).collect(Collectors.toList());
        }

        userList.sort(Comparator.comparing(user -> user.getFirstName() + user.getSurName(), Comparator.nullsFirst(Comparator.naturalOrder())));
        return userList.stream().limit(400).collect(Collectors.toList());
    }

    @GET
    @Timed
    @Path("/export")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response userExports(@Context SecurityContext securityContext,
                                           @QueryParam("inttraCompanyId") Integer inttraCompanyId,
                                           @QueryParam("includeChild") boolean includeChild,
                                           @QueryParam("globalId") Integer globalId,
                                           @QueryParam("firstName") String firstName,
                                           @QueryParam("surName") String surName,
                                           @QueryParam("login") String login,
                                           @QueryParam("emailAddress") String emailAddress,
                                           @QueryParam("status") String status) {

        if ((inttraCompanyId == null || inttraCompanyId.equals(0)) && Strings.isNullOrEmpty(firstName)
                && Strings.isNullOrEmpty(surName)
                && Strings.isNullOrEmpty(login) && Strings.isNullOrEmpty(emailAddress)
                && (globalId == null || globalId.equals(0))) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        // create company id list which having parent company id and all children ids
        List<Integer> companyIds = new ArrayList<>();
        if (null != inttraCompanyId) {
            companyIds.add(inttraCompanyId);
            companyIds.addAll(includeChild ? userService.getChildrenInttraCompanyIds(inttraCompanyId)
                    : Collections.emptyList());
        }

        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        StreamingOutput streamingOutput = new StreamingOutput() {
            @Override
            public void write(OutputStream output) throws IOException, WebApplicationException {
                boolean firstBatch = true;
                int cloudUserOffset = 0;
                int legacyUserOffset = 0;
                int counter = 0;

                Writer bufferedWriter = new BufferedWriter(new OutputStreamWriter(output, Charset.forName("UTF-8")));
                final Integer companyId = !loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID) ? loggedInUser.getCompanyId() : inttraCompanyId;
                UserSearchRequest userSearchRequest = UserSearchRequest.builder()
                        .companyId(companyId)
                        .globalId(globalId)
                        .firstName(padWildcard(firstName))
                        .surName(padWildcard(surName))
                        .loginName(padWildcard(login))
                        .emailAddress(padWildcard(emailAddress))
                        .status(status)
                        .inttraCompanyIdList(companyIds)
                        .build();

                //Fetch Cloud Users.
                while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
                    counter++;
                    userSearchRequest.setOffset(cloudUserOffset);
                    List<User> userList = getCloudUsers(userSearchRequest);
                    if(userList == null || userList.isEmpty()) {
                        break;
                    }

                    writeUserExports(bufferedWriter, firstBatch, userList);
                    firstBatch = false;
                    cloudUserOffset = cloudUserOffset + userList.size();
                }
                // Reset counter
                counter = 0;

                //Fetch Legacy Users.
                while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
                    counter++;
                    userSearchRequest.setOffset(legacyUserOffset);
                    List<User> userList = getLegacyUsers(userSearchRequest);
                    if(userList == null || userList.isEmpty()) {
                        break;
                    }

                    writeUserExports(bufferedWriter, firstBatch, userList);
                    firstBatch = false;
                    legacyUserOffset = legacyUserOffset + userList.size();
                }
            }
        };
        return Response.ok(streamingOutput)
                .header("Content-Disposition","attachment; filename=myadmin-company-user-export.csv")
                .build();

    }

    @GET
    @Timed
    @Path("/ofac")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<UserOfacStatus> getUserOfacStatus(@Context SecurityContext securityContext) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        verifyIfInttraUser(loggedInUser);
        return persistenceLayer.getUserOfacStatus();
    }

    @GET
    @Timed
    @Path("/roles")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN", "SUPER_ADMIN"})
    public List<UserRole> listUserRoles(@Context SecurityContext securityContext, @QueryParam("inttraCompanyId") Integer userCompanyId) {
        if(userCompanyId == null || userCompanyId.equals(0)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return userService.listUserRolesByCompany(inttraPrincipal, userCompanyId);
    }

    /* legacyUserId will be present as part of the uers object
    * usually testuser will not have the data
    * api will throw frobidden exception if the user object doesnot contain legacyUserId */
    @PUT
    @Timed
    @Path("/inttraworksuser")
    public InttraCurrentUser loginInttraworksUser(@Context SecurityContext securityContext, @HeaderParam("Authorization") String sessionKey) {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if(e2ProxyEnabled) {
            //If e2ProxyEnabled status is True we will through a ForbiddenException
            throw new ForbiddenException(E2_PROXY_ENABLED_MESSAGE);
        }
        else {
            verifyLoggedInUser(securityContext);
            User loggedInUser = (User) securityContext.getUserPrincipal();
            if (loggedInUser.getLegacyUserId() == null) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }
            return userService.createCurrentUser(buildInttraCurrentUser(sessionKey, loggedInUser));
        }
    }


    @GET
    @Timed
    @Path("/redirectToInttraworks")
    public Response redirectToInttraworks(@Context SecurityContext securityContext, @Context HttpServletRequest httpRequest,
                                          @Context HttpServletResponse httpResponse, @QueryParam("iwToken") String iwToken, @QueryParam("redirectUrl") String encodedRedirectUrl) {

        verifyLoggedInUser(securityContext);
        User loggedInUser = (User) securityContext.getUserPrincipal();
        if (loggedInUser.getLegacyUserId() == null) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
        try {
            String redirectUrl = new String(Base64.getDecoder().decode(URLDecoder.decode(encodedRedirectUrl)));
            httpResponse.addCookie(AuthHelper.buildInttraWorksCookie(iwToken));
            return Response.status(Response.Status.FOUND).location(new URI(redirectUrl)).build();
        } catch (Exception e) {
            log.error("Error while redirecting to InttraWorks", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }


    }

    private void verifyLoggedInUser(SecurityContext securityContext) {
        if(!(securityContext.getUserPrincipal() instanceof User)) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    private InttraCurrentUser buildInttraCurrentUser(String sessionKey, User loggedInUser) {
        return InttraCurrentUser.builder()
                .userId(loggedInUser.getLegacyUserId()) // legacy useeId will be there for all the users
                .sessionKey(sessionKey)
                .iwSessionKey(sessionKey)
                .companyId(loggedInUser.getCompanyId())
                .loginDate(new Date())
                .lastRequestDate(new Date())
                .loginName(loggedInUser.getLoginName())
                .build();
    }

    private String padWildcard(String string) {
        if (Strings.isNullOrEmpty(string)) {
            return string;
        } else {
            return "%" + string + "%";
        }
    }

    private void verifyIfInttraUser(InttraPrincipal loggedInUser) {
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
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
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID)) && !loggedInUser.getCompanyId().equals(user.getCompanyId())
            ) {
            if (!persistenceLayer.validateChildCompany(loggedInUser.getCompanyId(), user.getCompanyId())) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }
        }
    }

    private void writeUserExports(Writer writer, boolean firstBatch, List<User> userList) throws IOException {
        List<UserExport> userExports = userList.stream()
                .filter(Objects::nonNull)
                .map(user -> UserExport.newBuilder(user).build())
                .collect(Collectors.toList());
        CSVWriter.writeToCSV(writer, UserExport.class, firstBatch, Collections.unmodifiableList(userExports));
    }

    private List<User> getCloudUsers(UserSearchRequest userSearchRequest) {
        List<User> userList = persistenceLayer.searchUsers(userSearchRequest);
        setUserRoles(userList);
        return userList;
    }

    private List<User> getLegacyUsers(UserSearchRequest userSearchRequest) {
        List<User> userList = ptuiUserService.searchUsers(userSearchRequest);
        setUserRoles(userList);
        return userList;
    }

    private void setUserRoles(List<User> userList) {
        if(userList != null && !userList.isEmpty()) {
            for (User user : userList) {
                List<UserRole> userRoles = userService.getConsolidatedRoleObjects(user);
                if(userRoles != null && !userRoles.isEmpty()) {
                    // reset roles
                    user.setRoles(userRoles.stream()
                            .filter(Objects::nonNull)
                            .filter(role -> Constants.NETWORK_ROLE_TYPE.equalsIgnoreCase(role.getType()))
                            .map(UserRole::getRole)
                            .collect(Collectors.toSet()));
                    user.setLegacyRoles(userRoles.stream()
                            .filter(Objects::nonNull)
                            .filter(role -> Constants.LEGACY_ROLE_TYPE.equalsIgnoreCase(role.getType()))
                            .map(UserRole::getName)
                            .collect(Collectors.toSet()));
                }
            }
        }
    }

    private void validatePassword(String newPassword,  User recipientUser)  {
        List<PasswordValidation> passwordValidations = userService.validatePassword(newPassword, recipientUser);
        if(passwordValidations != null && !passwordValidations.stream().allMatch(PasswordValidation::isValidationStatus))  {
            throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST).entity(passwordValidations).build());
        }
    }

}
