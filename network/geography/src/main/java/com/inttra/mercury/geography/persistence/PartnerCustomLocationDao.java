package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocationIdentifier;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationMapping;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationIdentifierMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapper;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;

@Singleton
public class PartnerCustomLocationDao {

    @Inject
    PartnerCustomLocationMapper mapper;

    @Transactional
    public int addPartnerCustomLocation(PartnerCustomLocation partnerCustomLocation) throws IOException {
        return mapper.insert(partnerCustomLocation);
    }

    public PartnerCustomLocation getPartnerCustomLocationById(int id) throws IOException {
        return mapper.selectById(id);
    }

    @Transactional
    public int updatePartnerCustomLocation(PartnerCustomLocation partnerCustomLocation) {
        return mapper.update(partnerCustomLocation);
    }

    @Transactional
    public int deletePartnerCustomLocation(int id) {
        return mapper.delete(id);
    }

    public PartnerCustomLocationMapping getPartnerCustomLocationMapping(String inttraCompanyId, String unloCode) {
        return mapper.selectPartnerCustomLocationMapping(inttraCompanyId, unloCode);
    }

}
