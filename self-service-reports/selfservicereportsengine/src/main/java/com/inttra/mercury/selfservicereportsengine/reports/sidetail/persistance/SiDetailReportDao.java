package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance;

import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;

import java.util.List;

public interface SiDetailReportDao {
    /**
     * Fetches SIDetail objects based on a list of filter IDs.
     *
     * @param batchedFilterIdList List of filter IDs.
     * @return List of SIDetail objects.
     */
    List<SIDetail> getSiDetails(List<String> batchedFilterIdList);

    /**
     * Fetches a filtered list of SI IDs based on the given request parameters.
     *
     * @param requestParameters The request parameters for filtering.
     * @return List of filtered SI IDs.
     */
    List<String> getSiFilteredIdList(RequestParameters requestParameters);

    /**
     * Fetches a summary of SI details based on a list of filter IDs.
     *
     * @param batchedFilterIdList List of filter IDs.
     * @return List of SISummary objects.
     */
    List<SISummary> getSiSummary(List<String> batchedFilterIdList);

    /**
     * Fetches a summary of SI details based on a list of filter IDs.
     *
     * @param batchedFilterIdList List of filter IDs.
     * @return List of SiDashboard objects.
     */
    List<SIDashBoard> getSIDashBoard(List<String> batchedFilterIdList);
    /**
     * Fetches a summary of SI details based on a list of filter IDs.
     *
     * @param batchedFilterIdList List of filter IDs.
     * @return List of CarrierSiDashboard objects.
     */
    List<CarrierSIDashBoard> getSIDashBoardCarrier(List<String> batchedFilterIdList);
}