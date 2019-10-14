package com.inttra.mercury.ums.services.client.user;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.ums.model.InttraUser;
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

    public List<InttraUser> getAllUsers(MultivaluedHashMap<String, String> params) {
        Optional<List<InttraUser>> result = serviceClient.get(definition.getUri(), params, new GenericType<List<InttraUser>>(){});
        return result.orElse(Collections.emptyList());
    }

    public InttraUser getInttraUser(String loginName) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.put("login", Collections.singletonList(loginName));
        Optional<InttraUser> result = serviceClient.get(definition.getUri(), params, InttraUser.class);
        return result.orElse(null);
    }

    public InttraUser createUser(InttraUser user) {
        InttraUser createdUser = serviceClient.post(definition.getUri(), user, InttraUser.class);
        return createdUser;
    }
}
