package com.inttra.mercury.module.service;

import com.google.inject.Inject;
import com.inttra.mercury.module.model.ModuleContext;
import com.inttra.mercury.module.persistence.ModuleDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ModuleService {

    private ModuleDao moduleDao;

    @Inject
    public ModuleService(ModuleDao moduleDao) {
        this.moduleDao = moduleDao;
    }

    public ModuleContext getModuleContext(ModuleType moduleType) {
        return moduleDao.getModuleContext(moduleType);
    }
}
