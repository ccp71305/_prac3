package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ContextSwitchRequest;
import com.inttra.mercury.auth.model.ContextSwitchType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.config.PartnerDetail;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.menus.service.I18nService;
import com.inttra.mercury.sso.saml.services.idp.IdpService;
import com.inttra.mercury.sso.saml.services.sp.SpService;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserProfilePreference;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.UserProfilePreferencesService;
import com.inttra.mercury.utils.misc.AuthHelper;
import jakarta.annotation.security.RolesAllowed;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.utils.misc.Constants.ACCEPTED_DOMAINS;
import static com.inttra.mercury.utils.misc.Constants.GLV_ENABLED_SCOPE_VALUE;
import static com.inttra.mercury.utils.misc.Constants.PROTOCOL_HTTP;
import static com.inttra.mercury.utils.misc.Constants.PROTOCOL_HTTPS;

/**
 * {@inheritDoc}
 */
@Singleton
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class AuthResource {

    public static final String USER_STATUS_ACTIVE = "ACTIVE";
    private static final String CLIENT_CREDENTIALS = "client_credentials";
    private static final String SESSION_KEY = "session_key";
    private static final String PASSWORD = "password";
    private static final String AUTHORIZATION_CODE = "authorization_code";

    private static final String USER_RESPONSE_TYPE_SIMPLE = "simple";
    private static final String ONE_TIME_USE = "OneTimeUse";
    public static final String SUDO_ADMIN_ROLE = "SUDO_ADMIN";

    public static final String WEB_CHANNEL = "WEB";
    public static final String USER_PRINCIPAL_TYPE = "User";
    public static final Integer INTTRA_COMPANY_ID = 1000;

    private final List<PartnerDetail> partnerDetails;
    private final ClientService clientService;
    private final TokenService tokenService;
    private final EntitlementsService entitlementsService;
    private final UserService userService;
    private final PTUIUserService ptuiUserService;
    private final RolesDao rolesDao;
    private final I18nService i18nService;
    private final UserProfilePreferencesService userProfilePreferencesService;
    private final IdpService idpService;
    private final SpService spService;
    private final AuthServiceConfig authServiceConfig;
    private final UIConfigurationService uiConfigurationService;

    @Inject
    public AuthResource(AuthServiceConfig authServiceConfig,
                        ClientService clientService, TokenService tokenService, EntitlementsService entitlementsService,
                        UserService userService, RolesDao rolesDao, PTUIUserService ptuiUserService, I18nService i18nService,
                        UserProfilePreferencesService userProfilePreferencesService, IdpService idpService, SpService spService,
                        UIConfigurationService uiConfigurationService) {
        this.clientService = clientService;
        this.tokenService = tokenService;
        this.entitlementsService = entitlementsService;
        this.userService = userService;
        this.partnerDetails = authServiceConfig.getPartnerDetails();
        this.rolesDao = rolesDao;
        this.ptuiUserService = ptuiUserService;
        this.i18nService = i18nService;
        this.userProfilePreferencesService = userProfilePreferencesService;
        this.idpService = idpService;
        this.spService = spService;
        this.authServiceConfig = authServiceConfig;
        this.uiConfigurationService = uiConfigurationService;
    }

    @GET
    @Timed
    @Path("/login")
    public Response login(@NotNull @QueryParam("authorization") String access_token,
                          @QueryParam("syncdomain") Boolean syncDomain,
                          @QueryParam("redirectUrl") String encodedRedirectUrl,
                          @Context HttpServletRequest httpRequest,
                          @Context HttpServletResponse httpResponse) throws IOException, URISyntaxException {
        // Validate auth token
        Token token = tokenService.validateToken(access_token);

        // Evaluate domains
        String primaryDomain = AuthHelper.getDomain(httpRequest);
        String secondaryDomain = AuthHelper.getOtherDomain(primaryDomain);

        // Add cookies
        AuthHelper.addTokenCookie(httpResponse, token.getAccessToken(), primaryDomain);
        httpResponse.addCookie(AuthHelper.buildScopeCookie(token.getScope(), primaryDomain));
        httpResponse.addCookie(AuthHelper.buildDomainSwitchCookie(uiConfigurationService.getDomainSwitchFlag(), primaryDomain));

        if(token.getPrincipal() != null && token.getPrincipal() instanceof User) {
            User user = (User) token.getPrincipal();
            String languageCode = i18nService.toLanguageCode(user.getPreferredLanguage());
            httpResponse.addCookie(AuthHelper.buildLanguagePreferenceCookie(languageCode, primaryDomain));
        }

        /**
         * Build redirect URL
         *  If SyncDomain is not provided / true -> redirect to second domain
         *  if SyncDomain is set to false -> redirect to external url. (after validation)
         */
        String redirectURL = "";
        if(syncDomain == null || syncDomain.booleanValue()) {
            redirectURL =  String.format(httpRequest.getRequestURL().toString().toLowerCase()
                    .replace(primaryDomain, secondaryDomain)
                    .replace(PROTOCOL_HTTP, PROTOCOL_HTTPS) + "?syncdomain=false&authorization=%s&redirectUrl=%s", token.getAccessToken(), Strings.nullToEmpty(encodedRedirectUrl));
            log.info("redirected to second domain- " + redirectURL);
        }
        else {
            redirectURL = AuthHelper.validateAndGetRedirectUrl(encodedRedirectUrl, ACCEPTED_DOMAINS);
            if(Strings.isNullOrEmpty(redirectURL)) {
                redirectURL = authServiceConfig.getEnvironmentConfig().getShipmentPortalURL(); // default to shipment portal
            }
        }

        return Response.status(Response.Status.FOUND).location(new URI(redirectURL)).build();
    }

    @GET
    @Timed
    public Token authenticate(@HeaderParam("client_id") String client_id,
                              @HeaderParam("client_secret") String client_secret,
                              @NotNull @HeaderParam("grant_type") String grant_type) {
        switch (grant_type) {
            case CLIENT_CREDENTIALS: {
                return authenticateClient(client_id, client_secret, grant_type);
            }
            case SESSION_KEY: {
                throw new WebApplicationException("Session Key Grant Not Supported", Response.Status.NOT_IMPLEMENTED);
            }
            default: {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }
    }

    @POST
    @Timed
    public Token authenticate(AuthRequest authRequest, @CookieParam("locale_pref") String preferredLang) {
        if (Strings.isNullOrEmpty(authRequest.getGrantType())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        User user;
        switch (authRequest.getGrantType()) {
            case CLIENT_CREDENTIALS: {
                return authenticateClient(authRequest.getClientId(), authRequest.getClientSecret(), authRequest.getGrantType());
            }
            case AUTHORIZATION_CODE: {
                Client client = clientService.validateCredentials(authRequest.getClientId(), authRequest.getClientSecret(), authRequest.getGrantType());
                Token token = tokenService.validateToken(authRequest.getCode());
                user = userService.getUserById(token.getUserId());
                return generateTokenForUser(user, authRequest.getGrantType());
            }
            case PASSWORD: {
                if (Strings.isNullOrEmpty(authRequest.getUsername())
                        || Strings.isNullOrEmpty(authRequest.getPassword())) {
                    throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                }
                try {
                    user = ptuiUserService.validateLogin(authRequest.getUsername(), authRequest.getPassword());

                    /**
                     * Allow uses who have not upgraded to the new email based login to still access new cloud APIs 
                     * from the UI in effect grandfathering their accounts. 
                      */
                    user.setRoles(userService.getRolesForMigratedUser(user.getCompanyId(), user.isLegacyAdmin()));
                    user.setLegacyRoles(userService.getLegacyRoleObjects(user).stream().map(UserRole::getRole).collect(Collectors.toSet()));
                } catch (NotFoundException nfe) {
                    user = userService.validateUserLogin(authRequest.getUsername(), authRequest.getPassword());
                }

                if (!Strings.isNullOrEmpty(preferredLang)) {
                    String prefStdLang = i18nService.toStandardLang(preferredLang);
                    if ((!Strings.isNullOrEmpty(prefStdLang)) && (!prefStdLang.equals(user.getPreferredLanguage()))) {
                        user.setPreferredLanguage(prefStdLang);
                        userService.setPreferredLanguage(user);
                    }
                }
                return generateTokenForUser(user, authRequest.getGrantType());
            }
            default: {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        }
    }
    
    private Token authenticateClient(String clientId, String clientSecret, String grantType) {
        if (Strings.isNullOrEmpty(clientId) || Strings.isNullOrEmpty(clientSecret)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        Client client = clientService.validateCredentials(clientId, clientSecret, grantType);
        if (client == null) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        return generateTokenForClient(client);
    }

    @GET
    @Timed
    @Path("/principal")
    public InttraPrincipal getPrincipal(@HeaderParam("Authorization") String access_token,
                                        @HeaderParam("sudoCompanyId") String sudoCompanyId,
                                        @HeaderParam("sudoModule") String sudoModule,
                                        @HeaderParam("rootPath") String rootPath,
                                        @HeaderParam("iv-user") String e2ProxyLoginName,@HeaderParam("e2ProxyLoginName") String e2ProxyLoginFromFilter,
                                        @Context HttpServletRequest httpRequest) {
        //Added to exclude .inttra.com calls from e2proxy header validation.

        if (!Strings.isNullOrEmpty(access_token)) {
            Token token = tokenService.validateToken(access_token);

            if (uiConfigurationService.getE2ProxyEnabled()) {
                String primaryDomain = AuthHelper.getDomain(httpRequest);
                //Check e2proxyHeaders only if request domain is inttra.e2open.com , bypass for inttra.com
                if (!primaryDomain.equalsIgnoreCase(ACCEPTED_DOMAINS.get(0))) {
                    log.info("iv-user header {} e2ProxyLoginFromFilter header {} ", e2ProxyLoginName, e2ProxyLoginFromFilter);
                    if (!(token.getUserId() == 0) && (token.getGrantType().equals(PASSWORD) || token.getGrantType().equals(AUTHORIZATION_CODE))) {
                        if ((StringUtils.isEmpty(e2ProxyLoginName) || "null".equals(e2ProxyLoginName) || "(null)".equals(e2ProxyLoginName))
                                && (StringUtils.isNotEmpty(e2ProxyLoginFromFilter) && !"null".equals(e2ProxyLoginFromFilter) || !"(null)".equals(e2ProxyLoginFromFilter))) {
                            //principal call originating from Authentication filter. iv-user header will be empty
                            log.info("Ignoring iv-user header and checking with e2ProxyLoginName header value   {} ", e2ProxyLoginFromFilter);
                            e2ProxyLoginName = e2ProxyLoginFromFilter;
                        }
                        // User request, originating from UI. Validate e2Proxy credentials
                        if (StringUtils.isEmpty(e2ProxyLoginName)) {
                            log.error("e2Proxy loginName not available for request token {} .", access_token);
                            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                        } else {
                            User user = userService.getUserById(token.getUserId());
                            if (user != null && !user.getLoginName().equals(e2ProxyLoginName)) {
                                log.error("User mismatch . e2Proxy User {} , inttra user {} ", e2ProxyLoginName, user.getLoginName());
                                //e2Proxy loginName does not belong to the token.
                                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                            } else {
                                log.info("e2Proxy loginName {} matches with token {} ", e2ProxyLoginName, access_token);
                            }
                        }
                    }
                } else {
                    log.info("e2proxy Enabled but skipping e2Proxy header validation for domain {}", primaryDomain);

                }
            }
            if (!Strings.isNullOrEmpty(rootPath)) {
                validateRootPath(token, rootPath);
            }
            return getInttraPrincipal(token, sudoCompanyId, sudoModule);
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

    }

    @GET
    @Timed
    @Path("/validate")
    public Token validateToken(@HeaderParam("Authorization") String access_token, @HeaderParam("rootPath") String rootPath) {
        Token token = tokenService.validateToken(access_token);
        validateRootPath(token, rootPath);
        return token;
    }

    @GET
    @Timed
    @Path("/sso")
    public String sso(@HeaderParam("referer") String origin, @HeaderParam("Authorization") String authorization, @QueryParam("partner") String partner) {
        if (Strings.isNullOrEmpty(partner) || Strings.isNullOrEmpty(authorization)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        Token token = tokenService.validateToken(authorization);
        Client client = clientService.validateCredentials(partner, null, "");
        if (null != client && client.getStatus().equals("Active")) {
            String userDetails;
            if (Strings.isNullOrEmpty(token.getPrincipalDetails())) {
                userDetails = getUserJson(userService.getUserById(token.getUserId()));
            } else {
                userDetails = token.getPrincipalDetails();
            }
            Token oneTimeToken = tokenService.generateToken(client, SESSION_KEY, userDetails, null);
            final String redirectURL = partnerDetails.stream().filter(partnerDetail -> partner.equals(partnerDetail.getPartnerName())).findFirst().get().getPartnerURL();
            return "{\"partnerUrl\": \"" + redirectURL + "?authcode=" + oneTimeToken.getAccessToken() + "\"}";
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    @GET
    @Timed
    @Path("/validate-user")
    public User validateUser(@HeaderParam("Authorization") String authorization) {
        if (!Strings.isNullOrEmpty(authorization)) {
            Token token = tokenService.validateToken(authorization);
            User user = (User) getInttraPrincipal(token, null, null);
            if (token.getTokenExpiryType().equals(ONE_TIME_USE)) {
                tokenService.invalidateToken(authorization);
            }
            if (null != token.getClientId()) {
                Optional<PartnerDetail> partnerDetail = partnerDetails.stream().filter(partnerDet -> token.getClientId().equals(partnerDet.getPartnerName())).findAny();
                if (partnerDetail.isPresent()) {
                    return getPartnerSpecificResponse(user, partnerDetail.get());
                }
            }
            if (token.getGrantType().equals(AUTHORIZATION_CODE)) {
                UserProfilePreference userProfilePreference = userProfilePreferencesService.getUserProfilePreference(user.getUserId());
                User userDetails = new User();
                userDetails.setUserId(user.getUserId());
                userDetails.setLegacyUserId(user.getLegacyUserId());
                userDetails.setLegacyId(user.getLegacyId());
                userDetails.setLoginName(user.getLoginName());
                userDetails.setUserStatus(user.getUserStatus());
                userDetails.setLegacyUser(user.isLegacyUser());
                userDetails.setLegacyAdmin(user.isLegacyAdmin());

                if (userProfilePreference.isUserInfoPreference()) {
                    userDetails.setFirstName(user.getFirstName());
                    userDetails.setMiddleName(user.getMiddleName());
                    userDetails.setSurName(user.getSurName());
                    userDetails.setPrimaryPhone(user.getPrimaryPhone());
                    userDetails.setMobilePhone(user.getMobilePhone());
                    userDetails.setEmailAddress(user.getEmailAddress());
                    userDetails.setSecondaryEmailAddress(user.getSecondaryEmailAddress());
                    userDetails.setPreferredLanguage(user.getPreferredLanguage());

                }
                if (userProfilePreference.isCompanyInfoPreference()) {
                    userDetails.setCompanyName(user.getCompanyName());
                    userDetails.setCompanyId(user.getCompanyId());
                    userDetails.setAddress(user.getAddress());
                    userDetails.setTaxId(user.getTaxId());
                    userDetails.setVatId(user.getVatId());
                    userDetails.setPosition(user.getPosition());
                    userDetails.setDepartment(user.getDepartment());
                }
                if (userProfilePreference.isInttraEntitlementPreference()) {
                    userDetails.setEntitlements(user.getEntitlements());
                    userDetails.setRoles(user.getRoles());
                    userDetails.setLegacyRoles(user.getLegacyRoles());
                }
                return userDetails;
            }
            return user;
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    @GET
    @Timed
    @Path("/invalidate")
    public void invalidateToken(@HeaderParam("Authorization") String authorization, @Context HttpServletRequest request, @Context HttpServletResponse response,
                                @QueryParam("redirect") boolean redirect) throws IOException {
        // Saml Logout only for Grant-Type as password
        Token token = tokenService.getToken(authorization);
        if (PASSWORD.equalsIgnoreCase(token.getGrantType())) {
            if (idpService.requiresSamlLogout(authorization)) {
                try {
                    idpService.initiateSingleLogout(request, response);
                } catch (Exception ex) {
                    log.error("Error during IDP Single Logout", ex);
                }
            } else if (spService.requiresSamlLogout(getUserFromToken(token))) {
                try {
                    spService.initiateSingleLogout(request, response);
                } catch (Exception ex) {
                    log.error("Error during SP Single Logout", ex);
                }
            }
        }

        // Invalidate Inttra token.
        tokenService.invalidateToken(authorization);

        // redirect to login page after token invalidation.
        if(redirect) {
            response.sendRedirect(authServiceConfig.getEnvironmentConfig().getLoginPortalUrl());
        }
    }

    @POST
    @Timed
    @Path("/context")
    public Token switchContext(@Context SecurityContext securityContext,
                               @HeaderParam("Authorization") String authorization,
                               ContextSwitchRequest contextSwitchRequest) {

        final User loggedInUser = validateContextSwitchRequest(authorization, contextSwitchRequest);

        // Get entitlements of the company to switch to (Even for Admin Sudo - Modules restricted @ company level
        Set<String> entitlements = getEntitlementModules(String.valueOf(contextSwitchRequest.getSwitchCompanyId()));
        if (loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID) && loggedInUser.getRoles().contains(SUDO_ADMIN_ROLE)) {
            switch (contextSwitchRequest.getContextSwitchType()) {
                case AdminSudo: { //get all roles possible for entitlements of the company
                    Set<String> rolesForModules = rolesDao.getRolesForModuleList(entitlements);
                    contextSwitchRequest.setSwitchUserId(loggedInUser.getLegacyUserId());
                    return switchToken(authorization, contextSwitchRequest, entitlements, rolesForModules);
                }
                case AdminReadOnly: { //Get only the Read Only Roles for entitlements of the company
                    Set<String> readOnlyRolesForModules = rolesDao.getReadOnlyRolesForModuleList(entitlements);
                    contextSwitchRequest.setSwitchUserId(loggedInUser.getLegacyUserId());
                    return switchToken(authorization, contextSwitchRequest, entitlements, readOnlyRolesForModules);
                }
                case AdminUserSwitch: { // Admin capability to switch to any user of any company
                    User switchUser = userService.getUserByLogin(contextSwitchRequest.getSwitchLoginName());
                    contextSwitchRequest.setSwitchUserId(switchUser.getLegacyUserId());
                    if (!USER_STATUS_ACTIVE.equals(switchUser.getUserStatus())) {
                        throw new WebApplicationException(Response.Status.FORBIDDEN);
                    }
                    return switchToken(authorization, contextSwitchRequest, entitlements, switchUser.getRoles());
                }
                case UserCompanySwitch: { // As User - just switch companies with same roles (user level roles) + Any Company if INTTRA SUDO ADMIN
                    User targetUser = userService.getUserByLogin(contextSwitchRequest.getSwitchLoginName());
                    PTUIUserDetails legacySwitchUser = ptuiUserService.getLegacyUser(targetUser.getUserId(), contextSwitchRequest.getSwitchCompanyId());
                    contextSwitchRequest.setSwitchUserId(legacySwitchUser.getUserId());
                    return switchToken(authorization, contextSwitchRequest, entitlements, targetUser.getRoles());
                }
            }
        }

        if (contextSwitchRequest.getContextSwitchType().equals(ContextSwitchType.UserCompanySwitch)) {
            return performUserCompanySwitch(authorization, contextSwitchRequest, loggedInUser, entitlements);
        } else {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    @POST
    @Timed
    @Path("/reset")
    public Token restoreContext(@Context SecurityContext securityContext,
                                @HeaderParam("Authorization") String authorization) {
        Token token = tokenService.validateToken(authorization);
        User loggedInUser = userService.getUserById(token.getUserId());
        Token restoredToken = tokenService.restoreContextSwitch(authorization);
        restoredToken.setScope(userService.getScope(loggedInUser));
        return restoredToken;
    }

    @GET
    @Timed
    @Path("/ott/{userId}")
    @RolesAllowed({"NETWORK_ADMIN", "REGISTRATION_ADMIN"})
    public Token generateOneTimeTokenForUser(@Context SecurityContext securityContext, @Valid @NotNull @PathParam("userId") Integer userId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        User user = userService.getUserById(userId);
        userService.verifyUserCompany(loggedInUser,user);
        return tokenService.generateOneTimeToken(user, userService.getResetTokenTTLSeconds());
    }

    private Token performUserCompanySwitch(@HeaderParam("Authorization") String authorization, ContextSwitchRequest contextSwitchRequest, User loggedInUser, Set<String> entitlements) {
        if (!(userService.validateCompanyForUser(loggedInUser.getUserId(), contextSwitchRequest.getSwitchCompanyId()))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        try {
            PTUIUserDetails legacySwitchUser = ptuiUserService.getLegacyUser(loggedInUser.getUserId(), contextSwitchRequest.getSwitchCompanyId());
            if (null == legacySwitchUser) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            } else {
                contextSwitchRequest.setSwitchUserId(legacySwitchUser.getUserId());
            }
            return switchToken(authorization, contextSwitchRequest, entitlements, loggedInUser.getRoles());
        } catch (IllegalArgumentException iae) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    private User validateContextSwitchRequest(String authorization, ContextSwitchRequest contextSwitchRequest) {
        if (contextSwitchRequest.getContextSwitchType() == null || contextSwitchRequest.getSwitchCompanyId() == null
                || contextSwitchRequest.getSwitchCompanyId() == 0) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        Token currentToken = tokenService.validateToken(authorization);
        final User loggedInUser = userService.getUserById(currentToken.getUserId());

        if (loggedInUser.isLegacyUser()) {
            throw new WebApplicationException(Response.Status.NOT_IMPLEMENTED);
        }

        /**
         * Validation for Context Switch when users have SUPER_ADMIN ROLE.
         *
         * 1. LoggedIn user has Super Admin role -> Allowed
         * 2. Switch user is not Super Admin -> Allowed
         * 2. LoggedIn user does not have Super Admin, but Switch User has Super Admin role -> Not Allowed
         * 3. When both users have super admin role -> Allowed
         *
         */

        if(contextSwitchRequest.getSwitchUserId() != null) {
            User switchContextUser = userService.getUserById(contextSwitchRequest.getSwitchUserId());
            if (!(userService.isUserSuperAdmin(loggedInUser) || !userService.isUserSuperAdmin(switchContextUser))) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }
        }
        return loggedInUser;
    }


    private Token switchToken(String authorization,
                              ContextSwitchRequest contextSwitchRequest,
                              Set<String> entitlements,
                              Set<String> roles) {
        Token switchedToken = tokenService.setContextSwitch(authorization, contextSwitchRequest);
        boolean isGLVEnabled = userService.isGLVEnabledForCompanyId(contextSwitchRequest.getSwitchCompanyId());
        String scope = Joiner.on(" ").join(roles) + " " + Joiner.on(" ").join(entitlements);
        if (isGLVEnabled) {
            scope = scope + " " + GLV_ENABLED_SCOPE_VALUE;
        }
        switchedToken.setScope(scope);
        return switchedToken;
    }

    private InttraPrincipal buildSwitchedPrincipal(Token token, List<Entitlement> entitlements, Set<String> readOnlyRoles) {
        User user = userService.getUserById(token.getUserId());
        UserCompany userCompany = userService.getCompany(token.getSwitchCompanyId());
        user.setCompanyId(token.getSwitchCompanyId());
        user.setNetworkParticipantId(userCompany.getNetworkParticipantId());
        user.setCompanyName(userCompany.getCompanyName());
        user.setAddress(userCompany.getAddress());
        user.setEntitlements(entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
        user.setRoles(readOnlyRoles);
        return user;
    }

    private Token generateTokenForUser(User inttraUser, String grantType) {
        String scope = userService.getScope(inttraUser);

        Token token = tokenService.generateToken(inttraUser, grantType, getUserJson(inttraUser), scope);
        if (inttraUser.isLegacyUser()) {
            if (inttraUser.getCompanyId().equals(1000) || inttraUser.isForceSecurityUpgrade()) {
                token.setForceSecurityUpgrade(true);
            }
        }

        return token;
    }

    private Token generateTokenForClient(Client client) {
        String scope = Joiner.on(" ").join(client.getRoles()) + " " + Joiner.on(" ").join(client.getEntitlements());
        return tokenService.generateToken(client, CLIENT_CREDENTIALS, getClientJson(client), scope);
    }

    private User getUserFromToken(Token token){
        try {
            if (token.getPrincipalDetails() != null) {
                User user = new ObjectMapper().readValue(token.getPrincipalDetails(), User.class);
                if (null != token.getClientId()) {
                    Optional<PartnerDetail> partnerDetail = partnerDetails.stream().filter(partnerDet -> token.getClientId().equals(partnerDet.getPartnerName())).findAny();
                    if (partnerDetail.isPresent()) {
                        return getPartnerSpecificResponse(user, partnerDetail.get());
                    }
                }
                user.setId(user.getUserId().toString());
                user.setChannel(WEB_CHANNEL);
                user.setPrincipalType(USER_PRINCIPAL_TYPE);
                return user;
            } else {
                throw new WebApplicationException(Response.Status.NO_CONTENT);
            }
        } catch (IOException ioe) {
            log.error("User Info Parse Exception", ioe);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private Client getClientFromToken(Token token){
        try {
            if (token.getPrincipalDetails() != null) {
                return new ObjectMapper().readValue(token.getPrincipalDetails(), Client.class);
            } else {
                throw new WebApplicationException(Response.Status.NO_CONTENT);
            }
        } catch (IOException ioe) {
            log.error("User Info Parse Exception", ioe);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private User getPartnerSpecificResponse(User user, PartnerDetail partnerDetail) {
        if (USER_RESPONSE_TYPE_SIMPLE.equals(partnerDetail.getResponseType())) {
            return User.builder().companyId(user.getCompanyId()).firstName(user.getFirstName()).surName(user.getSurName())
                    .primaryPhone(user.getPrimaryPhone()).emailAddress(user.getEmailAddress()).build();
        } else {
            return user;
        }
    }

    private String getUserJson(User user) {
        final ObjectMapper mapper = new ObjectMapper();
        String userJson;
        try {
            userJson = mapper.writeValueAsString(user);
        } catch (JsonProcessingException e) {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
        return userJson;
    }

    private String getClientJson(Client client) {
        final ObjectMapper mapper = new ObjectMapper();
        String clientJson;
        try {
            clientJson = mapper.writeValueAsString(client);
        } catch (JsonProcessingException e) {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
        return clientJson;
    }

    private InttraPrincipal getInttraPrincipal(Token token, String sudoCompanyId, String sudoModule) {

        if (token == null) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        switch (token.getGrantType()) {
            case CLIENT_CREDENTIALS: {
                return clientService.getInttraPrincipalForClient(getClientFromToken(token), sudoCompanyId, sudoModule);
            }
            case PASSWORD: {
                return Strings.isNullOrEmpty(token.getContextSwitchType()) ? getLoggedInPrincipal(sudoCompanyId, token)
                        : getSudoInttraPrincipal(token);
            }
            case AUTHORIZATION_CODE: {
                return getLoggedInPrincipal(sudoCompanyId, token);
            }
            default: {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        }
    }
    
    private User getLoggedInPrincipal(String sudoInttraCompanyId, Token token) {
        User user = userService.getUserById(token.getUserId());
        if (!Strings.isNullOrEmpty(sudoInttraCompanyId)
                && user.getRoles().contains(SUDO_ADMIN_ROLE)) {
            List<Entitlement> entitlementList = entitlementsService.getEntitlements(sudoInttraCompanyId);
            if (entitlementList != null && entitlementList.size() > 0) {
                user.setEntitlements(entitlementList.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
                user.setCompanyId(Integer.getInteger(sudoInttraCompanyId));
                user.setNetworkParticipantId(entitlementList.get(0).getNetworkParticipantId());
            }
        }
        return user;
    }

    private InttraPrincipal getSudoInttraPrincipal(Token token) {
        if (Strings.isNullOrEmpty(token.getContextSwitchType())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        switch (ContextSwitchType.valueOf(token.getContextSwitchType())) {
            case AdminSudo: {
                List<Entitlement> entitlementList = entitlementsService.getEntitlements(String.valueOf(token.getSwitchCompanyId()));
                Set<String> roles = rolesDao.getRolesForModuleList(entitlementList.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
                return buildSwitchedPrincipal(token, entitlementList, roles);
            }
            case AdminReadOnly: {
                List<Entitlement> entitlementList = entitlementsService.getEntitlements(String.valueOf(token.getSwitchCompanyId()));
                Set<String> readOnlyRoles = rolesDao.getReadOnlyRolesForModuleList(entitlementList.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
                return buildSwitchedPrincipal(token, entitlementList, readOnlyRoles);
            }
            case AdminUserSwitch: {
                //Note: User switch to take Admin to preferred company of the target user -> Admin then have to do a company switch after context change.
                return userService.getUserByLogin(token.getSwitchLoginName());
            }
            case UserCompanySwitch: {
                User user;
                if (!Strings.isNullOrEmpty(token.getSwitchLoginName())) {
                    user = userService.getUserByLogin(token.getSwitchLoginName());
                } else {
                    user = userService.getUserById(token.getUserId());
                }
                UserCompany userCompany = userService.getCompany(token.getSwitchCompanyId());
                user.setLegacyUserId(ptuiUserService.getLegacyUserId(user.getUserId(), token.getSwitchCompanyId()));
                user.setCompanyId(token.getSwitchCompanyId());
                user.setCompanyName(userCompany.getCompanyName());
                user.setAddress(userCompany.getAddress());
                user.setNetworkParticipantId(userCompany.getNetworkParticipantId());
                return user;
            }
            default: {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        }
    }


    private void validateRootPath(Token token, String rootPath) {
        if (token == null) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        if (!Strings.isNullOrEmpty(token.getClientId()) && token.getGrantType().equals(CLIENT_CREDENTIALS)) {
            Client client = getClientFromToken(token);
            entitlementsService.checkEntitlements(client.getEntitlements(), rootPath);
        } else if (!(token.getUserId() == 0) && (token.getGrantType().equals(PASSWORD) || token.getGrantType().equals(AUTHORIZATION_CODE))) {
            User user = getUserFromToken(token);
            entitlementsService.checkEntitlements(user.getEntitlements(), rootPath);
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }


    private Set<String> getEntitlementModules(String inttraCompanyId) {
        List<Entitlement> entitlements = entitlementsService.getEntitlements(inttraCompanyId);
        if (entitlements != null && entitlements.size() > 0) {
            return entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet());
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }
}
