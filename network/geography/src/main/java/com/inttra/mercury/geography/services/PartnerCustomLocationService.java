package com.inttra.mercury.geography.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

@Singleton
public class PartnerCustomLocationService {

    private final PartnerCustomLocationDao persistenceLayer;
    private final CustomLocationService customLocationService;

    @Inject
    public PartnerCustomLocationService(PartnerCustomLocationDao persistenceLayer, CustomLocationService customLocationService) {
        this.persistenceLayer = persistenceLayer;
        this.customLocationService = customLocationService;
    }

    public PartnerCustomLocation addPartnerCustomLocation(PartnerCustomLocationRequest request, String createdBy) {
        // check if the partner-custom location already exists.
        if(null == customLocationService.getCustomLocationById(request.getCustomLocationId())) {
            throw new IllegalArgumentException("CustomLocation do not exist.");
        }
        if (!persistenceLayer.checkIfPartnerCustomLocationMappingExist(request)) {
            persistenceLayer.addPartnerCustomLocation(request, createdBy);
            return getPartnerLocationById(request.getId());
        } else {
            throw new IllegalArgumentException("PartnerCustomLocation already exist.");
        }
    }

    public int deletePartnerCustomLocation(int inttraCompanyId, int customLocationId, String deletedBy) {
        return persistenceLayer.deletePartnerCustomLocation(inttraCompanyId, customLocationId, deletedBy);
    }

    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(String inttraCompanyId) {
        return persistenceLayer.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    public Optional<CustomLocation> getCustomLocation(List<String> inttraCompanyIdList, String unlocCode) {

        if(StringUtils.isBlank(unlocCode)) {
            throw new IllegalArgumentException("Query parameter unlocCode missing");
        }

        if(inttraCompanyIdList == null || inttraCompanyIdList.stream().filter(str -> !Strings.isNullOrEmpty(str)).count() == 0) {
            throw new IllegalArgumentException("Atleast one inttracompanyid must be provided.");
        }

        Optional<CustomLocation> customLocation = customLocationService.getCustomLocation(unlocCode);
        if(customLocation.isPresent() && persistenceLayer.checkIfActivePartnerCustomLocationExist(inttraCompanyIdList, customLocation.get().getId())) {
            return customLocation;
        }
        else {
            return Optional.empty();
        }
    }

    private PartnerCustomLocation getPartnerLocationById(int id) {
        PartnerCustomLocation response = persistenceLayer.getPartnerLocationById(id);
        if(null == response) {
            return response;
        }
        response.setCustomLocation(customLocationService.getCustomLocationById(response.getCustomLocationId()));
        return response;
    }

}
