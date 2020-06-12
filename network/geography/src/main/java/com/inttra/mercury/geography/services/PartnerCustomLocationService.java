package com.inttra.mercury.geography.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.model.PartnerCustomLocationResponse;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class PartnerCustomLocationService {

    private final PartnerCustomLocationDao persistenceLayer;
    private final CustomLocationService customLocationService;

    @Inject
    public PartnerCustomLocationService(PartnerCustomLocationDao persistenceLayer, CustomLocationService customLocationService) {
        this.persistenceLayer = persistenceLayer;
        this.customLocationService = customLocationService;
    }

    public PartnerCustomLocationResponse addPartnerCustomLocation(PartnerCustomLocationRequest request, String createdBy) {
        // check if the partner-custom location already exists.
        if (!persistenceLayer.checkIfPartnerCustomLocationExist(request)) {
            persistenceLayer.addPartnerCustomLocation(request, createdBy);
            return getPartnerLocationById(request.getId());
        }
        else {
            throw new WebApplicationException("PartnerCustomLocation already exist.", Response.Status.BAD_REQUEST);
        }
    }

    public int deletePartnerCustomLocation(int id, String deletedBy) throws IOException {
        return persistenceLayer.deletePartnerCustomLocation(id, deletedBy);
    }

    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(String inttraCompanyId) {
        return persistenceLayer.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    public Optional<CustomLocation> getCustomLocation(String inttraCompanyIds, String unlocCode) {
        if(StringUtils.isBlank(inttraCompanyIds)) {
            throw new WebApplicationException("Query parameter inttraCompanyIds missing", Response.Status.BAD_REQUEST);
        }
        if(StringUtils.isBlank(unlocCode)) {
            throw new WebApplicationException("Query parameter unlocCode missing", Response.Status.BAD_REQUEST);
        }
        List<String> inttraCompanyIdList = Arrays.stream(inttraCompanyIds.split(","))
                .filter(str -> !Strings.isNullOrEmpty(str))
                .map(String::trim)
                .collect(Collectors.toList());

        if(inttraCompanyIdList == null || inttraCompanyIdList.isEmpty()) {
            throw new WebApplicationException("Query parameter inttraCompanyIds must have atleast one id", Response.Status.BAD_REQUEST);
        }

        CustomLocation customLocation = customLocationService.getCustomLocation(unlocCode);
        if(customLocation != null && persistenceLayer.checkIfPartnerCustomLocationExist(inttraCompanyIdList, customLocation.getId())) {
            return Optional.ofNullable(customLocation);
        }
        else {
            return Optional.empty();
        }
    }

    private PartnerCustomLocationResponse getPartnerLocationById(int id) {
        PartnerCustomLocationResponse response = persistenceLayer.getPartnerLocationById(id);
        response.setCustomLocation(customLocationService.getCustomLocationById(response.getCustomLocationId()));
        return response;
    }

}
