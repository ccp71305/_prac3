package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.BookingDetailMapper;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.GeographyMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class BookingDetailDao {

    private BookingDetailMapper bookingDetailMapper;
    private GeographyMapper geographyMapper;

    @Inject
    public BookingDetailDao(BookingDetailMapper bookingDetailMapper,
                            GeographyMapper geographyMapper) {
        this.bookingDetailMapper = bookingDetailMapper;
        this.geographyMapper = geographyMapper;
    }

    public List<Long> getBK2LastRevisionIdList(RequestParameters requestParameters) {
        List<Long> results = new ArrayList<>();
        results.addAll(Arrays.asList(152687952L,
                152687791L,
                152687559L,
                152687251L));
        results.addAll(bookingDetailMapper.getBK2LastRevisionIdList(requestParameters));
        return results;
    }

    public List<Long> getBK3LastRevisionIdList_INTTRA(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        List<Long> results = new ArrayList<>();
        results.addAll(bookingDetailMapper.getBK3LastRevisionIdList_INTTRA(requestParameters, locationCodeList));
        results.addAll(Arrays.asList(2005484003001L, 2005484002001L, 2005484001001L, 2015065733008L, 2005430028002L));
        return results;
    }

    public List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList) {
        return geographyMapper.getLocationCodes(geographyAreaCodeIdList);
    }

    public List<BookingDetail> getBK2BookingDetails(List<Long> versionIds) {
        return bookingDetailMapper.getBk2GetBookingDetails(versionIds);
    }

    public List<BookingDetail> getBk3BookingDetails_INTTRA(List<Long> versionIds) {
        return bookingDetailMapper.getBk3GetBookingDetails_INTTRA(versionIds);
    }
}
