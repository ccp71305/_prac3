package com.inttra.mercury.module.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.module.model.ModuleContext;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.module.persistence.mapper.aurora.ModuleReadOnlyMapper;

public class ModuleDao {

    private ModuleReadOnlyMapper mapper;

    @Inject
    public ModuleDao(ModuleReadOnlyMapper mapper) {
        this.mapper = mapper;
    }

    public ModuleContext getModuleContext(ModuleType moduleType) {
        return mapper.getModuleContext(moduleType.name());
    }
}
