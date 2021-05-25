package com.inttra.mercury.integrationprofileformat.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatInttraDao;

import java.util.List;

@Singleton
public class SubscriptionIPFInttraService {

    private IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao;

    @Inject
    public SubscriptionIPFInttraService(IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao) {
        this.integrationProfileFormatInttraDao = integrationProfileFormatInttraDao;
    }

    public List<SubscriptionIPF> getIntegrationProfileFormatsByModule(String module) {
        return integrationProfileFormatInttraDao.getIntegrationProfileFormatsByModule();
    }

}
