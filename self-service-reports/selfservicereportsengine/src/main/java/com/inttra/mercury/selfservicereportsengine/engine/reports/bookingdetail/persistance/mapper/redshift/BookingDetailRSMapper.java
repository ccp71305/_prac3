package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.redshift;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model.BookingDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;
import java.math.BigInteger;
import java.util.List;

public interface BookingDetailRSMapper {

    @SelectProvider(type = BookingDetailRSSqlBuilder.class, method = "buildFilterSqlQuery")
    List<BigInteger> getBookingFilteredRevisionIdList(RequestParameters requestParameters, List<LocationCode> locationCodeList);

    @SelectProvider(type = BookingDetailRSSqlBuilder.class, method = "buildQueryToGetBookingDetails")
    @Results(id = " bookingDetails", value = {
            @Result(property = "bookingId", column = "original_booking_id"),
            @Result(property = "version_id", column = "last_source_version_id"),
            @Result(property = "status", column = "last_status"),
            @Result(property = "carrierId", column = "carrier_company_id"),
            @Result(property = "carrierName", column = "carrier_company_name"),
            @Result(property = "carrierReferences", column = "carrier_reference"),
            @Result(property = "moveType", column = "move_type_desc"),
            @Result(property = "plorETD", column = "plor_etd"),
            @Result(property = "plorLocation", column = "plor_location"),
            @Result(property = "polLocation", column = "pol_location"),
            @Result(property = "polETD", column = "pol_etd"),
            @Result(property = "podLocation", column = "pod_location"),
            @Result(property = "podETA", column = "pod_etd"),
            @Result(property = "plodETA", column = "plod_eta"),
            @Result(property = "plodLocation", column = "plod_location"),
            @Result(property = "reeferShipment", column = "reefer_ind"),
            @Result(property = "hazmatShipment", column = "hazmat_ind"),
            @Result(property = "customerShipmentId", column = "customer_shipment_id"),
            @Result(property = "inttraReferenceNumber", column = "inttra_reference"),
            @Result(property = "bookingType", column = "booking_type"),
            @Result(property = "containerProfileCode", column = "container_profile_code"),
            @Result(property = "containerType", column = "equivalent_to_code"),
            @Result(property = "containerNumber", column = "container_number"),
            @Result(property = "firstRevisionDate", column = "first_revision_date"),
            @Result(property = "firstConfirmationDate", column = "first_confirmed_revision_date"),
            @Result(property = "lastConfirmationDate", column = "last_confirmed_date"),
            @Result(property = "revisionDate", column = "version_date"),
            @Result(property = "cargoDescription", column = "cargo_description"),
            @Result(property = "totalContainerCount", column = "total_container_count"),
            @Result(property = "carrierComments", column = "carrier_comments"),
            @Result(property = "bk_parties", column = "bk_parties"),
            @Result(property = "bk_references", column = "bk_references")
    })
    List<BookingDetail> getBookingDetails(@Param("revisionIdList") List<BigInteger> revisionList);

}
