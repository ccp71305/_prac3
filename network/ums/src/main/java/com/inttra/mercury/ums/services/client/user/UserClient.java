package com.inttra.mercury.ums.services.client.user;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.ums.model.user.UserCompany;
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

    private final String SERVICE_KEY = "user";
    private final ServiceDefinition definition;
    private final ServiceClient serviceClient;

    @Inject
    public UserClient(@Named(SERVICE_KEY) ServiceDefinition definition, final ServiceClient serviceClient) {
        this.definition = definition;
        this.serviceClient = serviceClient;
    }

    public List<User> getAllUsers(MultivaluedHashMap<String, String> params) {
        Optional<List<User>> result = serviceClient.get(definition.getUri(), params, new GenericType<List<User>>(){});
        return result.orElse(Collections.emptyList());
    }

    public User getInttraUser(String loginName) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put("login", Collections.singletonList(loginName));
        Optional<User> result = serviceClient.get(definition.getUri(), params, User.class);
        return result.orElse(null);
    }

    public User createUser(User user) {
        User createdUser = serviceClient.post(definition.getUri(), user, User.class);
        return createdUser;
    }

    public User updateUser(User user) {
        User createdUser = serviceClient.post(definition.getUri(), user, User.class);
        return createdUser;
    }

    public List<UserCompany> getLinkedCompaniesForUser(User user) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        Optional<List<UserCompany>> userLinkedCompanies = serviceClient.get(definition.getUri(), params, new GenericType<List<UserCompany>>(){});
        return userLinkedCompanies.orElse(Collections.emptyList());
    }

    public void linkCompanies(List<UserCompany> companiesTobelinked, User user) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        serviceClient.post(definition.getUri(), companiesTobelinked, new GenericType<List<UserCompany>>(){});
    }
}
