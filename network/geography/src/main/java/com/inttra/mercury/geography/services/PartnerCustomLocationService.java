package com.inttra.mercury.geography.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class PartnerCustomLocationService {

    private final PartnerCustomLocationDao persistenceLayer;
    private final CustomLocationService customLocationService;
    private final PartnerCustomLocationCacheImpl cacheImpl;
    private static final String INTTRA_COMPANY_ID = "1000";

    @Inject
    public PartnerCustomLocationService(PartnerCustomLocationDao persistenceLayer,
                                        CustomLocationService customLocationService,
                                        PartnerCustomLocationCacheImpl cacheImpl) {
        this.persistenceLayer = persistenceLayer;
        this.customLocationService = customLocationService;
        this.cacheImpl =cacheImpl;
    }

    public PartnerCustomLocation addPartnerCustomLocation(PartnerCustomLocationRequest request, String createdBy) {
        // check if the partner-custom location already exists.
        if(null == customLocationService.getCustomLocationById(request.getCustomLocationId())) {
            throw new IllegalArgumentException("CustomLocation do not exist.");
        }
        if (!persistenceLayer.checkIfPartnerCustomLocationMappingExist(request)) {
            persistenceLayer.addPartnerCustomLocation(request, createdBy);
            PartnerCustomLocation partnerCustomLocation = getPartnerLocationById(request.getId());
            CustomLocation customLocation = partnerCustomLocation.getCustomLocation();
            String companyId = partnerCustomLocation.getInttraCompanyId();
            PartnerCustomLocationCacheKey key = PartnerCustomLocationCacheKey.builder()
                .companyKey(companyId)
                .build();
            List<CustomLocation> insertList = new ArrayList<>();
            insertList.add(customLocation);
            cacheImpl.insertNewRecordToCache(key, insertList);
            return partnerCustomLocation;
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

        inttraCompanyIdList = inttraCompanyIdList.stream().filter(str -> !Strings.isNullOrEmpty(str)).collect(Collectors.toList());

        List<String> totalInttraCompanyIdList = new ArrayList<>();
        totalInttraCompanyIdList.add(INTTRA_COMPANY_ID);
        totalInttraCompanyIdList.addAll(inttraCompanyIdList);
        totalInttraCompanyIdList.addAll(persistenceLayer.getParentCompanyIds(inttraCompanyIdList));
        totalInttraCompanyIdList = totalInttraCompanyIdList.stream().filter(id -> !Strings.isNullOrEmpty(id))
                .distinct().collect(Collectors.toList()); // get distinct

        return Optional.ofNullable(cacheImpl.getCustomLocation(totalInttraCompanyIdList, unlocCode));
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
