package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.oracle.BookingDetailMapper;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.oracle.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.redshift.BookingDetailRSMapper;
import lombok.extern.slf4j.Slf4j;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class BookingDetailDao {

    private BookingDetailRSMapper bookingDetailRSMapper;
    private GeographyMapper geographyMapper;

    @Inject
    public BookingDetailDao(BookingDetailRSMapper bookingDetailRSMapper,
                            GeographyMapper geographyMapper) {
        this.bookingDetailRSMapper = bookingDetailRSMapper;
        this.geographyMapper = geographyMapper;
    }



    public List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList) {
        return geographyMapper.getLocationCodes(geographyAreaCodeIdList);
    }

    public List<BigInteger> getFilteredBookingRevisionList(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        return bookingDetailRSMapper.getBookingFilteredRevisionIdList(requestParameters, locationCodeList);
    }

    public List<BookingDetail> getBookingDetails(List<BigInteger> revisionIdList) {
        return bookingDetailRSMapper.getBookingDetails(revisionIdList);
    }


}
