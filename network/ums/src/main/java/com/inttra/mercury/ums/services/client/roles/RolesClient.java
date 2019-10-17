package com.inttra.mercury.ums.services.client.roles;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.ums.model.UserRole;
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
public class RolesClient {
    private final String SERVICE_KEY = "roles";
    private final ServiceDefinition definition;
    private final ServiceClient serviceClient;

    @Inject
    public RolesClient(@Named(SERVICE_KEY) ServiceDefinition definition, final ServiceClient serviceClient) {
        this.definition = definition;
        this.serviceClient = serviceClient;
    }

    public List<UserRole> getUserRolesForCompany(String inttraCompanyId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.add("inttraCompanyId", Integer.parseInt(inttraCompanyId));
        Optional<List<UserRole>> resultList = serviceClient.get(definition.getUri(), params, new GenericType<List<UserRole>>(){});
        return resultList.orElse(Collections.emptyList());
    }

    public List<UserRole> getRolesForUserId(int userId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<List<UserRole>> resultList = serviceClient.get(definition.getUri(), params, new GenericType<List<UserRole>>(){});
        return resultList.orElse(Collections.emptyList());
    }

    public void addRoles(int userId, List<UserRole> userRoles) {
        serviceClient.post(definition.getUri(), userRoles, (Class<Object>) null);
    }
}
