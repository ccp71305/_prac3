package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.SIMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
@Slf4j
public class SiDetailDao {
    private SIMapper siMapper;

@Inject
public SiDetailDao(SIMapper siMapper){
    this.siMapper = siMapper;

}
    /**
     * @param batchedFilterIdList
     * @return
     */


    public List<SIDetail> getSiDetails(List<String> batchedFilterIdList){
        List<SIDetail> siDetailsList = siMapper.getSiDetails(batchedFilterIdList);
        return siDetailsList;
    }
    /**
     * @param requestParameters
     * @return
     */
    public  List<String> getSiFilteredIdList(RequestParameters requestParameters){
    return siMapper.getSiFilteredIdList(requestParameters);
    }
    /**
     * @param batchedFilterIdList
     * @return
     */
    public List<SISummary> getSiSummary(List<String> batchedFilterIdList){
        return siMapper.getSiSummary(batchedFilterIdList);
    }


}
