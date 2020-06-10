package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;

import java.io.IOException;
import java.util.List;

@Singleton
public class PartnerCustomLocationService {

    private final PartnerCustomLocationDao persistenceLayer;

    @Inject
    public PartnerCustomLocationService(PartnerCustomLocationDao persistenceLayer) { this.persistenceLayer = persistenceLayer; }

    public PartnerCustomLocation addPartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest) throws IOException {
        persistenceLayer.addPartnerCustomLocation(partnerCustomLocationRequest);
        return persistenceLayer.getPartnerCustomLocationById(partnerCustomLocationRequest.getId());
    }

    public PartnerCustomLocation updatePartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest) throws IOException {
        persistenceLayer.updatePartnerCustomLocation(partnerCustomLocationRequest);
        return persistenceLayer.getPartnerCustomLocationById(partnerCustomLocationRequest.getId());
    }

    public int deletePartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest) throws IOException {
        return persistenceLayer.deletePartnerCustomLocation(partnerCustomLocationRequest);
    }

    public  PartnerCustomLocation getPartnerCustomLocation(int id) throws IOException {
        return persistenceLayer.getPartnerCustomLocationById(id);
    }

    public List<CustomLocation> getPartnerCustomLocationMapping(String inttraCompanyId, String unlocCode) {
        return persistenceLayer.getPartnerCustomLocationMapping(inttraCompanyId, unlocCode);
    }


}
