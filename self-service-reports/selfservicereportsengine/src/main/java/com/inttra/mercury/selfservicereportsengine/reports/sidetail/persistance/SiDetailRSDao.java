package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.redshift.SIMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
@Slf4j
public class SiDetailRSDao implements SiDetailReportDao {
    private SIMapper siMapper;

    @Inject
    public SiDetailRSDao(SIMapper siMapper){
        this.siMapper = siMapper;

    }
    /**
     * @param batchedFilterIdList
     * @return
     */

    @Override
    public List<SIDetail> getSiDetails(List<String> batchedFilterIdList){
        List<SIDetail> siDetailsList = siMapper.getSiDetails(batchedFilterIdList);
        return siDetailsList;
    }
    /**
     * @param requestParameters
     * @return
     */
    @Override
    public  List<String> getSiFilteredIdList(RequestParameters requestParameters){
        return siMapper.getSiFilteredIdList(requestParameters);
    }
    /**
     * @param batchedFilterIdList
     * @return
     */
    @Override
    public List<SISummary> getSiSummary(List<String> batchedFilterIdList){
        return siMapper.getSiSummary(batchedFilterIdList);
    }


    @Override
    public List<SIDashBoard> getSIDashBoard(List<String> batchedFilterIdList) {
        return List.of();
    }

    @Override
    public List<CarrierSIDashBoard> getSIDashBoardCarrier(List<String> batchedFilterIdList) {
        return List.of();
    }

}