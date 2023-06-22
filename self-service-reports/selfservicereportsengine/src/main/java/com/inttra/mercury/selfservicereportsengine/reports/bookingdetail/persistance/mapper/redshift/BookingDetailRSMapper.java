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
            @Result(property = "totalRevisions", column = "total_revisions"),
            @Result(property = "status", column = "last_status"),
            @Result(property = "carrierName", column = "carrier_name"),
            @Result(property = "carrierId", column = "carrier_id"),
            @Result(property = "carrierReferences", column = "carrier_booking_reference"),
            @Result(property = "blReferences", column = "bill_of_lading"),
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
            @Result(property = "lastEventVessel", column = "latest_event_vessel"),
            @Result(property = "lastEventVoyage", column = "latest_event_voyage"),
            @Result(property = "lastReportedEvent", column = "latest_event_typedesc"),
            @Result(property = "latestEventCode", column = "latest_event_typecode"),
            @Result(property = "lastReportedEventDate", column = "latest_event_date"),
            @Result(property = "lastReportedEventLocation", column = "latest_event_location"),
            @Result(property = "firstRevisionDate", column = "first_revision_date"),
            @Result(property = "firstConfirmationDate", column = "first_confirmed_date"),
            @Result(property = "lastConfirmationDate", column = "last_confirmed_date"),
            @Result(property = "revisionDate", column = "revision_date"),
            @Result(property = "inttraReferenceNumber", column = "inttra_reference"),
            @Result(property = "forwarderReferences", column = "forwarders_reference"),
            @Result(property = "purchaseOrderReferences", column = "purchase_order"),
            @Result(property = "contractNumbers", column = "contract_number"),
            @Result(property = "tariffNumbers", column = "tariff_number"),
            @Result(property = "contractPartyReferences", column = "contract_party_reference"),
            @Result(property = "consigneeReferences", column = "consignee_reference"),
            @Result(property = "bookerName", column = "booker_name"),
            @Result(property = "bookerCompanyId", column = "booker_id"),
            @Result(property = "shipperName", column = "shipper_name"),
            @Result(property = "shipperCompanyId", column = "shipper_id"),
            @Result(property = "consigneeName", column = "consignee_name"),
            @Result(property = "consigneeCompanyId", column = "consignee_id"),
            @Result(property = "contractPartyName", column = "contractparty_name"),
            @Result(property = "contractPartyCompanyId", column = "contractparty_id"),
            @Result(property = "mainNotifyPartyName", column = "main_notify_party_name"),
            @Result(property = "mainNotifyPartyCompanyId", column = "main_notify_party_id"),
            @Result(property = "additionalNotifyParty1Name", column = "additional_notify_party1_name"),
            @Result(property = "additionalNotifyParty1CompanyId", column = "additional_notify_party1_id"),
            @Result(property = "additionalNotifyParty2Name", column = "additional_notify_party2_name"),
            @Result(property = "additionalNotifyParty2CompanyId", column = "additional_notify_party2_id"),
            @Result(property = "forwarderName", column = "exportforwarder_name"),
            @Result(property = "forwarderCompanyId", column = "exportforwarder_id"),
            @Result(property = "bookingType", column = "booking_type"),
            @Result(property = "totalContainerCount", column = "total_container_count"),
            @Result(property = "cargoDescription", column = "cargo_description"),
            @Result(property = "reeferShipment", column = "reefer_shipment"),
            @Result(property = "hazmatShipment", column = "hazmat_shipment"),
            @Result(property = "containersLoaded",column = "container_loaded"),
            @Result(property = "totalTEULoaded",column = "teu_loaded"),
            @Result(property = "shipperReferenceNumbers", column = "shippers_reference"),
            @Result(property = "customerShipmentId", column = "customer_shipment_id"),
            @Result(property = "carrierComments", column = "carrier_comments")
    })
    List<BookingDetail> getBookingDetails(@Param("inttraReferenceList") List<String> idList);

}
