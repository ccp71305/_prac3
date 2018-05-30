package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.*;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.auth.providers.okta.OktaAuthenticator;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.PartnerDetail;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.utils.email.EmailValidator;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * {@inheritDoc}
 */
@SuppressWarnings("Duplicates")
@Singleton
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class AuthResource {

    public static final String SUDO_CLIENT_TYPE = "SUDO_CLIENT";
    private static final String CLIENT_CREDENTIALS = "client_credentials";
    private static final String SESSION_KEY = "session_key";
    private static final String PASSWORD = "password";

    private static final String USER_RESPONSE_TYPE_SIMPLE = "simple";
    private static final String ONE_TIME_USE = "OneTimeUse";
    public static final String SUDO_ADMIN_ROLE = "SUDO_ADMIN";
    public static final String API_CHANNEL = "API";
    public static final String CLIENT_PRINCIPAL_TYPE = "Client";
    public static final String WEB_CHANNEL = "WEB";
    public static final String USER_PRINCIPAL_TYPE = "User";
    public static final String LEGACY_USER_PRINCIPAL_TYPE = "LegacyUser";
    public static final Integer INTTRA_COMPANY_ID = 1000;

    private final List<PartnerDetail> partnerDetails;
    private final ClientService clientService;
    private final TokenService tokenService;
    private final PtuiAuthenticator ptuiAuthenticator;
    private final OktaAuthenticator oktaAuthenticator;
    private final EntitlementsService entitlementsService;
    private final UserService userService;
    private final PTUIUserService ptuiUserService;
    private final RolesDao rolesDao;
    private final EmailValidator emailValidator;

    @Inject
    public AuthResource(ApplicationConfiguration applicationConfiguration,
                        ClientService clientService, TokenService tokenService,
                        PtuiAuthenticator ptuiAuthenticator, OktaAuthenticator oktaAuthenticator,
                        EntitlementsService entitlementsService, UserService userService, RolesDao rolesDao,
                        PTUIUserService ptuiUserService, EmailValidator emailValidator) {
        this.clientService = clientService;
        this.tokenService = tokenService;
        this.ptuiAuthenticator = ptuiAuthenticator;
        this.oktaAuthenticator = oktaAuthenticator;
        this.entitlementsService = entitlementsService;
        this.userService = userService;
        this.partnerDetails = applicationConfiguration.getPartnerDetails();
        this.rolesDao = rolesDao;
        this.ptuiUserService = ptuiUserService;
        this.emailValidator = emailValidator;
    }

    @GET
    @Timed
    public Token authenticate(@HeaderParam("client_id") String client_id,
                              @HeaderParam("client_secret") String client_secret,
                              @HeaderParam("username") String username,
                              @HeaderParam("password") String password,
                              @NotNull @HeaderParam("grant_type") String grant_type,
                              @HeaderParam("code") String code) {
        switch (grant_type) {
            case CLIENT_CREDENTIALS: {
                Client client = clientService.validateCredentials(client_id, client_secret, grant_type);
                if (client == null) {
                    throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                }
                return generateTokenForClient(client);
            }
            case SESSION_KEY: {
                if (Strings.isNullOrEmpty(code)) {
                    throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                }
                return generateTokenForUser(ptuiAuthenticator.authenticate(code), SESSION_KEY);
            }
            default: {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }
    }

    @POST
    @Timed
    public Token authenticate(AuthRequest authRequest) {
        if (authRequest.getGrantType() == null || (!authRequest.getGrantType().equals(PASSWORD)) ||
                Strings.isNullOrEmpty(authRequest.getUsername()) || Strings.isNullOrEmpty(authRequest.getPassword())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        try {
            User inttraUser = userService.getUser(authRequest.getUsername());
            oktaAuthenticator.loginUser(inttraUser.getLoginName(), authRequest.getPassword());
            return generateTokenForUser(inttraUser, PASSWORD);
        } catch (WebApplicationException wae) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.validateUserLogin(authRequest.getUsername(), authRequest.getPassword());
            return generateTokenForUser(buildUserFromLegacyUser(ptuiUserDetails), PASSWORD);
        }
    }

    @GET
    @Timed
    @Path("/token")
    public Token exchangeOktaSessionTokenForNetworkToken(@QueryParam("sessionToken") String sessionToken) {
        User user = oktaAuthenticator.validateSessionToken(sessionToken);
        User inttraUser = userService.getUser(user.getLoginName());
        Token token = tokenService.generateToken(inttraUser, PASSWORD, null);
        if (inttraUser.getRoles() != null) {
            token.setScope(Joiner.on(" ").join(inttraUser.getRoles()) + " " + Joiner.on(" ").join(inttraUser.getEntitlements()));
        }
        return token;
    }

    @GET
    @Timed
    @Path("/principal")
    public InttraPrincipal getPrincipal(@HeaderParam("Authorization") String access_token,
                                        @HeaderParam("sudoCompanyId") String sudoInttraCompanyId,
                                        @HeaderParam("sudoModule") String sudoModule) {
        Token token = tokenService.validateToken(access_token);

        if (!Strings.isNullOrEmpty(token.getClientId()) && token.getGrantType().equals(CLIENT_CREDENTIALS)) {
            return getInttraPrincipalForClient(token.getClientId(), sudoInttraCompanyId, sudoModule);
        }

        if (!(token.getUserId() == 0) && (token.getGrantType().equals(PASSWORD))) {
            if (!(Strings.isNullOrEmpty(token.getSessionSwitchType()))) {
                switch (SessionSwitchType.valueOf(token.getSessionSwitchType())) {
                    case adminSudo: {
                        Set<String> entitlements = entitlementsService.getEntitlementModules(String.valueOf(token.getSessionCompanyId()));
                        List<Entitlement> entitlementList = entitlementsService.getEntitlements(String.valueOf(token.getSessionCompanyId()));
                        Set<String> userRoles = new HashSet<>();
                        entitlements.forEach(entitlement -> userRoles.addAll(rolesDao.getRolesForModule(entitlement)));
                        User user = getUserById(token.getUserId());
                        user.setCompanyId(token.getSessionCompanyId());
                        user.setNetworkParticipantId(entitlementList.get(0).getNetworkParticipantId());
                        user.setEntitlements(entitlements);
                        user.setRoles(userRoles);
                        return user;
                    }
                    case adminReadOnly: {
                        Set<String> entitlements = entitlementsService.getEntitlementModules(String.valueOf(token.getSessionCompanyId()));
                        List<Entitlement> entitlementList = entitlementsService.getEntitlements(String.valueOf(token.getSessionCompanyId()));
                        Set<String> userRoles = new HashSet<>();
                        entitlements.forEach(entitlement -> userRoles.addAll(rolesDao.getReadOnlyRolesForModule(entitlement)));
                        User user = getUserById(token.getUserId());
                        user.setCompanyId(token.getSessionCompanyId());
                        user.setNetworkParticipantId(entitlementList.get(0).getNetworkParticipantId());
                        user.setEntitlements(entitlements);
                        user.setRoles(userRoles);
                        return user;
                    }
                    case adminUserSwitch: {
                        if (Strings.isNullOrEmpty(token.getSessionLoginName())) {
                            throw new WebApplicationException(Response.Status.BAD_REQUEST);
                        }
                        return userService.getUser(token.getSessionLoginName());
                    }
                    case userCompanySwitch: {
                        Set<String> entitlements = entitlementsService.getEntitlementModules(String.valueOf(token.getSessionCompanyId()));
                        List<Entitlement> entitlementList = entitlementsService.getEntitlements(String.valueOf(token.getSessionCompanyId()));
                        User user = getUserById(token.getUserId());
                        user.setEntitlements(entitlements);
                        user.setCompanyId(token.getSessionCompanyId());
                        user.setNetworkParticipantId(entitlementList.get(0).getNetworkParticipantId());
                        return user;
                    }
                    default: {
                        return getUserById(token.getUserId());
                    }
                }
            } else {
                return getUserById(token.getUserId());
            }
        }

        throw new WebApplicationException(Response.Status.UNAUTHORIZED);
    }

    @GET
    @Timed
    @Path("/validate")
    public Token validateToken(@HeaderParam("Authorization") String access_token, @HeaderParam("rootPath") String rootPath) {
        Token token = tokenService.validateToken(access_token);
        if (!Strings.isNullOrEmpty(token.getClientId()) && token.getGrantType().equals(CLIENT_CREDENTIALS)) {
            Client client = clientService.getClient(token.getClientId());
            entitlementsService.checkEntitlements(client.getNetworkParticipantId(), rootPath);
            checkRoles(token, client);
        } else if (!(token.getUserId() == 0) && (token.getGrantType().equals(PASSWORD) )) {
            User user = getUserById(token.getUserId());
            if (user.isLegacyUser()) {
                entitlementsService.checkLegacyUserEntitlements(user.getNetworkParticipantId(), rootPath);
            } else {
                entitlementsService.checkEntitlements(user.getNetworkParticipantId(), rootPath);
            }
            checkRoles(token, user);
        } else if (token.getGrantType().equals(SESSION_KEY)) {
            entitlementsService.checkEntitlementsForSessionKeyGrant(rootPath);
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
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
            Token oneTimeToken = tokenService.generateToken(client, SESSION_KEY, token.getUserDetails());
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
            if (token.getTokenExpiryType().equals(ONE_TIME_USE)) {
                invalidateToken(authorization);
            }

            switch (token.getGrantType()) {
                case SESSION_KEY: {
                    return getUserFromToken(token);
                }
                case PASSWORD: {
                    return getUserById(token.getUserId());
                }
                default: {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                }
            }
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @Path("/invalidate")
    public void invalidateToken(@HeaderParam("Authorization") String authorization) {
        tokenService.invalidateToken(authorization);
    }

    @POST
    @Timed
    @Path("/switchSession")
    public Token switchSession(@Context SecurityContext securityContext,
                               @HeaderParam("Authorization") String authorization,
                               SessionSwitchRequest sessionSwitchRequest) {
        if (sessionSwitchRequest.getSessionSwitchType() == null
                || sessionSwitchRequest.getSessionCompanyId() == null
                || sessionSwitchRequest.getSessionCompanyId() == 0) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        //TODO: Role Checks
        Token switchedToken;
        String scope = "";

        final User currentUser = (User) securityContext.getUserPrincipal();

        // Get entitlements of the company to switch to (Even for Admin Sudo - Modules restricted @ company level
        Set<String> entitlements = entitlementsService.getEntitlementModules(String.valueOf(sessionSwitchRequest.getSessionCompanyId()));
        if (currentUser.getCompanyId().equals(INTTRA_COMPANY_ID)) {
            switch (sessionSwitchRequest.getSessionSwitchType()) {
                case adminSudo: { //get all roles possible for entitlements of the company
                    Set<String> userRoles = new HashSet<>();
                    entitlements.forEach(entitlement -> userRoles.addAll(rolesDao.getRolesForModule(entitlement)));
                    scope = (Joiner.on(" ").join(userRoles) + " " + Joiner.on(" ").join(entitlements));
                    break;
                }
                case adminReadOnly: { //Get only the Read Only Roles for entitlements of the company
                    Set<String> userRoles = new HashSet<>();
                    entitlements.forEach(entitlement -> {
                        Set<String> rolesForModule = rolesDao.getReadOnlyRolesForModule(entitlement);
                        if (rolesForModule != null &&rolesForModule.size() > 0) {
                            userRoles.addAll(rolesForModule);
                        }
                    });
                    scope = (Joiner.on(" ").join(userRoles) + " " + Joiner.on(" ").join(entitlements));
                    break;
                }
                case adminUserSwitch: { // Admin capability to switch to any user of any company
                    if (!(Strings.isNullOrEmpty(sessionSwitchRequest.getSessionLoginName()))) {
                        User switchUser = userService.getUser(sessionSwitchRequest.getSessionLoginName());
                        scope = (Joiner.on(" ").join(switchUser.getRoles()) + " " + Joiner.on(" ").join(entitlements));
                    } else {
                        throw new WebApplicationException(Response.Status.BAD_REQUEST);
                    }
                    break;
                }
                case userCompanySwitch: { // As User - just switch companies with same roles (user level roles)
                    scope = (Joiner.on(" ").join(currentUser.getRoles()) + " " + Joiner.on(" ").join(entitlements));
                    break;
                }
            }
            switchedToken = tokenService.setSessionSwitch(authorization, sessionSwitchRequest);
            switchedToken.setScope(scope);
            return switchedToken;
        }

        if (sessionSwitchRequest.getSessionSwitchType().equals(SessionSwitchType.userCompanySwitch)) {
            //TODO: Validate if the user is available in requested company (1 User:Many Companies scenario)
            //TODO: Roles are still @ User Level (not User-Company) - Revisit this

            scope = (Joiner.on(" ").join(currentUser.getRoles()) + " " + Joiner.on(" ").join(entitlements));
            switchedToken = tokenService.setSessionSwitch(authorization, sessionSwitchRequest);
            switchedToken.setScope(scope);
            return switchedToken;
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    @POST
    @Timed
    @Path("/restoreSession")
    public Token restoreSession(@Context SecurityContext securityContext,
                               @HeaderParam("Authorization") String authorization) {
        Token token = tokenService.validateToken(authorization);

        User inttraUser = getUserById(token.getUserId());
        String scope = Joiner.on(" ").join(inttraUser.getRoles()) + " " + Joiner.on(" ").join(inttraUser.getEntitlements());

        Token restoredToken = tokenService.restoreSessionSwitch(authorization);
        restoredToken.setScope(scope);
        return restoredToken;
    }

    private Token generateTokenForUser(User inttraUser, String grantType) {
        Token token = tokenService.generateToken(inttraUser, grantType, getUserJson(inttraUser));
        token.setScope(Joiner.on(" ").join(inttraUser.getRoles()) + " " + Joiner.on(" ").join(inttraUser.getEntitlements()));
        return token;
    }

    private Token generateTokenForClient(Client client) {
        Token token = tokenService.generateToken(client, CLIENT_CREDENTIALS, null);

        if (client.getRoles() != null && client.getEntitlements() != null) {
            token.setScope(Joiner.on(" ").join(client.getRoles()) + " " + Joiner.on(" ").join(client.getEntitlements()));
            return token;
        }

        throw new WebApplicationException(Response.Status.UNAUTHORIZED);
    }

    private User getUserFromToken(Token token){
        try {
            if (token.getUserDetails() != null) {
                User user = new ObjectMapper().readValue(token.getUserDetails(), User.class);
                if (null != token.getClientId()) {
                    Optional<PartnerDetail> partnerDetail = partnerDetails.stream().filter(partnerDet -> token.getClientId().equals(partnerDet.getPartnerName())).findAny();
                    if (partnerDetail.isPresent()) {
                        return getPartnerSpecificResponse(user, partnerDetail.get());
                    }
                }
                user.setId(user.getUserId().toString());
                user.setChannel(WEB_CHANNEL);
                user.setPrincipalType(LEGACY_USER_PRINCIPAL_TYPE);
                return user;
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

    private void checkRoles(Token token, InttraPrincipal inttraPrincipal) {
        if (inttraPrincipal != null && inttraPrincipal.getRoles() != null && inttraPrincipal.getRoles().size() > 0) {
            token.setScope(Joiner.on(" ").join(inttraPrincipal.getRoles()));
        } else {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    private InttraPrincipal getInttraPrincipalForClient(String clientId, String sudoInttraCompanyId, String sudoModule) {
        Client client = clientService.getClient(clientId);
        client.setId(client.getClientId());
        client.setChannel(API_CHANNEL);
        client.setPrincipalType(CLIENT_PRINCIPAL_TYPE);

        if (!Strings.isNullOrEmpty(sudoInttraCompanyId) && !Strings.isNullOrEmpty(sudoModule)) {
            if (client.getRoles().contains(SUDO_ADMIN_ROLE)) {
                List<Entitlement> entitlementsForSUDOCompany = entitlementsService.getEntitlements(sudoInttraCompanyId);
                if (entitlementsForSUDOCompany != null && entitlementsForSUDOCompany.stream().anyMatch(entitlement -> entitlement.getModule().equals(sudoModule))) {
                    int networkParticipantId = entitlementsForSUDOCompany.get(0).getNetworkParticipantId();
                    Set<String> rolesForModule = rolesDao.getRolesForModule(sudoModule);
                    Client sudoClient = Client.builder().companyId(Integer.parseInt(sudoInttraCompanyId))
                            .networkParticipantId(networkParticipantId)
                            .clientType(SUDO_CLIENT_TYPE)
                            .roles(rolesForModule)
                            .build();
                    sudoClient.setId(client.getClientId());
                    sudoClient.setChannel(API_CHANNEL);
                    sudoClient.setPrincipalType(CLIENT_PRINCIPAL_TYPE);
                    return sudoClient;
                } else {
                    throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                }
            } else {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        }

        return client;
    }

    private User getUserById(int userId) {
        try {
            User user = userService.getUser(userId);
            user.setId(user.getUserId().toString());
            user.setChannel(WEB_CHANNEL);
            user.setPrincipalType(USER_PRINCIPAL_TYPE);
            return user;
        } catch (WebApplicationException wae) {
            PTUIUserDetails ptuiUserDetails = ptuiUserService.getUserDetailsByUserId(userId);

            if (ptuiUserDetails == null) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }

            User user = buildUserFromLegacyUser(ptuiUserDetails);
            user.setId(user.getUserId().toString());
            user.setChannel(WEB_CHANNEL);
            user.setPrincipalType(USER_PRINCIPAL_TYPE);
            return user;
        }
    }

    private User buildUserFromLegacyUser(PTUIUserDetails ptuiUserDetails) {
        User inttraUser = User.builder().loginName(ptuiUserDetails.getLoginName())
                .userId(ptuiUserDetails.getUserId()).loginName(ptuiUserDetails.getLoginName())
                .companyId(Integer.parseInt(ptuiUserDetails.getInttraCompanyId())).networkParticipantId(ptuiUserDetails.getNetworkParticipantId())
                .primaryPhone(ptuiUserDetails.getPrimaryPhone()).mobilePhone(ptuiUserDetails.getMobilePhone())
                .emailAddress(ptuiUserDetails.getEmailAddress())
                .firstName(ptuiUserDetails.getFirstName()).surName(ptuiUserDetails.getSurname()).middleName(ptuiUserDetails.getMiddleName())
                .position(ptuiUserDetails.getPosition()).department(ptuiUserDetails.getDepartment())
                .preferredLanguage(ptuiUserDetails.getPreferredLanguage()).lastLegalAgreementId(ptuiUserDetails.getLastLegalAgreementId())
                .build();
        inttraUser.setEntitlements(new HashSet<>(Arrays.asList("OceanSchedule", "Network")));
        inttraUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER")));
        inttraUser.setLegacyUser(true);
        return inttraUser;
    }
}
