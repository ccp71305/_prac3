package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationMapping;
import com.inttra.mercury.geography.persistence.CustomLocationIdentifierDao;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;

import java.io.IOException;

@Singleton
public class PartnerCustomLocationService {

    private final PartnerCustomLocationDao persistenceLayer;

    @Inject
    public PartnerCustomLocationService(PartnerCustomLocationDao persistenceLayer) { this.persistenceLayer = persistenceLayer; }

    public PartnerCustomLocation addPartnerCustomLocation(PartnerCustomLocation partnerCustomLocation) throws IOException {
        persistenceLayer.addPartnerCustomLocation(partnerCustomLocation);
        return persistenceLayer.getPartnerCustomLocationById(partnerCustomLocation.getId());
    }

    public PartnerCustomLocation updatePartnerCustomLocation(PartnerCustomLocation partnerCustomLocation) throws IOException {
        persistenceLayer.updatePartnerCustomLocation(partnerCustomLocation);
        return persistenceLayer.getPartnerCustomLocationById(partnerCustomLocation.getId());
    }

    public int deletePartnerCustomLocation(int id) throws IOException {
        return persistenceLayer.deletePartnerCustomLocation(id);
    }

    public  PartnerCustomLocation getPartnerCustomLocation(int id) throws IOException {
        return persistenceLayer.getPartnerCustomLocationById(id);
    }

    public PartnerCustomLocationMapping getPartnerCustomLocationMapping(String inttraCompanyId, String unloCode) {
        return persistenceLayer.getPartnerCustomLocationMapping(inttraCompanyId, unloCode);
    }

}
