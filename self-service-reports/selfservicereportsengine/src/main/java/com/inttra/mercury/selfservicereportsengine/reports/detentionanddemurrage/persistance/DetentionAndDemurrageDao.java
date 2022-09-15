package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.mapper.DetentionAndDemurrageMapper;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.mapper.GeographyMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


/**
 * DAO pattern is used to separate
 * low level data accessing API or operations from high level business services.
 */
@Slf4j
public class DetentionAndDemurrageDao {
    private GeographyMapper geographyMapper;

    DetentionAndDemurrageMapper mapper;
    @Inject
    public DetentionAndDemurrageDao(DetentionAndDemurrageMapper mapper,GeographyMapper geographyMapper) {
        this.mapper = mapper;
        this.geographyMapper = geographyMapper;
    }

    public List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList) {
        return geographyMapper.getLocationCodes(geographyAreaCodeIdList);
    }


}
