package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.oracle.SIDetailIWHMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


@Slf4j
public class SiDetailIWHDao implements SiDetailReportDao {
    private SIDetailIWHMapper siDetailIWHMapperMapper;

    @Inject
    public SiDetailIWHDao(SIDetailIWHMapper siDetailIWHMapperMapper){
        this.siDetailIWHMapperMapper = siDetailIWHMapperMapper;

    }


    @Override
    public List<SIDetail> getSiDetails(List<String> batchedFilterIdList) {
        List<SIDetail> siDetailsList = siDetailIWHMapperMapper.getIWHSIDetails(batchedFilterIdList);
        return siDetailsList;
    }

    /**
     * @param requestParameters
     * @return
     */

    @Override
    public List<String> getSiFilteredIdList(RequestParameters requestParameters) {
        return siDetailIWHMapperMapper.getSiFilteredIdList(requestParameters);
    }

    /**
     * @param batchedFilterIdList
     * @return
     */

    @Override
    public List<SISummary> getSiSummary(List<String> batchedFilterIdList) {
        return siDetailIWHMapperMapper.getIWHSISummary(batchedFilterIdList);
    }

    @Override
    public List<SIDashBoard> getSIDashBoard(String whereClause) {
        // Fetch data once from the database
        return siDetailIWHMapperMapper.getIWHSIDashBoard(whereClause);
    }
    public List<CarrierSIDashBoard> getSIDashBoardCarrier(String whereClause) {
        return siDetailIWHMapperMapper.getIWHSIDashBoardForCarrierr(whereClause);
    }

}
