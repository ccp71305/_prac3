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
    public int addPartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest) throws IOException {
        return mapper.insert(partnerCustomLocationRequest);
    }

    public PartnerCustomLocation getPartnerCustomLocationById(int id) throws IOException {
        return mapper.selectById(id);
    }

    @Transactional
    public int updatePartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest) {
        return mapper.update(partnerCustomLocationRequest);
    }

    @Transactional
    public int deletePartnerCustomLocation(PartnerCustomLocationRequest partnerCustomLocationRequest) {
        return mapper.delete(partnerCustomLocationRequest);
    }

    public List<CustomLocation> getPartnerCustomLocationMapping(String inttraCompanyId, String unlocCode) {
        return mapper.selectPartnerCustomLocationMapping(inttraCompanyId, unlocCode);
    }

}
