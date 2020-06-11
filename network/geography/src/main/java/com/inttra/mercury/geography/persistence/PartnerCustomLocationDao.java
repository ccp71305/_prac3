package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapper;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.List;

@Singleton
public class PartnerCustomLocationDao {

    @Inject
    PartnerCustomLocationMapper mapper;

    @Transactional
    public int addPartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest, String createdBy) {
        return mapper.insert(partnerCustomLocationRequest, createdBy);
    }

    public PartnerCustomLocation getPartnerCustomLocationById(int id) {
        return mapper.selectById(id);
    }

    @Transactional
    public int updatePartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest, String modifiedBy) {
        return mapper.update(partnerCustomLocationRequest, modifiedBy);
    }

    @Transactional
    public int deletePartnerCustomLocation(int id, String deletedBy) {
        return mapper.delete(id, deletedBy);
    }

    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(String inttraCompanyId) {
        return mapper.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    public CustomLocation getCustomLocations(String inttraCompanyids, String unlocCode) {
        CustomLocation customLocation = mapper.getCustomLocations(inttraCompanyids, unlocCode);
        return mapper.getCustomLocations(inttraCompanyids, unlocCode);
    }

}
