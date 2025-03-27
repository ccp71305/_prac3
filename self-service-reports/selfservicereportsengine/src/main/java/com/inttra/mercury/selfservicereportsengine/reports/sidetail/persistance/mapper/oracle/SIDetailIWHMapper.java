package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.oracle;

import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface SIDetailIWHMapper {
    @SelectProvider(type = SIDetailIIWHSQLBuilder.class ,method = "buildFiltredSqlQuery")
    List<String> getSiFilteredIdList(RequestParameters requestParameters);

    @SelectProvider(type = SIDetailIIWHSQLBuilder.class,method = "buildQueryToGetIWHSiDetails")
    @Results(id = "siDetailsIWH",value = {
            @Result(property = "siId", column = "ORIGINAL_SI_ID"),
            @Result(property = "firstRevesionDate", column = "FIRST_REVISION_DATE"),
            @Result(property = "revisionDate", column = "REVISION_DATE"),
            @Result(property = "documentStatus", column = "STATUS"),
            @Result(property = "ackStatus", column = "ACKNOWLEDGEMENT_STATUS"),
            @Result(property = "ackDate", column = "ACKNOWLEDGEMENT_DATE"),
            @Result(property = "shipmentId", column = "SHIPMENT_ID"),
            @Result(property = "carrierBookingNumber", column = "carrier_booking_reference"),
            @Result(property = "billOfLadingNumber", column = "bill_of_lading_reference"),
            @Result(property = "shipperReference", column = "shipper_reference"),
            @Result(property = "forwarderReference", column = "forwarder_reference"),
            @Result(property = "contractReference", column = "contract_reference"),
            @Result(property = "exportReference", column = "export_reference"),
            @Result(property = "poNumber", column = "purchase_order_reference"),
            @Result(property = "consigneeOrderReference", column = "consignee_order_reference"),
            @Result(property = "intReference", column = "itn_reference"),
            @Result(property = "fmcReference", column = "fmc_reference"),
            @Result(property = "carrierName", column = "CARRIER_COMPANY_NAME"),
            @Result(property = "carrierId", column = "CARRIER_COMPANY_ID"),
            @Result(property = "requester", column = "REQUESTOR_COMPANY_NAME"),
            @Result(property = "requesterId", column = "REQUESTOR_COMPANY_ID"),
            @Result(property = "shipper", column = "SHIPPER_COMPANY_NAME"),
            @Result(property = "shipperId", column = "SHIPPER_COMPANY_ID"),
            @Result(property = "forwarder", column = "FORWARDER_COMPANY_NAME"),
            @Result(property = "forwarderId", column = "FORWARDER_COMPANY_ID"),
            @Result(property = "consignee", column = "CONSIGNEE_COMPANY_NAME"),
            @Result(property = "consigneeId", column = "CONSIGNEE_COMPANY_ID"),
            @Result(property = "notifyParty", column = "NOTIFY_COMPANY_NAME"),
            @Result(property = "notifyPartyId", column = "NOTIFY_COMPANY_ID"),
            @Result(property = "additionalNotifyParty", column = "NOTIFY1_COMPANY_NAME"),
            @Result(property = "additionalNotifyPartyId", column = "NOTIFY1_COMPANY_ID"),
            @Result(property = "additionalNotifyParty2", column = "NOTIFY2_COMPANY_NAME"),
            @Result(property = "additionalNotifyParty2Id", column = "NOTIFY2_COMPANY_ID"),
            @Result(property = "contractParty", column = "contract_party"),
            @Result(property = "contractPartyId", column = "contract_party_id"),
            @Result(property = "freightPayer", column = "freight_payer"),
            @Result(property = "freightPayerId", column = "freight_payer_id"),
            @Result(property = "moveType", column = "MOVE_TYPE"),
            @Result(property = "shipmentType", column = "SERVICE_TYPE"),
            @Result(property = "mainVessel", column = "MAIN_TRANSPORT_NAME"),
            @Result(property = "mainVoyage", column = "MAIN_CONVEYANCE_NUMBER"),
            @Result(property = "mainIMO", column = "TRANSPORT_CODE"),
            @Result(property = "PlaceOfCarrierReceiptPLOR", column = "MAIN_PLOR_GEO"),
            @Result(property = "mainPortOfLoad", column = "MAIN_POL_GEO"),
            @Result(property = "mainPortOfDischarge", column = "MAIN_POD_GEO"),
            @Result(property = "placeOfCarrierDeliveryPLOD", column = "MAIN_PLOD_GEO"),
            @Result(property = "containerNumber", column = "CONTAINER_NUMBERS"),
            @Result(property = "containerTypeCode", column = "CONTAINER_PROFILE_CODE"),
            @Result(property = "containerTypeDescription", column = "CONTAINER_TYPE"),
            @Result(property = "packageLevel", column = "PACKAGE_LEVEL"),
            @Result(property = "marksAndNumbers", column = "MARKS_AND_NUMBERS_CLOB_ID"),
//            @Result(property = "packageCount", column = "PACKAGE_COUNT"),
//            @Result(property = "packageType", column = "PACKAGE_TYPE"),
            @Result(property = "cargoDescription", column = "CARGO_DESCRIPTION_INIT"),
            @Result(property = "hsCode", column = "HARMONIZED_SYSTEM_CODE"),
            @Result(property = "ncmCode", column = "NCM_CODE_LIST"),
            @Result(property = "scheduleBCode", column = "SCHEDULE_B_CODE"),
            @Result(property = "dangerousGoodsNumber", column = "UN_NUMBER"),
            @Result(property = "refferComments", column = "REEFER_COMMENTS_CLOB_ID"),
            @Result(property = "temperature",column = "REEFER_TEMPS"),
            @Result(property = "weight", column = "WEIGHT"),
            @Result(property = "siName", column = "SI_NAME"),
            @Result(property = "channel", column = "CHANNEL"),
            @Result(property = "timeSentOutToCarrier",column = "OUTBOUND_DATE")
    })
    List<SIDetail> getIWHSIDetails(@Param("originalSiIdList") List<String> revisionIdList);

    @SelectProvider(type = SIDetailIIWHSQLBuilder.class,method = "buildQueryToGetIWHSiSummary")
    @Results(id = "siSummaryIWH",value = {
            @Result(property = "siId", column = "ORIGINAL_SI_ID"),
            @Result(property = "firstRevesionDate", column = "FIRST_REVISION_DATE"),
            @Result(property = "revisionDate", column = "REVISION_DATE"),
            @Result(property = "documentStatus", column = "STATUS"),
            @Result(property = "ackStatus", column = "ACKNOWLEDGEMENT_STATUS"),
            @Result(property = "ackDate", column = "ACKNOWLEDGEMENT_DATE"),
            @Result(property = "shipmentId", column = "SHIPMENT_ID"),
            @Result(property = "carrierBookingNumber", column = "carrier_booking_reference"),
            @Result(property = "billOfLadingNumber", column = "bill_of_lading_reference"),
            @Result(property = "carrierName", column = "CARRIER_COMPANY_NAME"),
            @Result(property = "carrierId", column = "CARRIER_COMPANY_ID"),
            @Result(property = "requester", column = "REQUESTOR_COMPANY_NAME"),
            @Result(property = "requesterId", column = "REQUESTOR_COMPANY_ID"),
            @Result(property = "shipper", column = "SHIPPER_COMPANY_NAME"),
            @Result(property = "shipperId", column = "SHIPPER_COMPANY_ID"),
            @Result(property = "forwarder", column = "FORWARDER_COMPANY_NAME"),
            @Result(property = "forwarderId", column = "FORWARDER_COMPANY_ID"),
            @Result(property = "consignee", column = "CONSIGNEE_COMPANY_NAME"),
            @Result(property = "consigneeId", column = "CONSIGNEE_COMPANY_ID"),
            @Result(property = "notifyParty", column = "NOTIFY_COMPANY_NAME"),
            @Result(property = "notifyPartyId", column = "NOTIFY_COMPANY_ID"),
            @Result(property = "additionalNotifyParty", column = "NOTIFY1_COMPANY_NAME"),
            @Result(property = "additionalNotifyPartyId", column = "NOTIFY1_COMPANY_ID"),
            @Result(property = "additionalNotifyParty2", column = "NOTIFY2_COMPANY_NAME"),
            @Result(property = "additionalNotifyParty2Id", column = "NOTIFY2_COMPANY_ID"),
            @Result(property = "contractParty", column = "contract_party"),
            @Result(property = "contractPartyId", column = "contract_party_id"),
            @Result(property = "freightPayer", column = "freight_payer"),
            @Result(property = "freightPayerId", column = "freight_payer_id"),
            @Result(property = "moveType", column = "MOVE_TYPE"),
            @Result(property = "shipmentType", column = "SERVICE_TYPE"),
            @Result(property = "mainVessel", column = "MAIN_TRANSPORT_NAME"),
            @Result(property = "mainVoyage", column = "MAIN_CONVEYANCE_NUMBER"),
            @Result(property = "mainIMO", column = "TRANSPORT_CODE"),
            @Result(property = "PlaceOfCarrierReceiptPLOR", column = "MAIN_PLOR_GEO"),
            @Result(property = "mainPortOfLoad", column = "MAIN_POL_GEO"),
            @Result(property = "mainPortOfDischarge", column = "MAIN_POD_GEO"),
            @Result(property = "placeOfCarrierDeliveryPLOD", column = "MAIN_PLOD_GEO"),
            @Result(property = "totalContainerCount", column = "TOTAL_CONTAINER_COUNT"),
            @Result(property = "siName", column = "SI_NAME"),
            @Result(property = "channel", column = "CHANNEL"),
            @Result(property = "timeSentOutToCarrier",column = "OUTBOUND_DATE")
    })

    List<SISummary> getIWHSISummary(@Param("originalSiIdList") List<String> revisionIdList);


    @SelectProvider(type = SIDetailIIWHSQLBuilder.class,method = "buildQueryToGetIWHSiDashBoard")
    @Results(id = "shipmentInfoResultMap", value = {
            @Result(property = "carrierCompanyName", column = "CARRIER_COMPANY_NAME"),
            @Result(property = "originalSiId", column = "TRANSACTION_COUNT"),
            @Result(property = "acceptedAskStatus", column = "ACCEPTED"),
            @Result(property = "pendingAckStatus", column = "PENDING"),
            @Result(property = "rejectedAckStatus", column = "REJECTED"),
            @Result(property = "completedCycle", column = "COMPLETEDCYCLE"),
            @Result(property = "sentByInttraToCarrierCount", column = "SENT_BY_INTTRA_CARRIER_COUNT"),
            @Result(property = "inttraToCarrier", column = "INTTRA_TO_CARRIER_MINUTES"),
            @Result(property = "carrierToAccepted", column = "CARRIERTOACKACCEPTED_MINUTES"),
            @Result(property = "inttraToAccepted", column = "INTTRATOACKACCEPTED_MINUTES")
    })
    List<SIDashBoard> getIWHSIDashBoard(@Param("originalSiIdList") List<String> revisionIdList);

    @SelectProvider(type = SIDetailIIWHSQLBuilder.class,method = "buildQueryToGetIWHSiDashBoardForCarrier")
    @Results(id = "shipmentInfoResultMapCarrier", value = {
            @Result(property = "requesterCompanyName", column = "REQUESTOR_COMPANY_NAME"),
            @Result(property = "originalSiId", column = "TRANSACTION_COUNT"),
            @Result(property = "acceptedAskStatus", column = "ACCEPTED"),
            @Result(property = "pendingAckStatus", column = "PENDING"),
            @Result(property = "rejectedAckStatus", column = "REJECTED"),
            @Result(property = "completedCycle", column = "COMPLETEDCYCLE"),
            @Result(property = "sentByInttraToCarrierCount", column = "SENT_BY_INTTRA_CARRIER_COUNT"),
            @Result(property = "inttraToCarrier", column = "INTTRA_TO_CARRIER_MINUTES"),
            @Result(property = "carrierToAccepted", column = "CARRIERTOACKACCEPTED_MINUTES"),
            @Result(property = "inttraToAccepted", column = "INTTRATOACKACCEPTED_MINUTES")
    })
    List<CarrierSIDashBoard> getIWHSIDashBoardForCarrierr(@Param("originalSiIdList") List<String> revisionIdList);

}