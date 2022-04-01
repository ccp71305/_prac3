package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift.BookingDetailRSMapper;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionParty;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionReference;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class BookingDetailRSDao extends BookingDetailDao {

    private BookingDetailRSMapper bookingDetailRSMapper;
    private GeographyMapper geographyMapper;

    @Inject
    public BookingDetailRSDao(BookingDetailRSMapper bookingDetailRSMapper,
                              GeographyMapper geographyMapper) {
        this.bookingDetailRSMapper = bookingDetailRSMapper;
        this.geographyMapper = geographyMapper;
    }

    @Override
    public List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList) {
        return geographyMapper.getLocationCodes(geographyAreaCodeIdList);
    }

    @Override
    public List<BookingDetail> getBookingDetails(RequestParameters requestParameters, List<LocationCode> locationCodeList, int revisionBatchSize) {
        List<String> filteredIdList = bookingDetailRSMapper.getBookingFilteredIdList(requestParameters, locationCodeList);
        List<BookingDetail> bookingDetailList = new ArrayList<>();
        for (List<String> batchedFilterIdList : Lists.partition(filteredIdList, revisionBatchSize)) {
            if(batchedFilterIdList != null && !batchedFilterIdList.isEmpty()) {
                List<BookingDetail> tempBookingDetailList = bookingDetailRSMapper.getBookingDetails(batchedFilterIdList);
                prepBookingDetails(tempBookingDetailList);
                bookingDetailList.addAll(tempBookingDetailList);
            }
        }
        return bookingDetailList;
    }

    @Override
    protected List<TransactionParty> getTransactionParties(BookingDetail bookingDetail) {
        return null;
    }

    @Override
    protected List<TransactionReference> getTransactionReferences(BookingDetail bookingDetail) {
       return null;
    }

    @Override
    protected void prepAdditionalInfo(BookingDetail bookingDetail) {
        setInTransitValue(bookingDetail);
    }

    @Override
    protected void prepBookingDetails(List<BookingDetail> bookingDetailList) {
        if(bookingDetailList != null && !bookingDetailList.isEmpty()) {
            for (BookingDetail bookingDetail : bookingDetailList) {
                prepAdditionalInfo(bookingDetail);
            }
        }
    }
}
