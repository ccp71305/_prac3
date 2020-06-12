package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.model.PartnerCustomLocationResponse;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapper;
import org.mybatis.guice.transactional.Transactional;

import java.util.List;

@Singleton
public class PartnerCustomLocationDao {

    @Inject
    PartnerCustomLocationMapper mapper;

    @Transactional
    public int addPartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest, String createdBy) {
        return mapper.insert(partnerCustomLocationRequest, createdBy);
    }

    public PartnerCustomLocationResponse getPartnerLocationById(int id) {
        return mapper.selectById(id);
    }

    @Transactional
    public int deletePartnerCustomLocation(int id, String deletedBy) {
        return mapper.delete(id, deletedBy);
    }

    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(String inttraCompanyId) {
        return mapper.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    public boolean checkIfPartnerCustomLocationExist(List<String> inttraCompanyIdList, int customLocationId) {
        return mapper.getCountByInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId) > 0;
    }

    public boolean checkIfPartnerCustomLocationExist(PartnerCustomLocationRequest request) {
        return mapper.getCountByInttraCompanyIdAndCustomLocationId(request.getInttraCompanyId(), request.getCustomLocationId()) > 0;
    }

}
