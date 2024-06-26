package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.config.PartnerDetail;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.menus.service.I18nService;
import com.inttra.mercury.sso.saml.services.idp.IdpService;
import com.inttra.mercury.sso.saml.services.sp.SpService;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.UserProfilePreferencesService;
import com.inttra.mercury.utils.misc.AuthHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * {@inheritDoc}
 */
@Singleton
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ExternalAuthResource {
    private static final String TOKEN_COOKIE_KEY_STR = "TOKEN";

    private static final String PASSWORD = "password";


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
    public ExternalAuthResource(AuthServiceConfig authServiceConfig, ClientService clientService, TokenService tokenService, EntitlementsService entitlementsService, UserService userService, RolesDao rolesDao, PTUIUserService ptuiUserService, I18nService i18nService, UserProfilePreferencesService userProfilePreferencesService, IdpService idpService, SpService spService, UIConfigurationService uiConfigurationService) {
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
    @Path(("/authorize"))
    public Response authenticate(@Context HttpServletRequest httpRequest, @Context HttpServletResponse httpResponse, @HeaderParam("iv-user") String login) {

        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        if (e2ProxyEnabled) {
            if (StringUtils.isEmpty(login)) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
            Token token;
            //Get Inttra User from e2Proxy Header
            User user = null;
            boolean regenerateToken = true;
            try {
                user = userService.getUserByLogin(login);
            } catch (Exception e) {
                log.error("User fetch failed for user {} ,Exception {} ", login, e);
            }
            if (user == null) {
                log.error("User {} Not found in inttra.", login);
                //User not provisioned to Inttra. Respond with 404
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            String cookieToken = getTokenFromCookie(httpRequest);
            if (StringUtils.isNotBlank(cookieToken)) {
                try {
                    token = tokenService.validateToken(cookieToken);
                    if (token.getUserId() == user.getUserId()) {
                        regenerateToken = false;
                    } else {
                        // Token not matching with the user .
                        //TBD Regenerate token or throw error.
                    }
                } catch (WebApplicationException wae) {
                    if (wae.getResponse().getStatus() == Response.Status.UNAUTHORIZED.getStatusCode()) {
                        // Token expired/unauthorised. Regenerating token
                    } else {
                        throw wae;
                    }
                }

            }
            if (regenerateToken) {
                /** Generate token */
                user.setRoles(userService.getRolesForMigratedUser(user.getCompanyId(), user.isLegacyAdmin()));
                user.setLegacyRoles(userService.getLegacyRoleObjects(user).stream().map(UserRole::getRole).collect(Collectors.toSet()));

                token = generateTokenForUser(user, PASSWORD);

                // Evaluate domains
                String primaryDomain = AuthHelper.getDomain(httpRequest);
                String secondaryDomain = AuthHelper.getOtherDomain(primaryDomain);

                // Add cookies
                AuthHelper.addTokenCookie(httpResponse, token.getAccessToken(), primaryDomain);
                httpResponse.addCookie(AuthHelper.buildScopeCookie(token.getScope(), primaryDomain));
                httpResponse.addCookie(AuthHelper.buildDomainSwitchCookie(uiConfigurationService.getDomainSwitchFlag(), primaryDomain));

                if (token.getPrincipal() != null && token.getPrincipal() instanceof User) {
                    String languageCode = i18nService.toLanguageCode(user.getPreferredLanguage());
                    httpResponse.addCookie(AuthHelper.buildLanguagePreferenceCookie(languageCode, primaryDomain));
                }
            }
            return Response.status(Response.Status.OK).build();
        } else {
            return Response.status(Response.Status.NOT_IMPLEMENTED).build();
        }
    }


    @GET
    @Path(("/e2proxyflag"))
    @Produces(MediaType.APPLICATION_JSON)
    public Response getE2ProxyEnabled() {
        boolean e2ProxyEnabled = uiConfigurationService.getE2ProxyEnabled();
        Map<String, String> configurations = Map.of("e2ProxyEnabled",String.valueOf(e2ProxyEnabled));
        return Response.status(Response.Status.OK).entity(configurations).build();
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


    private String getTokenFromCookie(HttpServletRequest httpRequest) {
        if (httpRequest.getCookies() != null) {
            if (httpRequest.getCookies() != null) {
                for (Cookie cookie : httpRequest.getCookies()) {
                    if (cookie.getName().equals(TOKEN_COOKIE_KEY_STR)) {
                        return cookie.getValue();
                    }
                }
            }
        }
        return null;
    }

}




