package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapperReadOnly;
import org.mybatis.guice.transactional.Transactional;

import java.util.Collections;
import java.util.List;

public class PartnerCustomLocationDao {

    @Inject
    PartnerCustomLocationMapper mapper;

    @Inject
    PartnerCustomLocationMapperReadOnly readOnlyMapper;

    @Transactional
    public int addPartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest, String createdBy) {
        return mapper.insert(partnerCustomLocationRequest, createdBy);
    }

    public PartnerCustomLocation getPartnerLocationById(int id) {
        return mapper.selectById(id);
    }

    @Transactional
    public int deletePartnerCustomLocation(int inttraCompanyId, int customLocationId, String deletedBy) {
        return mapper.delete(inttraCompanyId, customLocationId, deletedBy);
    }

    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(String inttraCompanyId) {
        return readOnlyMapper.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    public boolean checkIfPartnerCustomLocationExist(List<String> inttraCompanyIdList, int customLocationId) {
        return mapper.getCountByInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId) > 0;
    }

    public boolean checkIfActivePartnerCustomLocationExist(List<String> inttraCompanyIdList, int customLocationId) {
        return mapper.getCountByActiveInttraCompanyIdsAndCustomLocationId(inttraCompanyIdList, customLocationId) > 0;
    }

    public boolean checkIfPartnerCustomLocationMappingExist(PartnerCustomLocationRequest request) {
        return mapper.getCountByInttraCompanyIdAndCustomLocationId(request.getInttraCompanyId(), request.getCustomLocationId()) > 0;
    }
    
    public List<String> getDistinctCompanies(){
        return readOnlyMapper.getDistinctCompanyIds();
    }

    public List<String> getParentCompanyIds(List<String> inttraCompanyIds) {
        if(inttraCompanyIds == null || inttraCompanyIds.isEmpty()) {
            return Collections.emptyList();
        }
        return readOnlyMapper.getParentCompanyIds(inttraCompanyIds);
    }

    public List<Integer> getPartnerLocationByCustomLocationIds(List<Integer> customLocationIds) {
        return readOnlyMapper.getPartnerLocationIds(customLocationIds);
    }

    public int deletePartnerCustomLocations(List<Integer> ids) {
        return mapper.deletePartnerCustomLocations(ids);
    }
}
