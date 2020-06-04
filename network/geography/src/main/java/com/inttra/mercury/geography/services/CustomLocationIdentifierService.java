package com.inttra.mercury.geography.services;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocationIdentifier;
import com.inttra.mercury.geography.persistence.CustomLocationIdentifierDao;

import java.io.IOException;

@Singleton
public class CustomLocationIdentifierService {

    private final CustomLocationIdentifierDao persistenceLayer;

    @Inject
    public CustomLocationIdentifierService(CustomLocationIdentifierDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    public CustomLocationIdentifier addCustomLocationIdentifier(CustomLocationIdentifier customLocationIdentifier) throws IOException {
        int id = persistenceLayer.addCustomLocationIdentifier(customLocationIdentifier);
        return persistenceLayer.getCustomLocationIdentifierById(customLocationIdentifier.getId());
    }

    public CustomLocationIdentifier updateCustomLocationIdentifier(CustomLocationIdentifier customLocationIdentifier) throws IOException {
        persistenceLayer.updateCustomLocationIdentifier(customLocationIdentifier);
        return persistenceLayer.getCustomLocationIdentifierById(customLocationIdentifier.getId());
    }

    public int deleteCustomLocationIdentifier(int id) throws IOException {
        return persistenceLayer.deleteCustomLocationIdentifier(id);
    }

    public CustomLocationIdentifier getCustomLocationIdentifier(CustomLocationIdentifier customLocationIdentifier) throws IOException {
        return persistenceLayer.selectCustomLocationIdentifier(customLocationIdentifier);
    }


}
