package com.inttra.mercury.ums.services.client;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.ums.model.user.UserCompany;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.ums.misc.Constants.E2OPEN_IDP_PROVIDER_NAMES;

/**
 * Userclient used to interact with Auth/UserService.
 */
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
    private final String PARAMETER_INTTRACOMPANYID = "inttraCompanyId";
    private final String PATH_UNLOCK_USER = "%s/unlock";
    private final String PARAMETER_LOGIN = "login";
    private final String PATH_REMOVE_USER = "%s/%s/remove";


    @Inject
    public UserClient(@Named(SERVICE_KEY) ServiceDefinition definition, final ServiceClient serviceClient) {
        this.definition = definition;
        this.serviceClient = serviceClient;
    }

    /**
     * Get all users from the given companyId
     * @param token
     * @param inttraCompanyId
     * @return return List of Users.
     */
    public List<User> getAllUsersForCompanyId(String token, int inttraCompanyId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.put(PARAMETER_INTTRACOMPANYID, Collections.singletonList(inttraCompanyId));
        Optional<List<User>> result = serviceClient.get(token,  String.format(PATH_LIST_PATTERN, definition.getUri()),
                params, new GenericType<List<User>>(){});
        return result.orElse(Collections.emptyList());
    }

    /**
     * Get InttraUser from loginname
     * @param token
     * @param loginName
     * @return User
     */
    public User getInttraUser(String token, String loginName) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put(PARAMETER_LOGIN, Collections.singletonList(loginName));
        Optional<List<User>> result = serviceClient.get(token, String.format(PATH_LIST_PATTERN, definition.getUri()),
                params, new GenericType<List<User>>(){});
        if(result.isPresent() && ! result.get().isEmpty()) {
            return result.get().stream().filter(Objects::nonNull)
                    .filter(tempUser -> E2OPEN_IDP_PROVIDER_NAMES.stream().anyMatch(idpProviderName -> idpProviderName.equalsIgnoreCase(tempUser.getIdpProvider())))
                    .findFirst().orElse(null);
        }
        return null;
    }

    /**
     * Create user (call auth/create user)
     * @param token
     * @param user
     * @return User created.
     */
    public User createUser(String token, User user) {
        return serviceClient.post(token, definition.getUri(), user, User.class);
    }

    public void unlockUser(String token, User user) {
        serviceClient.post(token, String.format(PATH_UNLOCK_USER, definition.getUri()), user);
    }

    /**
     * Update existing user.
     * @param token
     * @param user
     * @return user
     */
    public void updateUser(String token, User user) {
        serviceClient.put(token, String.format(PATH_UPDATE_USER_PATTERN,  definition.getUri(),
                user.getUserId()), JsonSupport.toJson(user));
    }

    /**
     * Get LinkedCompanies for the given user.
     * @param token
     * @param user
     * @return List of UserCompanies.
     */
    public List<UserCompany> getLinkedCompaniesForUser(String token, User user) {
        Optional<List<UserCompany>> userLinkedCompanies = serviceClient.get(token, String.format(PATH_USER_COMPANY_PATTERN,
                definition.getUri(), user.getUserId()), null, new GenericType<List<UserCompany>>(){});
        return userLinkedCompanies.orElse(Collections.emptyList());
    }

    /**
     * Get LinkCompanies to User.
     * @param token
     * @param companiesTobelinked
     * @param user
     */
    public void linkCompanies(String token, Set<UserCompany> companiesTobelinked, User user) {
        serviceClient.post(token, String.format(PATH_USER_COMPANY_PATTERN, definition.getUri(), user.getUserId()),
                companiesTobelinked, new GenericType<Set<UserCompany>>(){});
    }

    /**
     * Get UserRole for specific company.
     * @param token
     * @param inttraCompanyId
     * @return List of UserRole
     */
    public List<UserRole> getUserRolesForCompany(String token, String inttraCompanyId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.add(PARAMETER_INTTRACOMPANYID, Integer.parseInt(inttraCompanyId));
        Optional<List<UserRole>> resultList = serviceClient.get(token, String.format(PATH_COMPANY_ROLES_PATTERN, definition.getUri()),
                params, new GenericType<List<UserRole>>(){});
        return resultList.orElse(Collections.emptyList());
    }

    /**
     * Get Roles for userid.
     * @param token
     * @param userId
     * @return List of User
     */
    public List<UserRole> getRolesForUserId(String token, int userId) {
        Optional<List<UserRole>> resultList = serviceClient.get(token, String.format(PATH_ROLES_FOR_USER_PATTERN, definition.getUri(), userId),
                null, new GenericType<List<UserRole>>(){});
        return resultList.orElse(Collections.emptyList());
    }

    /**
     * Add Roles.
     * @param token
     * @param userId
     * @param userRoles
     */
    public void addRoles(String token, int userId, Set<UserRole> userRoles) {
        serviceClient.post(token, String.format(PATH_ROLES_FOR_USER_PATTERN, definition.getUri(), userId), userRoles);
    }

    /**
     * Remove User (Hard Delete)
     * @param token
     * @param userId
     */
    public void removeUser(String token, int userId) {
        serviceClient.delete(token, String.format(PATH_REMOVE_USER, definition.getUri(), userId));
    }
}
