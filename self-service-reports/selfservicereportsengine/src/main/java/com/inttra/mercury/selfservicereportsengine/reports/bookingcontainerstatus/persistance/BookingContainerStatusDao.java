package com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusSummary;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance.mapper.BookingContainerStatusMapper;
import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class BookingContainerStatusDao {

    private BookingContainerStatusMapper mapper;

    @Inject
    public BookingContainerStatusDao(BookingContainerStatusMapper mapper) {
        this.mapper = mapper;
    }

    public List<String> getFilteredIdList(RequestParameters requestParameters, AdditionalParameters additionalParameters, long requestId) {
        return mapper.getBookingContainerFilteredIdList(requestParameters, additionalParameters, requestId);
    }

    public List<BookingContainerStatusDetail> getBookingContainerStatusDetails(List<String> idList, int batchSize, long requestId) {
        List<BookingContainerStatusDetail> results = new ArrayList<>();
        for (List<String> batchedFilterIdList : Lists.partition(idList, batchSize)) {
            results.addAll(mapper.getBookingContainerStatusDetail(batchedFilterIdList,requestId));
        }
        return results;
    }

    public List<BookingContainerStatusSummary> getBookingContainerStatusSummaries(List<String> idList, int batchSize, long requestId) {
        List<BookingContainerStatusSummary> results = new ArrayList<>();
        for (List<String> batchedFilterIdList : Lists.partition(idList, batchSize)) {
            results.addAll(mapper.getBookingContainerStatusSummary(batchedFilterIdList,requestId));
        }
        return results;
    }
}
