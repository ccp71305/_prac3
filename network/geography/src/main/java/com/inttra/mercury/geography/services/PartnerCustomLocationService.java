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
    public PartnerCustomLocationService(PartnerCustomLocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    public PartnerCustomLocation addPartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest, String createdBy) {
        persistenceLayer.addPartnerCustomLocation(partnerCustomLocationRequest, createdBy);
        return persistenceLayer.getPartnerCustomLocationById(partnerCustomLocationRequest.getId());
    }

    public PartnerCustomLocation updatePartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest, String lastModifiedBy) throws IOException {
        persistenceLayer.updatePartnerCustomLocation(partnerCustomLocationRequest, lastModifiedBy);
        return persistenceLayer.getPartnerCustomLocationById(partnerCustomLocationRequest.getId());
    }

    public int deletePartnerCustomLocation(int id, String deletedBy) throws IOException {
        return persistenceLayer.deletePartnerCustomLocation(id, deletedBy);
    }

    public PartnerCustomLocation getPartnerCustomLocation(int id) throws IOException {
        return persistenceLayer.getPartnerCustomLocationById(id);
    }

    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(String inttraCompanyId) {
        return persistenceLayer.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    public CustomLocation getCustomLocation(String inttraCompanyId, String unlocCode) {
        return persistenceLayer.getCustomLocation(inttraCompanyId, unlocCode);
    }

}
