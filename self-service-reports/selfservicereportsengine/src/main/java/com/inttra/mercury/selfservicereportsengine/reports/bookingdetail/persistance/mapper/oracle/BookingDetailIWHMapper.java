package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.type.JdbcType;

import java.util.List;

public interface BookingDetailIWHMapper {

    @SelectProvider(type = BookingDetailLegacySqlBuilder.class, method = "buildBookingDetailQuery")
    List<Long> getBK2LastRevisionIdList(RequestParameters requestParameters);

    @SelectProvider(type = BookingDetailSqlBuilder.class, method = "buildBookingDetailQuery_INTTRA")
    List<Long> getBK3LastRevisionIdList_INTTRA(RequestParameters requestParameters, List<LocationCode> locationCodeList);

    @SelectProvider(type = BookingDetailSqlBuilder.class, method = "buildBookingDetailQuery_NON_INTTRA")
    List<Long> getBK3LastRevisionIdList_NON_INTTRA(RequestParameters requestParameters, List<LocationCode> locationCodeList);


    @SelectProvider(type = BookingDetailLegacySqlBuilder.class, method = "getBk2GetBookingDetails")
    @Results(id = "bk2BookingDetailResults", value = {
            @Result(property = "bookingId", column = "ORIGINAL_BOOKING_ID"),
            @Result(property = "version_id", column = "LAST_REVISION_ID"),
            @Result(property = "totalRevisions", column = "TOTAL_REVISIONS"),
            @Result(property = "status", column = "LAST_STATUS"),
            @Result(property = "carrierId", column = "CARRIER_COMPANY_ID"),
            @Result(property = "carrierName", column = "CARRIER_COMPANY_NAME"),
            @Result(property = "carrierReferences", column = "CARRIER_REFERENCE"),
            @Result(property = "blReferences", column = "BL_REFERENCE_LIST"),
            @Result(property = "moveType", column = "MOVE_TYPE"),
            @Result(property = "plorETD", column = "PLOR_ETD"),
            @Result(property = "plorLocation", column = "PLOR_Location"),
            @Result(property = "polETD", column = "MAIN_POL_ETD"),
            @Result(property = "polLocation", column = "POL_Location"),
            @Result(property = "podETA", column = "MAIN_POD_ETA"),
            @Result(property = "podLocation", column = "POD_Location"),
            @Result(property = "plodETA", column = "PLOD_ETA"),
            @Result(property = "plodLocation", column = "PLOD_Location"),
            @Result(property = "containerProfileCode", column = "CONTAINER_PROFILE_CODE"),
            @Result(property = "containerType", column = "ContainerType"),
            @Result(property = "containerNumber", column = "CONTAINER_NUMBER"),
            @Result(property = "lastEventVessel", column = "LAST_EVENT_VESSEL"),
            @Result(property = "lastEventVoyage", column = "LAST_EVENT_VOYAGE"),
            @Result(property = "lastReportedEvent", column = "LAST_REPORTED_EVENT"),
            @Result(property = "lastReportedEventDate", column = "LAST_REPORTED_EVENT_DATE"),
            @Result(property = "lastReportedEventLocation", column = "LAST_REPORTED_EVENT_LOCATION"),
            @Result(property = "firstRevisionDate", column = "FIRST_REVISION_DATE"),
            @Result(property = "firstConfirmationDate", column = "FIRST_CONFIRMATION_DATE"),
            @Result(property = "lastConfirmationDate", column = "LAST_CONFIRMATION_DATE"),
            @Result(property = "revisionDate", column = "REVISION_DATE"),
            @Result(property = "inttraReferenceNumber", column = "INTTRA_REF_NUMBER"),
            @Result(property = "forwarderReferences", column = "FW_REFERENCE_LIST"),
            @Result(property = "purchaseOrderReferences", column = "PO_REFERENCE_LIST"),
            @Result(property = "contractNumbers", column = "CT_REFERENCE_LIST"),
            @Result(property = "tariffNumbers", column = "TARIFFNUMBER_LIST"),
            @Result(property = "contractPartyReferences", column = "CP_REFERENCE_LIST"),
            @Result(property = "consigneeReferences", column = "CN_REFERENCE_LIST"),
            @Result(property = "bookerName", column = "BOOKER_COMPANY_NAME"),
            @Result(property = "bookerCompanyId", column = "BOOKER_COMPANY_ID"),
            @Result(property = "shipperName", column = "SHIPPER_COMPANY_NAME"),
            @Result(property = "shipperCompanyId", column = "SHIPPER_COMPANY_ID"),
            @Result(property = "consigneeName", column = "CONSIGNEE_COMPANY_NAME"),
            @Result(property = "consigneeCompanyId", column = "CONSIGNEE_COMPANY_ID"),
            @Result(property = "contractPartyName", column = "CONTRACT_COMPANY_NAME"),
            @Result(property = "contractPartyCompanyId", column = "CONTRACT_COMPANY_ID"),
            @Result(property = "mainNotifyPartyName", column = "MAIN_NOTIFY_PARTY_NAME"),
            @Result(property = "mainNotifyPartyCompanyId", column = "MAIN_NOTIFY_PARTY_ID"),
            @Result(property = "additionalNotifyParty1Name", column = "NOTIFY2_COMPANY_NAME"),
            @Result(property = "additionalNotifyParty1CompanyId", column = "NOTIFY2_COMPANY_ID"),
            @Result(property = "additionalNotifyParty2Name", column = "NOTIFY3_COMPANY_NAME"),
            @Result(property = "additionalNotifyParty2CompanyId", column = "NOTIFY3_COMPANY_ID"),
            @Result(property = "forwarderName", column = "FORWARDER_COMPANY_NAME"),
            @Result(property = "forwarderCompanyId", column = "FORWARDER_COMPANY_ID"),
            @Result(property = "bookingType", column = "BOOKING_TYPE"),
            @Result(property = "totalContainerCount", column = "TOTAL_CONTAINER_COUNT"),
            @Result(property = "cargoDescription", column = "cargo_description"),
            @Result(property = "reeferShipment", column = "REEFER_FLAG"),
            @Result(property = "hazmatShipment", column = "HAZMAT_FLAG"),
            @Result(property = "shipperReferenceNumbers", column = "SH_REFERENCE_LIST"),
            @Result(property = "customerShipmentId", column = "SHIPMENT_ID"),
            @Result(property = "inTransit", column = "IN_TRANSIT")
    })
    List<BookingDetail> getBk2GetBookingDetails(@Param("revisionIdList") List<Long> revisionIdList);



