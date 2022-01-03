package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface BookingDetailMapper {

    @SelectProvider(type = BookingDetailSqlBuilder.class, method = "buildLegacyBookingDetailQuery")
    List<Long> getLastRevisionIdList(RequestParameters requestParameters);
}
