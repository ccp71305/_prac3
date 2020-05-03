package com.inttra.mercury.users.providers.ptui.services;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.inject.Inject;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.providers.ptui.model.ContactDetails;
import com.inttra.mercury.users.providers.ptui.model.PTUIRequest;
import com.inttra.mercury.users.providers.ptui.model.PTUIResponse;
import com.inttra.mercury.users.providers.ptui.model.PTUIRole;
import com.inttra.mercury.users.providers.ptui.model.PTUIUser;
import com.inttra.mercury.users.providers.ptui.model.UserCreateRequest;
import com.inttra.mercury.users.providers.ptui.model.UserRoleRequest;
import com.inttra.mercury.users.providers.ptui.model.UserRoleResponse;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.ProcessingException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Slf4j
public class PTUIUserMgmtService {

    public static final String LEGACY_ROLE_TYPE = "legacy";
    public static final String PTUI_STATUS_SUCCESS = "OK";
    public static final String APPLICATION_JSON_CHARSET_UTF_8 = "application/json; charset=UTF-8";
    private static final String DUMMY_PHONE_NUMBER = "9999999999";
    private AuthServiceConfig authServiceConfig;
    private Client jerseyClient;
    private String accessToken;
    private Integer adminUserId;
    private Integer adminCompanyId;

    public final String PTUI_CREATE_USER_SERVICE_URL;
    public final String PTUI_UPDATE_USER_SERVICE_URL;
    public final String PTUI_GET_ROLE_SERVICE_URL;
    public final String PTUI_UPDATE_ROLE_SERVICE_URL;

    public final String AUTH_SERVICE_URL;
    public final String AUTH_SERVICE_VALIDATE_URL;
    public final String PTUI_ADMIN_USER;
    public final String PTUI_ADMIN_SECRET;

    public Random random;

    @Inject
    public PTUIUserMgmtService(AuthServiceConfig authServiceConfig, Client jerseyClient) {
        this.authServiceConfig = authServiceConfig;
        this.jerseyClient = jerseyClient;

        this.PTUI_CREATE_USER_SERVICE_URL = authServiceConfig.getPtuiConfig().getCreateUserURL();
        this.PTUI_UPDATE_USER_SERVICE_URL = authServiceConfig.getPtuiConfig().getUpdateUserURL();
        this.PTUI_GET_ROLE_SERVICE_URL = authServiceConfig.getPtuiConfig().getGetRolesURL();
        this.PTUI_UPDATE_ROLE_SERVICE_URL = authServiceConfig.getPtuiConfig().getUpdateRolesURL();

        this.AUTH_SERVICE_URL = authServiceConfig.getPtuiConfig().getNetworkAuthURL();
        this.AUTH_SERVICE_VALIDATE_URL = AUTH_SERVICE_URL + "/validate";
        this.PTUI_ADMIN_USER = authServiceConfig.getPtuiConfig().getAdminUserId();
        this.PTUI_ADMIN_SECRET = authServiceConfig.getPtuiConfig().getAdminPassword();
        random = new Random();
    }