    @SelectProvider(type = BookingDetailSqlBuilder.class, method = "getBk3GetBookingDetails_INTTRA")
    @Results(id = "BK3BookingDetailResults", value = {
            @Result(property = "bookingId", column = "BOOKING_ID"),
            @Result(property = "version_id", column = "LAST_VERSION_ID"),
            @Result(property = "status", column = "LAST_STATUS"),
            @Result(property = "carrierId", column = "CARRIER_ID"),
            @Result(property = "carrierName", column = "CARRIER_NAME"),
            @Result(property = "carrierReferences", column = "CARRIER_REFERENCE_NUMBER"),
            @Result(property = "bk_references", column = "REFERENCES_ARRAY", jdbcType = JdbcType.CLOB),
            @Result(property = "moveType", column = "MOVE_TYPE"),
            @Result(property = "plorETD", column = "EARLIEST_DEPARTURE_DATE"),
            @Result(property = "plorLocation", column = "PLOR_LOCATION"),
            @Result(property = "bk_transportlegs", column = "TRANSPORT_LEGS", jdbcType = JdbcType.CLOB),
            @Result(property = "polETD", column = "POL_ESTIMATED_DEPARTURE_DATE"),
            @Result(property = "podETA", column = "POD_ESTIMATED_ARRIVAL_DATE"),
            @Result(property = "plodETA", column = "LATEST_DELIVERY_DATE"),
            @Result(property = "plodLocation", column = "PLOD_LOCATION"),
            @Result(property = "bk_packages", column = "PACKAGES", jdbcType = JdbcType.CLOB),
            @Result(property = "reeferShipment", column = "REEFER_FLAG"),
            @Result(property = "hazmatShipment", column = "HAZMAT_FLAG"),
            @Result(property = "customerShipmentId", column = "SHIPMENT_ID"),
            @Result(property = "inttraReferenceNumber", column = "INTTRA_REFERENCE_NUMBER"),
            @Result(property = "bookingType", column = "BOOKING_TYPE"),
            @Result(property = "containerProfileCode", column = "CONTAINER_PROFILE_CODE"),
            @Result(property = "containerType", column = "CONTAINER_TYPE"),
            @Result(property = "containerNumber", column = "CONTAINER_NUMBER"),
            @Result(property = "lastEventVessel", column = "LAST_EVENT_VESSEL"),
            @Result(property = "lastEventVoyage", column = "LAST_EVENT_VOYAGE"),
            @Result(property = "lastReportedEvent", column = "LAST_REPORTED_EVENT"),
            @Result(property = "lastReportedEventDate", column = "LAST_REPORTED_EVENT_DATE"),
            @Result(property = "lastReportedEventLocation", column = "LAST_REPORTED_EVENT_LOCATION"),
            @Result(property = "firstRevisionDate", column = "FIRST_VERSION_DATE"),
            @Result(property = "firstConfirmationDate", column = "FIRST_CONFIRMATION_DATE"),
            @Result(property = "lastConfirmationDate", column = "LAST_CONFIRMATION_DATE"),
            @Result(property = "revisionDate", column = "VERSION_DATE"),
            @Result(property = "bookerName", column = "BOOKER_NAME"),
            @Result(property = "bookerCompanyId", column = "BOOKER_ID"),
            @Result(property = "totalContainerCount", column = "TOTAL_CONTAINER_COUNT"),
            @Result(property = "bk_comments", column = "COMMENTS", jdbcType = JdbcType.CLOB),
            @Result(property = "bk_parties", column = "PARTIES")
    })
    List<BookingDetail> getBk3GetBookingDetails_INTTRA(@Param("versionIdList") List<Long> versionIdList);

    @SelectProvider(type = BookingDetailSqlBuilder.class, method = "getBk3GetBookingDetails_NON_INTTRA")
    @ResultMap("BK3BookingDetailResults")
    List<BookingDetail> getBk3GetBookingDetails_NON_INTTRA(@Param("versionIdList") List<Long> versionIdList);

}
