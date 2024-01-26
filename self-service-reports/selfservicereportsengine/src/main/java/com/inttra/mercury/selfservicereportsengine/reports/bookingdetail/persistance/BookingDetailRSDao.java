package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift.BookingDetailRSMapper;
import lombok.extern.slf4j.Slf4j;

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
    public List<String> getBookingFilteredIdList(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        return bookingDetailRSMapper.getBookingFilteredIdList(requestParameters, locationCodeList);//------------small
    }

    @Override
    public List<BookingDetail> getBookingDetails(List<String> batchedFilterIdList) {
        List<BookingDetail> bookingDetailList = bookingDetailRSMapper.getBookingDetails(batchedFilterIdList);//-------big
        prepBookingDetails(bookingDetailList);
        return bookingDetailList;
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