    public User createUser(User user) {
        validateToken();

        List<PTUIRole> ptuiRoles = new ArrayList<>();
        if (user.getLegacyRoles() != null) {
            user.getLegacyRoles().forEach(userRole -> ptuiRoles.add(PTUIRole.builder().id(userRole).build()));
        }

        ContactDetails contactDetails = ContactDetails.builder()
                .firstName(user.getFirstName())
                .middleName(user.getMiddleName())
                .surName(user.getSurName())
                .primaryPhone(Strings.isNullOrEmpty(user.getPrimaryPhone()) ? DUMMY_PHONE_NUMBER : user.getPrimaryPhone())
                .mobilePhone(user.getMobilePhone())
                .fax(user.getFax())
                .emailAddress(user.getEmailAddress())
                .build();

        String loginName = user.getCompanyId() + "_" + user.getLoginName();
        if (loginName.length() > 59) {
            loginName = loginName.substring(59);
        }

        PTUIRequest ptuiRequest = PTUIRequest
                .builder().userCreateRequest(
                        UserCreateRequest.builder()
                                .loggedInUserId(String.valueOf(adminUserId)).loggedInCompanyId(String.valueOf(adminCompanyId))
                                .user(PTUIUser.builder()
                                        .companyId(String.valueOf(user.getCompanyId())).companyName(user.getCompanyName())
                                        .loginName(loginName).roles(ptuiRoles).userAccountStatus("1")
                                        .contactDetails(contactDetails)
                                        .roles(ptuiRoles)
                                        .build())
                                .build())
                .build();
        log.info(ptuiRequest.toString());
        Gson gson = new Gson();

        Invocation.Builder invocationBuilder = jerseyClient.target(PTUI_CREATE_USER_SERVICE_URL).request();
        Entity requestEntity = Entity.entity(gson.toJson(ptuiRequest), APPLICATION_JSON_CHARSET_UTF_8);
        Response response = invocationBuilder.cookie("TOKEN", accessToken).accept(APPLICATION_JSON_CHARSET_UTF_8).put(requestEntity);

        if (!(response.getStatus() == 200)) {
            int responseStatus = response.getStatus();
            response.close();
            throw new WebApplicationException(responseStatus);
        }

        PTUIResponse ptuiResponse = response.readEntity(PTUIResponse.class);
        log.info(ptuiResponse.toString());
        if(ptuiResponse.getStatus().equalsIgnoreCase(PTUI_STATUS_SUCCESS)) {
            return User.builder().legacyUserId(Integer.parseInt(ptuiResponse.getContent().getUserEditViewResponse().getUser().getUserId())).build();
        } else if (ptuiResponse.getErrordescription().equals("UserName already Exists")) {
            user.setLoginName(user.getLoginName() + "_" + random.nextInt(10000));
            return createUser(user);
        } else {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    //TODO Optimize performance, validates tokens too frequently, switch to lazy validation retry on 401.  
    public List<UserRole> getUserRoles(Integer legacyUserId, Integer userId, Integer userCompanyId) {
        validateToken();

        String getRoleURL = PTUI_GET_ROLE_SERVICE_URL.replace("{userId}", String.valueOf(legacyUserId));
        Invocation.Builder invocationBuilder = jerseyClient.target(getRoleURL).request();
        Response response = null;
        for (int i = 0; i < 3; i++) {
            try {
                response = invocationBuilder.cookie("TOKEN", accessToken).get();
                break;
            }
            catch (ProcessingException pe) {
                log.error("ProcessingException occurred while calling GET  to following service: " + getRoleURL + ": " + pe.getMessage());
            }
        }

        if (response != null && response.getStatus() == 200) {
            PTUIResponse ptuiResponse = response.readEntity(PTUIResponse.class);
            List<UserRole> userRoles = new ArrayList<>();

            if (ptuiResponse.getStatus().equalsIgnoreCase(PTUI_STATUS_SUCCESS) &&
                    ptuiResponse.getContent() != null &&
                    ptuiResponse.getContent().getUserRoleResponse() != null &&
                    ptuiResponse.getContent().getUserRoleResponse().getExistingRoles() != null) {
                ptuiResponse.getContent().getUserRoleResponse().getExistingRoles().forEach(ptuiRole ->
                        userRoles.add(UserRole.builder().userId(userId).inttraCompanyId(userCompanyId)
                                .role(ptuiRole.getId()).description(ptuiRole.getDescription())
                                .name(ptuiRole.getName()).type(LEGACY_ROLE_TYPE).build()));
            }

            return userRoles;
        }

        // return empty list of PTUI getRoles failed.
        return Collections.emptyList();
    }

    public void updateUserRoles (Integer userId, Integer companyId, List<UserRole> roles) {
        validateToken();

        List<PTUIRole> ptuiRoles = new ArrayList<>();
        UserRoleRequest userRoleRequest = new UserRoleRequest();

        if (roles != null && roles.size() > 0) {
            roles.forEach(userRole -> ptuiRoles.add(PTUIRole.builder().id(userRole.getRole()).build()));
            userRoleRequest = UserRoleRequest.builder()
                    .userRoleResponse(UserRoleResponse.builder()
                            .userId(String.valueOf(userId)).companyId(String.valueOf(companyId))
                            .loggedInCompanyId(String.valueOf(adminCompanyId))
                            .loggedInUserId(String.valueOf(adminUserId))
                            .newRoles(ptuiRoles)
                            .build())
                    .build();
        }
        log.info("UpdateUserRoles- Request" + JsonSupport.toJson(userRoleRequest));
        Invocation.Builder invocationBuilder = jerseyClient.target(PTUI_UPDATE_ROLE_SERVICE_URL).request();
        Entity requestEntity = Entity.entity(userRoleRequest, MediaType.APPLICATION_JSON);
        Response response = invocationBuilder.cookie("TOKEN", accessToken).post(requestEntity);

        if (!(response.getStatus() == 200)) {
            int responseStatus = response.getStatus();
            response.close();
            throw new WebApplicationException(responseStatus);
        }

        response.close();
    }

    private void validateToken() {
        if (Strings.isNullOrEmpty(accessToken)) {
            authenticateAdminUser();
        }

        try {
            validateAdminUser();
        } catch (WebApplicationException wae) {
            if (wae.getResponse().getStatus() == 401) {
                log.info("Generating New Token");
                authenticateAdminUser();
            } else {
                log.error("Token Generation Error", wae);
                throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
            }
        }
    }

    private void authenticateAdminUser(){
        Invocation.Builder invocationBuilder = jerseyClient.target(AUTH_SERVICE_URL).request();
        String request = "{\"grant_type\": \"password\", \"username\": \"" + PTUI_ADMIN_USER + "\", \"password\": \"" + PTUI_ADMIN_SECRET + "\"}";
        Entity requestEntity = Entity.entity(request, MediaType.APPLICATION_JSON);
        Response response = invocationBuilder.accept(MediaType.APPLICATION_JSON).post(requestEntity);
        if (!(response.getStatus() == 200)) {
            int responseStatus = response.getStatus();
            response.close();
            throw new WebApplicationException(responseStatus);
        }
        Token token = response.readEntity(Token.class);
        this.accessToken = token.getAccessToken();
        this.adminUserId = token.getUserId();
        this.adminCompanyId = 1000;
    }

    private void validateAdminUser(){
        Invocation.Builder invocationBuilder = jerseyClient.target(AUTH_SERVICE_VALIDATE_URL).request();
        Response response = invocationBuilder
                .accept(MediaType.APPLICATION_JSON)
                .header("Authorization", accessToken)
                .header("rootPath", "network")
                .get();
        if (!(response.getStatus() == 200)) {
            log.info("Admin User Token Validation Failed");
            int responseStatus = response.getStatus();
            response.close();
            throw new WebApplicationException(responseStatus);
        }
        response.close();
    }

}
