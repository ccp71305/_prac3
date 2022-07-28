package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.model.AutoBookingReminderDetail;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.mapper.AutoBookingReminderDetailsMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;


/**
 * DAO pattern is used to separate
 * low level data accessing API or operations from high level business services.
 */
@Slf4j
public class AutoBookingReminderDao {

    private AutoBookingReminderDetailsMapper mapper;

    private GeographyMapper geographyMapper;

    @Inject
    public AutoBookingReminderDao(AutoBookingReminderDetailsMapper mapper, GeographyMapper geographyMapper) {
        this.mapper = mapper;
        this.geographyMapper = geographyMapper;
    }

    /**
     * @param requestParameters
     * @param locationCodeList
     * @param revisionBatchSize
     * @return
     */
    public List<AutoBookingReminderDetail> getAutoBookingReminderDetail(RequestParameters requestParameters,List<LocationCode> locationCodeList,int revisionBatchSize) {
        //getting ids first to avoid load -
        // this could be gotten in a single call.Currently written to Adhere to existing reports framework
        List<String> filteredIdList = mapper.getABRFilteredIdList(requestParameters, locationCodeList);
        List<AutoBookingReminderDetail> autoBookingReminderDetailList = new ArrayList<>();
        for (List<String> batchedFilterIdList : Lists.partition(filteredIdList, revisionBatchSize)) {
            //get data in batches in case of large volume
            if(batchedFilterIdList != null && !batchedFilterIdList.isEmpty()) {
                List<AutoBookingReminderDetail> tempABRDetailList = mapper.getABRDetails(batchedFilterIdList);
                //this needs to be tested for oom
                autoBookingReminderDetailList.addAll(tempABRDetailList);
            }
        }
        return autoBookingReminderDetailList;
    }

    /**
     * @param regionId
     * @return
     */
    public List<LocationCode> getLocationCodesForRegion(String regionId) {
        return geographyMapper.getLocationCodesForRegion(regionId);
    }

    /**
     * @return the max of batch processed upto date
     */
    public String getBatchProcessedUptoDate() {
        return mapper.getBatchProcessedUptoDate();
    }
}
