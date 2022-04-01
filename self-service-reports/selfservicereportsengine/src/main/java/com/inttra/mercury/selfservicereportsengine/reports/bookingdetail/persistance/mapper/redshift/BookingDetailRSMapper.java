package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface BookingDetailRSMapper {

    @SelectProvider(type = BookingDetailRSSqlBuilder.class, method = "buildFilterSqlQuery")
    List<String> getBookingFilteredIdList(RequestParameters requestParameters, List<LocationCode> locationCodeList);

    @SelectProvider(type = BookingDetailRSSqlBuilder.class, method = "buildQueryToGetBookingDetails")
    @Results(id = " bookingDetails", value = {
            @Result(property = "bookingId", column = "original_booking_id"),
            @Result(property = "version_id", column = "last_source_version_id"),
            @Result(property = "totalRevisions", column = "status_desc"),
            @Result(property = "status", column = "status_desc"),
            @Result(property = "carrierName", column = "carrier_company_id"),
            @Result(property = "carrierId", column = "carrier_company_name"),
            @Result(property = "carrierReferences", column = "carrier_booking_reference"),
            @Result(property = "blReferences", column = "move_type_desc"),
            @Result(property = "moveType", column = "move_type_desc"),
            @Result(property = "plorLocation", column = "plor_location"),
            @Result(property = "plorETD", column = "plor_etd"),
            @Result(property = "polLocation", column = "pol_location"),
            @Result(property = "polETD", column = "main_pol_etd"),
            @Result(property = "podLocation", column = "pod_location"),
            @Result(property = "podETA", column = "main_pod_eta"),
            @Result(property = "plodLocation", column = "plod_location"),
            @Result(property = "plodETA", column = "plod_eta"),
            @Result(property = "containerProfileCode", column = "container_profile_code"),
            @Result(property = "containerType", column = "containerType"),
            @Result(property = "containerNumber", column = "container_number"),
            @Result(property = "lastEventVessel", column = "reefer_ind"),
            @Result(property = "lastEventVoyage", column = "reefer_ind"),
            @Result(property = "lastReportedEvent", column = "reefer_ind"),
            @Result(property = "lastReportedEventDate", column = "reefer_ind"),
            @Result(property = "lastReportedEventLocation", column = "reefer_ind"),
            @Result(property = "firstRevisionDate", column = "first_revision_date"),
            @Result(property = "firstConfirmationDate", column = "first_confirmed_date"),
            @Result(property = "lastConfirmationDate", column = "last_confirmed_date"),
            @Result(property = "revisionDate", column = "revision_date"),
            @Result(property = "inttraReferenceNumber", column = "inttra_reference"),
            @Result(property = "forwarderReferences", column = "reefer_ind"),
            @Result(property = "purchaseOrderReferences", column = "reefer_ind"),
            @Result(property = "contractNumbers", column = "reefer_ind"),
            @Result(property = "tariffNumbers", column = "reefer_ind"),
            @Result(property = "contractPartyReferences", column = "reefer_ind"),
            @Result(property = "consigneeReferences", column = "reefer_ind"),
            @Result(property = "bookerName", column = "reefer_ind"),
            @Result(property = "bookerCompanyId", column = "hazmat_ind"),
            @Result(property = "shipperName", column = "reefer_ind"),
            @Result(property = "shipperCompanyId", column = "hazmat_ind"),
            @Result(property = "consigneeName", column = "reefer_ind"),
            @Result(property = "consigneeCompanyId", column = "hazmat_ind"),
            @Result(property = "contractPartyName", column = "reefer_ind"),
            @Result(property = "contractPartyCompanyId", column = "hazmat_ind"),
            @Result(property = "mainNotifyPartyName", column = "reefer_ind"),
            @Result(property = "mainNotifyPartyCompanyId", column = "hazmat_ind"),
            @Result(property = "additionalNotifyParty1Name", column = "reefer_ind"),
            @Result(property = "additionalNotifyParty1CompanyId", column = "hazmat_ind"),
            @Result(property = "additionalNotifyParty2Name", column = "reefer_ind"),
            @Result(property = "additionalNotifyParty2CompanyId", column = "hazmat_ind"),
            @Result(property = "forwarderName", column = "reefer_ind"),
            @Result(property = "forwarderCompanyId", column = "hazmat_ind"),
            @Result(property = "bookingType", column = "booking_type"),
            @Result(property = "totalContainerCount", column = "total_container_count"),
            @Result(property = "cargoDescription", column = "cargo_description"),
            @Result(property = "reeferShipment", column = "reefer_ind"),
            @Result(property = "hazmatShipment", column = "hazmat_ind"),
            @Result(property = "shipperReferenceNumbers", column = "customer_shipment_id"),
            @Result(property = "customerShipmentId", column = "customer_shipment_id"),
            @Result(property = "carrierComments", column = "carrier_comments"),

    })
    List<BookingDetail> getBookingDetails(@Param("inttraReferenceList") List<String> idList);

}
