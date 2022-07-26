package com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusSummary;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface BookingContainerStatusMapper {

    @SelectProvider(type = BookingContainerStatusSqlBuilder.class, method = "buildFilterSqlQuery")
    List<String> getBookingContainerFilteredIdList(@Param("requestParameters") RequestParameters requestParameters, @Param("additionalParameters") AdditionalParameters additionalParameters, @Param("requestId") long requestId);

    @SelectProvider(type = BookingContainerStatusSqlBuilder.class, method = "buildGetDetailSqlQuery")
    @Results(id = "bkContainerDetail", value = {
            @Result(property = "carrierBookingNumber", column = "carrier_booking_reference"),
            @Result(property = "billOfLadingNumber", column = "bill_of_lading"),
            @Result(property = "carrierName", column = "carrier_name"),
            @Result(property = "containerTypeCode", column = "container_profile_code"),
            @Result(property = "containerTypeDescription", column = "container_type"),
            @Result(property = "containerNumber", column = "container_number"),
            @Result(property = "vesselName", column = "vessel_name"),
            @Result(property = "voyageNumber", column = "voyage_number"),
            @Result(property = "eventDescription", column = "event_type_desc"),
            @Result(property = "eventDateTime", column = "event_date"),
            @Result(property = "eventLocation", column = "latest_event_location")
    })
    List<BookingContainerStatusDetail> getBookingContainerStatusDetail(@Param("idList") List<String> idList, @Param("requestId") long requestId);

    @SelectProvider(type = BookingContainerStatusSqlBuilder.class, method = "buildGetSummarySqlQuery")
    @Results(id = "bkContainerSummary", value = {
            @Result(property = "carrierBookingNumber", column = "carrier_booking_reference"),
            @Result(property = "billOfLadingNumber", column = "bill_of_lading"),
            @Result(property = "carrierName", column = "carrier_name"),
            @Result(property = "moveType", column = "move_type_desc"),
            @Result(property = "placeOfReceipt", column = "plor_location"),
            @Result(property = "earliestDepartureDate", column = "plor_etd"),
            @Result(property = "portOfLoad", column = "pol_location"),
            @Result(property = "estimatedDepartureDate", column = "main_pol_etd"),
            @Result(property = "portOfDischarge", column = "pod_location"),
            @Result(property = "estimatedArrivalDate", column = "main_pod_eta"),
            @Result(property = "placeOfDelivery", column = "plod_location"),
            @Result(property = "latestDeliveryDate", column = "plod_eta"),
            @Result(property = "containerNumber", column = "container_number"),
            @Result(property = "latestEventVessel", column = "latest_event_vessel"),
            @Result(property = "latestEventVoyage", column = "latest_event_voyage"),
            @Result(property = "latestReportedEvent", column = "latest_event_typedesc"),
            @Result(property = "latestEventDate", column = "latest_event_date"),
            @Result(property = "latestEventLocation", column = "latest_event_location")
    })
    List<BookingContainerStatusSummary> getBookingContainerStatusSummary(@Param("idList") List<String> idList, @Param("requestId") long requestId);
}
