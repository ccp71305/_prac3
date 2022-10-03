package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.model.DetentionDemurrage;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.mapper.DetentionAndDemurrageMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


/**
 * DAO pattern is used to separate
 * low level data accessing API or operations from high level business services.
 */
@Slf4j
public class DetentionAndDemurrageDao {
    private DetentionAndDemurrageMapper mapper;

    private GeographyMapper geographyMapper;
    @Inject
    public DetentionAndDemurrageDao(DetentionAndDemurrageMapper mapper,GeographyMapper geographyMapper) {
        this.mapper = mapper;
        this.geographyMapper = geographyMapper;
    }

    public List<DetentionDemurrage> getDetentionDetails(RequestParameters requestParameters,List<LocationCode> locationCodes, long requestId) {
        return mapper.getDetentionDemurrageDetails(requestParameters,locationCodes,requestId,false);
    }

    public List<DetentionDemurrage> getDemurrageDetails(RequestParameters requestParameters, List<LocationCode> locationCodes, long requestId) {
        return mapper.getDetentionDemurrageDetails(requestParameters,locationCodes,requestId,true);
    }

    public List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList) {
        return geographyMapper.getLocationCodes(geographyAreaCodeIdList);
    }
}
