package com.inttra.mercury.selfservicereportsengine.engine.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.GeographyMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class GeographyDao {

    private GeographyMapper geographyMapper;

    @Inject
    public GeographyDao(GeographyMapper geographyMapper) {
        this.geographyMapper = geographyMapper;
    }

    public List<LocationCode> getLocationCodes(List<String> geographyAreaCodeIdList) {
        return geographyMapper.getLocationCodes(geographyAreaCodeIdList);
    }
}
