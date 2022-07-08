package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.ResourceHelper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift.BookingDetailRSMapper;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionParty;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionReference;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class BookingDetailStubbedDao extends BookingDetailDao {

    private BookingDetailRSMapper bookingDetailRSMapper;
    private GeographyMapper geographyMapper;

    @Inject
    public BookingDetailStubbedDao(BookingDetailRSMapper bookingDetailRSMapper,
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
        List<BookingDetail> testBookingDetails = new ArrayList<>();
        try {
            String resource = ResourceHelper.getResourceAsString("templates/bookingdetails.json");
            testBookingDetails = JsonSupport.fromJsonArrayString(resource, new TypeReference<List<BookingDetail>>() {});
            testBookingDetails.addAll(testBookingDetails);
            testBookingDetails.addAll(testBookingDetails);
            testBookingDetails.addAll(testBookingDetails);
            testBookingDetails.addAll(testBookingDetails);
        } catch (IOException e) {
            e.printStackTrace();
        }
        filteredIdList = testBookingDetails.stream().map(BookingDetail::getInttraReferenceNumber).collect(Collectors.toList());
        List<BookingDetail> bookingDetailList = new ArrayList<>();
        for (List<String> batchedFilterIdList : Lists.partition(filteredIdList, revisionBatchSize)) {
            if(batchedFilterIdList != null && !batchedFilterIdList.isEmpty()) {
                List<BookingDetail> tempBookingDetailList = bookingDetailRSMapper.getBookingDetails(batchedFilterIdList);
                prepBookingDetails(tempBookingDetailList);
                bookingDetailList.addAll(tempBookingDetailList);
            }
        }
        bookingDetailList.addAll(testBookingDetails);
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
