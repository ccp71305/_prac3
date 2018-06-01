package com.inttra.mercury.auth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;

import java.util.HashSet;
import java.util.Set;

public class RolesDao {

    @Inject
    private RolesMapper mapper;

    public Set<String> getRolesForModule(String module){
        return mapper.getRolesForModule(module);
    }

    public Set<String> getReadOnlyRolesForModule(String module){
        return mapper.getReadOnlyRolesForModule(module);
    }

    public Set<String> getReadOnlyRolesForModuleList(Set<String> modules){
        Set<String> userRoles = new HashSet<>();
        modules.forEach(entitlement -> {
            Set<String> rolesForModule = mapper.getReadOnlyRolesForModule(entitlement);
            if (rolesForModule != null && rolesForModule.size() > 0) {
                userRoles.addAll(rolesForModule);
            }
        });
        return userRoles;
    }

    public Set<String> getRolesForModuleList(Set<String> modules){
        Set<String> userRoles = new HashSet<>();
        modules.forEach(entitlement -> userRoles.addAll(mapper.getRolesForModule(entitlement)));
        return userRoles;
    }

}
