package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.model.AutoBookingReminderDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

/**
 * Mapper class for db-pojo
 */
public interface AutoBookingReminderDetailsMapper {

    @SelectProvider(type = AutoBookingReminderDetailsSqlBuilder.class, method = "buildFilterSqlQuery")
    List<String> getABRFilteredIdList(RequestParameters requestParameters, List<LocationCode> locationCodeList);


    @SelectProvider(type = AutoBookingReminderDetailsSqlBuilder.class, method = "buildABRGetDetailSqlQuery")
    @Results(id = "abrDetail", value = {
            @Result(property = "carrierName", column = "carrier_name"),
            @Result(property = "bookingStatus", column = "last_status"),
            @Result(property = "requestAmendDate", column = "last_revision_date"),
            @Result(property = "bookerName", column = "booker_name"),
            @Result(property = "bookerId", column = "booker_id"),
            @Result(property = "bookerCountryName", column = "booker_country_name"),
            @Result(property = "inttraReferenceNumber", column = "inttra_reference"),
            @Result(property = "carrierBookingNumber", column = "carrier_booking_number"),
            @Result(property = "shippersReferenceNumber", column = "shippers_reference"),
            @Result(property = "originCountryName", column = "plor_country_name"),
            @Result(property = "loadPortCountryName", column = "main_pol_country"),
            @Result(property = "loadPortCityName", column = "main_pol_city"),
            @Result(property = "dischargePortCountryName", column = "main_pod_country"),
            @Result(property = "destinationCountryName", column = "plod_country_name"),
            @Result(property = "vesselVoyage", column = "vessel_voyage"),
            @Result(property = "totalContainerCount", column = "total_container_count"),
            @Result(property = "channel", column = "channel"),
            @Result(property = "serviceType", column = "service_type")
    })
    List<AutoBookingReminderDetail> getABRDetails(@Param("inttraRefIds") List<String> inttraRefList);

    @Select("select max(batch_process_date) as processed_date from edw.edw_booking_report;")
    @Results(id = "processedDate", value = {
            @Result(column = "processed_date",javaType = String.class)
    })
    String getBatchProcessedUptoDate();
}
