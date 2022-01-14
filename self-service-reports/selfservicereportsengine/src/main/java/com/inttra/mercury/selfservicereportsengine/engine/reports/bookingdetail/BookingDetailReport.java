package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail;

import com.google.common.collect.Lists;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.BookingDetailDao;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class BookingDetailReport extends Report {

    private BookingDetailDao bookingDetailDao;
    private List<LocationCode> locationCodes;
    List<BookingDetail> bookingDetails = new ArrayList<>();

    @Override
    protected void preExecute() {
        this.bookingDetailDao = this.injector.getInstance(BookingDetailDao.class);
        loadLocationCodes();
    }

    @Override
    protected void execute() {
        loadBK2Details();
        loadBK3Details();


    }

    private void loadBK2Details(){
        if(bookingDetails == null) {
            this.bookingDetails = new ArrayList<>();
        }
        List<Long> filterBookingVersionList = bookingDetailDao.getBK2LastRevisionIdList(this.requestParameters);
        for (List<Long> versionList : Lists.partition(filterBookingVersionList.stream().distinct().collect(Collectors.toList()), 100)) {
            if(versionList != null && !versionList.isEmpty()) {
                bookingDetails.addAll(bookingDetailDao.getBK2BookingDetails(versionList));
            }
        }
    }

    private void loadBK3Details() {
        if(bookingDetails == null) {
            this.bookingDetails = new ArrayList<>();
        }
        List<Long> filterBookingVersionList = bookingDetailDao.getBK3LastRevisionIdList_INTTRA(this.requestParameters);
        for (List<Long> versionList : Lists.partition(filterBookingVersionList.stream().distinct().collect(Collectors.toList()), 100)) {
            if(versionList != null && !versionList.isEmpty()) {
                List<BookingDetail> tempBookingDetailList = bookingDetailDao.getBk3BookingDetails_INTTRA(versionList);
                prepBK3BookingDetails(tempBookingDetailList);
                bookingDetails.addAll(tempBookingDetailList);
            }
        }
    }

    private void prepBK3BookingDetails(List<BookingDetail> tempBookingDetailList) {
        tempBookingDetailList.forEach(bookingDetail -> {
            System.out.println(bookingDetail);
        });
    }

    @Override
    protected void postExecute() {

    }

    private void loadLocationCodes() {
        validateServices();
        List<String> geographyIdList = new ArrayList<>();
        locationCodes = new ArrayList<>();
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PLACE_OF_RECEIPT_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_DISCHARGE_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PLACE_OF_DELIVERY_ID));
        geographyIdList = geographyIdList.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if(!geographyIdList.isEmpty()) {
            this.locationCodes = this.bookingDetailDao.getLocationCode(geographyIdList.stream().distinct().collect(Collectors.toList()));
        }
    }

    private void validateServices() {
        if(this.bookingDetailDao == null) {
            throw new IllegalStateException(BookingDetailDao.class.getName() + " Object is not loaded. ");
        }
    }
}
