package com.inttra.mercury.persistence.impl;


import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;

/**
 * {@inheritDoc}
 */
public class IntegrationProfileFormatDaoImpl implements IIntegrationProfileFormatDao {
    private ITransact<IntegrationProfileFormat> transact = null;

    @Inject
    public IntegrationProfileFormatDaoImpl(@TransactJavaImpl ITransact<IntegrationProfileFormat> transact) {
        this.transact = transact;
    }

    @Override
    public IntegrationProfileFormat getIntegrationProfileFormatById(int id) {
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileFormatId(id);
        return transact.select(integrationProfileFormat);
    }

    @Override
    public IntegrationProfileFormat getIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        return transact.select(integrationProfileFormat);
    }

    @Override
    public IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        transact.insert(integrationProfileFormat);
        return transact.select(integrationProfileFormat);
    }
}
