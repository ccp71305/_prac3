package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.redshift;

import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface SIMapper {
    @SelectProvider(type = SISqlBuilder.class ,method = "buildFiltredSqlQuery")
    List<String> getSiFilteredIdList(RequestParameters requestParameters);

    @SelectProvider(type = SISqlBuilder.class, method = "buildQueryToGetSiDetails")
    @Results(id = "siDetails",value = {
            @Result(property = "siId", column = "original_si_id"),//           like inttra reference Number.
            @Result(property = "firstRevesionDate", column = "first_revision_date"),//            start date
            @Result(property = "revisionDate", column = "revision_date"),
            @Result(property = "documentStatus", column = "si_status"),
            @Result(property = "ackStatus", column = "si_ack_status"),
            @Result(property = "ackDate", column = "si_ack_datetime"),
            @Result(property = "shipmentId", column = "shipment_id"),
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
            @Result(property = "carrierName", column = "carrier_name"),
            @Result(property = "carrierId", column = "carrier_id"),
            @Result(property = "requester", column = "requester"),
            @Result(property = "requesterId", column = "requester_id"),
            @Result(property = "shipper", column = "shipper"),
            @Result(property = "shipperId", column = "shipper_id"),
            @Result(property = "forwarder", column = "forwarder"),
            @Result(property = "forwarderId", column = "forwarder_id"),
            @Result(property = "consignee", column = "consignee"),
            @Result(property = "consigneeId", column = "consignee_id"),
            @Result(property = "notifyParty", column = "notify_party"),
            @Result(property = "notifyPartyId", column = "notify_party_id"),
            @Result(property = "additionalNotifyParty", column = "additional_notify_party"),
            @Result(property = "additionalNotifyPartyId", column = "additional_notify_party_id"),
            @Result(property = "additionalNotifyParty2", column = "additional_notify_party2"),
            @Result(property = "additionalNotifyParty2Id", column = "additional_notify_party2_id"),
            @Result(property = "contractParty", column = "contract_party"),
            @Result(property = "contractPartyId", column = "contract_party_id"),
            @Result(property = "freightPayer", column = "freight_payer"),
            @Result(property = "freightPayerId", column = "freight_payer_id"),
            @Result(property = "moveType", column = "move_type"),
            @Result(property = "shipmentType", column = "shipment_type"),
            @Result(property = "mainVessel", column = "main_vessel_name"),
            @Result(property = "mainVoyage", column = "main_conveyance_number"),
            @Result(property = "mainIMO", column = "main_vessel_imo"),
            @Result(property = "PlaceOfCarrierReceiptPLOR", column = "place_of_carrier_receipt"),
            @Result(property = "mainPortOfLoad", column = "main_port_of_load"),
            @Result(property = "mainPortOfDischarge", column = "main_port_of_discharge"),
            @Result(property = "placeOfCarrierDeliveryPLOD", column = "place_of_carrier_delivery"),
            @Result(property = "containerNumber", column = "container_number"),
            @Result(property = "containerTypeCode", column = "container_profile_code"),
            @Result(property = "containerTypeDescription", column = "container_type"),
            @Result(property = "packageLevel", column = "package_level_type"),
            @Result(property = "marksAndNumbers", column = "marks_and_numbers"),
            @Result(property = "packageCount", column = "package_count"),
            @Result(property = "packageType", column = "package_type_description"),
            @Result(property = "cargoDescription", column = "cargo_description"),
            @Result(property = "hsCode", column = "hs_code"),
            @Result(property = "ncmCode", column = "ncm_code"),
            @Result(property = "scheduleBCode", column = "schedule_b"),
            @Result(property = "dangerousGoodsNumber", column = "hazmat_undg_number"),
            @Result(property = "refferComments",column = "reefer_comments"),
            @Result(property = "temperature",column = "transport_temp"),
            @Result(property = "weight", column = "weight"),
            @Result(property = "siName",column = "si_name"),
            @Result(property = "channel",column = "channel"),
            @Result(property = "timeSentOutToCarrier",column = "out_gentran_date_time")
    })
    List<SIDetail> getSiDetails(@Param("originalSiIdList") List<String> idList);


    @SelectProvider(type =SISqlBuilder.class, method = "buildQueryToGetSiSummary")
    @Results(id = "siSummary",value = {
            @Result(property = "siId", column = "original_si_id"),
            @Result(property = "firstRevesionDate", column = "first_revision_date"),
            @Result(property = "revisionDate", column = "revision_date"),
            @Result(property = "documentStatus", column = "si_status"),
            @Result(property = "ackStatus", column = "si_ack_status"),
            @Result(property = "ackDate", column = "si_ack_datetime"),
            @Result(property = "shipmentId", column = "shipment_id"),
            @Result(property = "carrierBookingNumber", column = "carrier_booking_reference"),
            @Result(property = "billOfLadingNumber", column = "bill_of_lading_reference"),
            @Result(property = "carrierName", column = "carrier_name"),
            @Result(property = "carrierId", column = "carrier_id"),
            @Result(property = "requester", column = "requester"),
            @Result(property = "requesterId", column = "requester_id"),
            @Result(property = "shipper", column = "shipper"),
            @Result(property = "shipperId", column = "shipper_id"),
            @Result(property = "forwarder", column = "forwarder"),
            @Result(property = "forwarderId", column = "forwarder_id"),
            @Result(property = "consignee", column = "consignee"),
            @Result(property = "consigneeId", column = "consignee_id"),
            @Result(property = "notifyParty", column = "notify_party"),
            @Result(property = "notifyPartyId", column = "notify_party_id"),
            @Result(property = "additionalNotifyParty", column = "additional_notify_party"),
            @Result(property = "additionalNotifyPartyId", column = "additional_notify_party_id"),
            @Result(property = "additionalNotifyParty2", column = "additional_notify_party2"),
            @Result(property = "additionalNotifyParty2Id", column = "additional_notify_party2_id"),
            @Result(property = "contractParty", column = "contract_party"),
            @Result(property = "contractPartyId", column = "contract_party_id"),
            @Result(property = "freightPayer", column = "freight_payer"),
            @Result(property = "freightPayerId", column = "freight_payer_id"),
            @Result(property = "moveType", column = "move_type"),
            @Result(property = "shipmentType", column = "shipment_type"),
            @Result(property = "mainVessel", column = "main_vessel_name"),
            @Result(property = "mainVoyage", column = "main_conveyance_number"),
            @Result(property = "mainIMO", column = "main_vessel_imo"),
            @Result(property = "PlaceOfCarrierReceiptPLOR", column = "place_of_carrier_receipt"),
            @Result(property = "mainPortOfLoad", column = "main_port_of_load"),
            @Result(property = "mainPortOfDischarge", column = "main_port_of_discharge"),
            @Result(property = "placeOfCarrierDeliveryPLOD", column = "place_of_carrier_delivery"),
            @Result(property = "totalContainerCount",column = "container_count"),
            @Result(property = "siName",column = "si_name"),
            @Result(property = "channel",column = "channel"),
            @Result(property = "timeSentOutToCarrier",column = "out_gentran_date_time")
    })

    List<SISummary> getSiSummary(@Param("originalSiIdList") List<String> idList);

    <T> Object getSiFilteredIdList(T any, List<T> ts);
}
