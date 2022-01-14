package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.BookingDetailMapper;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Map;

@Slf4j
public class BookingDetailDao {

    private BookingDetailMapper mapper;

    @Inject
    public BookingDetailDao(BookingDetailMapper mapper) {
        this.mapper = mapper;
    }

    public List<Long> getBK2LastRevisionIdList(RequestParameters requestParameters) {
        return mapper.getBK2LastRevisionIdList(requestParameters);
    }

    public List<Long> getBK3LastRevisionIdList_INTTRA(RequestParameters requestParameters) {
        return mapper.getBK3LastRevisionIdList_INTTRA(requestParameters);
    }

    public List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList) {
        return mapper.getLocationCodes(geographyAreaCodeIdList);
    }

    public List<BookingDetail> getBK2BookingDetails(List<Long> versionIds) {
        return mapper.getBk2GetBookingDetails(versionIds);
    }

    public List<BookingDetail> getBk3BookingDetails_INTTRA(List<Long> versionIds) {
        return mapper.getBk3GetBookingDetails_INTTRA(versionIds);
    }
}
