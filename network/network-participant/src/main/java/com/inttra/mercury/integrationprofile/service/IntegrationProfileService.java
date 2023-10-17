package com.inttra.mercury.integrationprofile.service;

import com.google.inject.Inject;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class IntegrationProfileService {
    private final IntegrationProfileDao integrationProfileDao;
    @Inject
    public IntegrationProfileService(IntegrationProfileDao integrationProfileDao) {
        this.integrationProfileDao = integrationProfileDao;
    }
    public List<IntegrationProfile> getIntegrationProfile(IntegrationProfile integrationProfile) {
        return integrationProfileDao.getIntegrationProfile(integrationProfile);
    }
}
