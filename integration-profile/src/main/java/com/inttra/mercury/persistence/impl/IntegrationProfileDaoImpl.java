package com.inttra.mercury.persistence.impl;


import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.persistence.IIntegrationProfileDao;

/**
 * {@inheritDoc}
 */
public class IntegrationProfileDaoImpl implements IIntegrationProfileDao {

    private ITransact<IntegrationProfile> transact = null;

    @Inject
    public IntegrationProfileDaoImpl(ITransact<IntegrationProfile> transact) {
        this.transact = transact;
    }

    @Override
    public IntegrationProfile getIntegrationProfileById(int id) {
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(id);
        return transact.select(integrationProfile);
    }

    @Override
    public IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile) {
        transact.insert(integrationProfile);
        return transact.select(integrationProfile);
    }
}
