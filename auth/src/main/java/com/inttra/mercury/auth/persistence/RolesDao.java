package com.inttra.mercury.auth.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;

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
}
