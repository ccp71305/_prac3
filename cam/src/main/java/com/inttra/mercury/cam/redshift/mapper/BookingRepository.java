package com.inttra.mercury.cam.redshift.mapper;

import com.inttra.mercury.cam.redshift.model.BookingRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

public interface BookingRepository {

    List<BookingRecord> select(@Param("processIds") List<Integer> processIds,
                               @Param("bookerIds") Set<Integer> bookerIds,
                               @Param("bookingStatuses") List<Integer> bookingStatuses,
                               @Param("referenceTypes") List<Integer> referenceTypes,
                               @Param("partyTypes") List<Integer> partyTypes);

}
