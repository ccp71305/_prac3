package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.BookingDetailMapper;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@Slf4j
public class BookingDetailDao {

    private BookingDetailMapper mapper;

    @Inject
    public BookingDetailDao(BookingDetailMapper mapper) {
        this.mapper = mapper;
    }

    public List<Long> getFilteredBookingVersionIdList(RequestParameters requestParameters) {
        return mapper.getLastRevisionIdList(requestParameters);
    }
}
