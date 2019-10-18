package com.inttra.mercury.ums.services.client.user;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.ums.model.user.UserCompany;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.services.client.ServiceClient;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Named;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
public class UserClient {

    private final String SERVICE_KEY = "users";
    private final ServiceDefinition definition;
    private final ServiceClient serviceClient;

    private final String PATH_LIST_PATTERN = "%s/list";
    private final String PATH_USER_COMPANY_PATTERN = "%s/%s/companies";
    private final String PATH_UPDATE_USER_PATTERN = "%s/%s";
    private final String PATH_COMPANY_ROLES_PATTERN = "%s/roles";
    private final String PATH_ROLES_FOR_USER_PATTERN = "%s/%s/roles";

    @Inject
    public UserClient(@Named(SERVICE_KEY) ServiceDefinition definition, final ServiceClient serviceClient) {
        this.definition = definition;
        this.serviceClient = serviceClient;
    }

    public List<User> getAllUsersForCompanyId(String token, int inttraCompanyId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.put("inttraCompanyId", Collections.singletonList(inttraCompanyId));
        Optional<List<User>> result = serviceClient.get(token,  String.format(PATH_LIST_PATTERN,definition.getUri()), params, new GenericType<List<User>>(){});
        return result.orElse(Collections.emptyList());
    }

    public User getInttraUser(String token, String loginName) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put("login", Collections.singletonList(loginName));
        Optional<List<User>> result = serviceClient.get(token, String.format(PATH_LIST_PATTERN,definition.getUri()), params, new GenericType<List<User>>(){});
        return result.isPresent() && !result.get().isEmpty() ? result.get().get(0) : null;
    }

    public User createUser(String token, User user) {
        User createdUser = serviceClient.post(token, definition.getUri(), user, User.class);
        return createdUser;
    }

    public User updateUser(String token, User user) {
        User createdUser = serviceClient.post(token, String.format(PATH_UPDATE_USER_PATTERN,  definition.getUri(), user.getId()), user, User.class);
        return createdUser;
    }

    public List<UserCompany> getLinkedCompaniesForUser(String token, User user) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        Optional<List<UserCompany>> userLinkedCompanies = serviceClient.get(token, String.format(PATH_USER_COMPANY_PATTERN, definition.getUri(), user.getId()), params, new GenericType<List<UserCompany>>(){});
        return userLinkedCompanies.orElse(Collections.emptyList());
    }

    public void linkCompanies(String token, List<UserCompany> companiesTobelinked, User user) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        serviceClient.post(token, String.format(PATH_USER_COMPANY_PATTERN, definition.getUri(), user.getId()), companiesTobelinked, new GenericType<List<UserCompany>>(){});
    }

    public List<UserRole> getUserRolesForCompany(String token, String inttraCompanyId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.add("inttraCompanyId", Integer.parseInt(inttraCompanyId));
        Optional<List<UserRole>> resultList = serviceClient.get(token, String.format(PATH_COMPANY_ROLES_PATTERN, definition.getUri()), params, new GenericType<List<UserRole>>(){});
        return resultList.orElse(Collections.emptyList());
    }

    public List<UserRole> getRolesForUserId(String token, int userId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<List<UserRole>> resultList = serviceClient.get(token, String.format(PATH_ROLES_FOR_USER_PATTERN, definition.getUri(), userId), params, new GenericType<List<UserRole>>(){});
        return resultList.orElse(Collections.emptyList());
    }

    public void addRoles(String token, int userId, List<UserRole> userRoles) {
        serviceClient.post(token, String.format(PATH_ROLES_FOR_USER_PATTERN, definition.getUri(), userId), userRoles, (Class<Object>) null);
    }
}
