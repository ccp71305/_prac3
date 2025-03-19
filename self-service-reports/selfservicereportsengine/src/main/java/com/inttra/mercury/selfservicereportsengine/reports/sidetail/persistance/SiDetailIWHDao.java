package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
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
        log.info(String.format("sii detaill listt = %s ",siDetailsList));
        return siDetailsList;
    }

    /**
     * @param requestParameters
     * @return
     */

    @Override
    public List<String> getSiFilteredIdList(RequestParameters requestParameters) {
        log.info(String.format("getSiFilteredIdList = %s ",siDetailIWHMapperMapper.getSiFilteredIdList(requestParameters).toArray().toString()));
        return siDetailIWHMapperMapper.getSiFilteredIdList(requestParameters);
    }

    /**
     * @param batchedFilterIdList
     * @return
     */

    @Override
    public List<SISummary> getSiSummary(List<String> batchedFilterIdList) {
        log.info(String.format("getSiSummary = %s ",siDetailIWHMapperMapper.getIWHSISummary(batchedFilterIdList).toArray().toString()));
        return siDetailIWHMapperMapper.getIWHSISummary(batchedFilterIdList);
    }

    @Override
    public List<SIDashBoard> getSIDashBoard(List<String> batchedFilterIdList) {
        // Fetch data once from the database
        List<SIDashBoard> sidashboard = siDetailIWHMapperMapper.getIWHSIDashBoard(batchedFilterIdList);

        // Stream once to calculate all required values
        int totalReceivedByInttra = 0;
        int totalSentByInttraToCarrier = 0;
        int acceptedByCarrier = 0;
        int notAckByCarrier = 0;
        int rejectedByCarrier = 0;
        long filteredSize = 0;
        double inttraToCarrierInMin = 0.0;
        double carrierToAccepted = 0.0;
        double inttraToAckAccepted = 0.0;

        // Calculate all required values in a single stream operation
        for (SIDashBoard entry : sidashboard) {
            if (entry.getOriginalSiId() != null) {
                totalReceivedByInttra += Integer.parseInt(entry.getOriginalSiId());
            }
            if (entry.getSentByInttraToCarrierCount() != null) {
                totalSentByInttraToCarrier += Integer.parseInt(entry.getSentByInttraToCarrierCount());
            }
            if (entry.getAcceptedAskStatus() != null) {
                acceptedByCarrier += Integer.parseInt(entry.getAcceptedAskStatus());
            }
            if (entry.getPendingAckStatus() != null) {
                notAckByCarrier += Integer.parseInt(entry.getPendingAckStatus());
            }
            if (entry.getRejectedAckStatus() != null) {
                rejectedByCarrier += Integer.parseInt(entry.getRejectedAckStatus());
            }
            if (entry.getInttraToCarrier() != null) {
                filteredSize++;
                inttraToCarrierInMin += Float.parseFloat(entry.getInttraToCarrier());
            }
            if (entry.getCarrierToAccepted() != null) {
                carrierToAccepted += Float.parseFloat(entry.getCarrierToAccepted());
            }
            if (entry.getInttraToAccepted() != null) {
                inttraToAckAccepted += Float.parseFloat(entry.getInttraToAccepted());
            }
        }

        // Calculate averages
        double averageInttraToCarrierInMin = calAvg(filteredSize, inttraToCarrierInMin);
        double averageCarrierToAckAccepeted = calAvg(filteredSize, carrierToAccepted);
        double averageInttraToAckAccepted = calAvg(filteredSize, inttraToAckAccepted);

        // Calculate total completed cycle
        double totalCompletedCycle = (totalSentByInttraToCarrier > 0) ?
                ((double) acceptedByCarrier / totalSentByInttraToCarrier) * 100 : 0.0;

        // Create and add summary object
        SIDashBoard obj1 = new SIDashBoard(
                "All",
                String.valueOf(totalReceivedByInttra),
                String.valueOf(totalSentByInttraToCarrier),
                String.valueOf(acceptedByCarrier),
                String.valueOf(notAckByCarrier),
                String.valueOf(rejectedByCarrier),
                String.valueOf(totalCompletedCycle),
                String.valueOf(averageInttraToCarrierInMin),
                String.valueOf(averageCarrierToAckAccepeted),
                String.valueOf(averageInttraToAckAccepted)
        );
        sidashboard.add(obj1);

        return sidashboard;
    }

    public double calAvg(long filteredSize, double avragecal) {
        return (filteredSize > 0) ? Double.parseDouble(String.format("%.2f", avragecal / filteredSize)) : 0.0;
    }


}
