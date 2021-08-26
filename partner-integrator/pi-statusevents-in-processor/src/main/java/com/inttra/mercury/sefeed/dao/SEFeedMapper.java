package com.inttra.mercury.sefeed.dao;

import com.inttra.mercury.sefeed.util.CCarriageVO;
import com.inttra.mercury.sefeed.util.CEventDateVO;
import com.inttra.mercury.sefeed.util.CEventReferenceVO;
import com.inttra.mercury.sefeed.util.CLocationDetailsVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

public interface SEFeedMapper {

    @Select({" select tx_set_hdr_number transactionId, bk2_match_ind, si_match_ind, bl_match_ind, " +
            " four_f_match_ind, carrier, carrier_ref carrierReferenceNum, IKVF.PKG_GET_SE_DETAILS.fun_getcompanyinfo(#{transactionId}, carrier, TRIM (carrier_code_age), 1000 ) carrierId " +
            " from inttra.iftsta_in_header hea " +
            " WHERE hea.tx_set_hdr_number = #{transactionId} "})
    StatusEventHeaderInfo getStatusEventHeaderInfo(@Param("transactionId") String transactionId);

    @Select({"SELECT DISTINCT bk.inttra_reference " +
            " AS bk_inttra_reference_number " +
            " FROM inttra.iftsta_in_header hea, " +
            " inttra.se_shipment_event sh_e, " +
            " inttra.se_shipment_product_event_link sh_e_p_l, " +
            " inttra.se_shipment_product_link sh_p_l, " +
            " inttra.bk_version bkv, " +
            " inttra.bk bk " +
            " WHERE hea.tx_set_hdr_number = #{transactionId} " +
            " AND hea.bk2_match_ind = 1 " +
            " AND sh_e.event_record_id = hea.tx_set_hdr_number " +
            " AND sh_e.shipment_event_id = sh_e_p_l.shipment_event_id " +
            " AND sh_e_p_l.shipment_product_link_id = sh_p_l.shipment_product_link_id " +
            " AND bkv.version_id = sh_p_l.record_id " +
            " AND bkv.booking_id = bk.booking_id " +
            " AND sh_p_l.service_id = 20"})
    List<String> getBKMatchData(@Param("transactionId") String transactionId);

    @Select({"SELECT DISTINCT sh_p_l.overall_record_id " +
            " AS si_inttra_reference_number " +
            " FROM inttra.iftsta_in_header hea, " +
            " inttra.se_shipment_event sh_e, " +
            " inttra.se_shipment_product_event_link sh_e_p_l, " +
            " inttra.se_shipment_product_link sh_p_l " +
            " WHERE hea.tx_set_hdr_number =  #{transactionId}  " +
            " AND hea.si_match_ind = 1 " +
            " AND sh_e.event_record_id = hea.tx_set_hdr_number " +
            " AND sh_e.shipment_event_id = sh_e_p_l.shipment_event_id " +
            " AND sh_e_p_l.shipment_product_link_id = " +
            " sh_p_l.shipment_product_link_id " +
            " AND sh_p_l.service_id = 2"})
    List<String> getSIMatchData(@Param("transactionId") String transactionId);

    @Select({"SELECT DISTINCT bak.access_key_code txt " +
            " FROM inttra.bk_access_key bak, " +
            " inttra.bk bk, " +
            " inttra.se_shipment_product_link sspl, " +
            " inttra.se_shipment_product_event_link sspel, " +
            " inttra.se_shipment_event sse, " +
            " inttra.iftsta_in_header ifh " +
            " WHERE ifh.tx_set_hdr_number = #{transactionId} " +
            " AND sse.event_record_id = ifh.tx_set_hdr_number " +
            " AND sse.shipment_event_id = " +
            " sspel.shipment_event_id " +
            " AND sspel.shipment_product_link_id = " +
            " sspl.shipment_product_link_id " +
            " AND sspl.service_id = 20 " +
            " AND sspl.overall_record_id = bk.booking_id " +
            " AND bk.access_key_id = bak.access_key_id"})
    public List<String> getBKPartiesWithAccess(String transactionId);

    @Select({"SELECT DISTINCT company_id AS company_id " +
            " FROM si2.si_access_key_detail sakd, " +
            " si2.si si, " +
            " inttra.se_shipment_product_link sspl, " +
            " inttra.se_shipment_product_event_link sspel, " +
            " inttra.se_shipment_event sse, " +
            " inttra.iftsta_in_header ifh " +
            " WHERE ifh.tx_set_hdr_number = #{transactionId} " +
            " AND sse.event_record_id = ifh.tx_set_hdr_number " +
            " AND sse.shipment_event_id = sspel.shipment_event_id " +
            " AND sspel.shipment_product_link_id = " +
            " sspl.shipment_product_link_id " +
            " AND sspl.service_id = 2 " +
            " AND sspl.overall_record_id = si.original_si_id " +
            " AND si.access_key_id = sakd.access_key_id "})
    public Set<String> getSIPartiesWithAccess(String transactionId);

    @Select({"SELECT DISTINCT sp.company_id AS company_id " +
            " FROM inttra.se_shipment_party sp, " +
            " inttra.se_shipment_party_link spl, " +
            " inttra.se_shipment_event sse " +
            " WHERE sse.event_record_id = #{transactionId} " +
            " AND sse.shipment_event_id = spl.shipment_event_id " +
            " AND spl.shipment_party_type_id = 41 " +
            " AND spl.shipment_party_id = sp.shipment_party_id " +
            " AND sp.company_id IS NOT NULL "})
    public Set<String> getFFPartiesWithAccess(String transactionId);

    @Select({"SELECT " +
            " IKVF.PKG_GET_SE_DETAILS.fun_getcompanyinfo(#{transactionId}, carrier, TRIM (carrier_code_age), 1000 ) " +
            " FROM inttra.iftsta_in_header " +
            " WHERE tx_set_hdr_number =  #{transactionId} "})
    public Set<String> getCarrierForAccess(String transactionId);

    @Select({"SELECT DECODE (a.transport_qualifier, " +
            " 20, 'MainCarriage', " +
            " a.transport_qualifier " +
            " ) AS transportstage, " +
            " a.carrier_id AS carrierscac, " +
            " a.transport_mode AS transportmode, " +
            " a.means_of_transport AS vesselname, " +
            " a.transport_id AS lloydscode, " +
            " a.transport_nation AS vesselflagcountrycodetype, " +
            " a.transport_nation AS vesselflagcountrycodevalue, " +
            " a.conveyance_reference_number AS conveyancenumber " +
            " FROM inttra.iftsta_in_status_trans a " +
            " WHERE a.tx_set_hdr_number = #{transactionId} "})
    @Results(id = "CarriageResult", value = {
            @Result(column = "carrierscac", property = "carrierSCAC"),
            @Result(column = "conveyancenumber", property = "conveyanceNumber"),
            @Result(column = "transportmode", property = "carriageMode"),
            @Result(column = "transportstage", property = "transportStage"),
            @Result(column = "vesselflagcountrycodetype", property = "vesselFlagCountryCodeType"),
            @Result(column = "vesselflagcountrycodevalue", property = "vesselFlagCountryCodeValue"),
            @Result(column = "lloydscode", property = "lloydsCode"),
            @Result(column = "vesselname", property = "vesselName")
    })
    CCarriageVO getCarriage(@Param("transactionId") String transactionId);


    @Select({"SELECT DECODE (b.location_qualifier, " +
            " 7, 'PlaceOfDelivery', " +
            " 9, 'PortOfLoad', " +
            " 11, 'PortOfDischarge', " +
            " 13, 'TransshipmentLocation', " +
            " 88, 'PlaceOfReceipt', " +
            " b.location_qualifier " +
            " ) AS locationtype, " +
            " IKVF.PKG_GET_SE_DETAILS.fun_getlocidentifiervalue(b.location_identification, b.location_res_agen, b.location_place ) AS locationidentifiervalue, " +
            " b.location_place AS city, " +
            " IKVF.PKG_GET_SE_DETAILS.fun_getlocsysliteral(IKVF.PKG_GET_SE_DETAILS.fun_getlocidentifiervalue (b.location_identification, b.location_res_agen, b.location_place )) AS locationsysliteral, " +
            " '' AS country, " +
            " DECODE (c.DATE_FORMAT, " +
            " 203, 'CCYYMMDDHHMM', " +
            " 102, 'CCYYMMDD', " +
            " c.DATE_FORMAT " +
            " ) AS format, " +
            " DECODE (c.date_qualifier, " +
            " 132, 'EstimatedArrivalDate', " +
            " 133, 'EstimatedDeparturelDate', " +
            // 139 is estimated
            // Place of Delivery(7) and Port of Discharge(11) => Estimated Arrival Date
            // ELSE  Estimated Departure Date
            " 139, DECODE(b.location_qualifier, 7, 'EstimatedArrivalDate', 11, 'EstimatedArrivalDate',  'EstimatedDeparturelDate') , " +
            // 140 is actual
            // Place of Receipt(88) and Port of Load(9) and Transshipment ports(13) => Actual Departure Date
            // ELSE Actual Arrival Date
            " 140, DECODE(b.location_qualifier, 9, 'ActualDepartureDate', 88, 'ActualDepartureDate', 13, 'ActualDepartureDate',  'ActualArrivalDate') , " +
            " 178, 'ActualArrivalDate', " +
            " 186, 'ActualDepartureDate', " +
            " c.date_qualifier " +
            " ) AS datetype, " +
            " c.date_and_time AS datevalue " +
            " FROM inttra.iftsta_in_status_transloc b, " +
            " inttra.iftsta_in_status_transloc_date c " +
            " WHERE b.tx_set_hdr_number =  #{transactionId}  " +
            " AND b.tx_set_hdr_number = c.tx_set_hdr_number(+) " +
            " AND b.consign_item_number = c.consign_item_number(+) " +
            " AND b.consign_status_item_number = c.consign_status_item_number(+) " +
            " AND b.status_trans_item_number = c.status_trans_item_number(+) " +
            " AND b.status_transloc_item_number = c.status_transloc_item_number(+) "})
    @Results(id = "LocationResult", value = {
            @Result(column = "locationtype", property = "locationType"),
            @Result(column = "locationidentifiervalue", property = "locationIdentifierValue"),
            @Result(column = "city", property = "city"),
            @Result(column = "locationsysliteral", property = "locationSystemLiteral"),
            @Result(column = "country", property = "country"),
            @Result(column = "format", property = "locationDate.locationDateFormat"),
            @Result(column = "datetype", property = "locationDate.locationDateType"),
            @Result(column = "datevalue", property = "locationDate.locationDateValue")
    })
    List<CLocationDetailsVO> getLocations(@Param("transactionId") String transactionId);


    @Select({"SELECT DECODE (e.DATE_FORMAT, 203, 'CCYYMMDDHHMM', 102, 'CCYYMMDD', e.DATE_FORMAT ) AS format, " +
            " DECODE (e.date_qualifier, 334, 'EventDate', e.date_qualifier ) AS datetype, " +
            " e.date_and_time AS datevalue FROM inttra.iftsta_in_status_date e " +
            " WHERE e.tx_set_hdr_number = #{transactionId} " +
            " UNION " +
            " SELECT 'CCYYMMDDHHMM' AS format ,'MessageDate'  AS datetype, " +
            " to_char(message_datetime ,'YYYYMMDDHH24MI') AS datevalue " +
            " FROM  inttra.iftsta_in_header " +
            " WHERE tx_set_hdr_number = #{transactionId}"})
    @Results(id = "EventDateDetailsResult", value = {
            @Result(column = "format", property = "eventDateFormat"),
            @Result(column = "datetype", property = "eventDateType"),
            @Result(column = "datevalue", property = "eventDateValue")})
    List<CEventDateVO> getEventDateDetails(@Param("transactionId") String transactionId);

    @Select({"SELECT " +
            " DECODE (f.reference_qualifier, 'BN', 'BookingNumber', 'BM', 'BillOfLadingNumber', f.reference_qualifier ) AS referencetype, " +
            " f.reference_number AS referencevalue FROM inttra.iftsta_in_status_ref f " +
            " WHERE f.tx_set_hdr_number = #{transactionId} AND ROWNUM < 11 "})
    @Results(id = "EventReferenceDetailsResult", value = {
            @Result(column = "referencetype", property = "eventReferenceType"),
            @Result(column = "referencevalue", property = "eventReferenceValue")})
    public List<CEventReferenceVO> getEventReferenceDetails(@Param("transactionId") String transactionId);

    @Select({"SELECT j.status_code AS eventcodevalue, nvl(i.description,'Unrecognized EDI Event') as description " +
            " FROM inttra.ts_transportation_event i, " +
            " inttra.iftsta_in_consign_status j " +
            " WHERE j.tx_set_hdr_number = #{transactionId} " +
            " AND j.status_code = i.event_code (+)"})
    @Results(id = "EventCodeDetailsResult", value = {
            @Result(column = "eventcodevalue", property = "eventCodeValue"),
            @Result(column = "description", property = "eventDescription")})
    public EventCode getEventCodeDetails(@Param("transactionId") String transactionId);


    @Select({"SELECT IKVF.PKG_GET_SE_DETAILS.fun_getcompanyinfo (#{transactionId}, carrier, TRIM (carrier_code_age), 1000 ) company_id, " +
            " IKVF.PKG_GET_SE_DETAILS.fun_getcompanyname (#{transactionId}, carrier, TRIM (carrier_code_age), 1000 ) company_name " +
            " FROM inttra.iftsta_in_header " +
            " WHERE tx_set_hdr_number = #{transactionId} "})
    @Results(id = "ReportingEntityResult", value = {
            @Result(column = "company_id", property = "carrierId"),
            @Result(column = "company_name", property = "carrierName")})
    public ReportingEntity getReportingEntity(@Param("transactionId") String transactionId);


    @Select({"SELECT g.equipment_id AS equipmentidentifier, " +
            " DECODE (g.equipment_fe_indicator, 'L', 'True', 'E', 'False', g.equipment_fe_indicator ) AS fullindicator, " +
            " g.equipment_type_id AS codevalue, " +
            " h.ui_description AS description " +
            " FROM inttra.iftsta_in_status_equip g, inttra.bk_container_type h " +
            " WHERE g.tx_set_hdr_number = #{transactionId} " +
            " AND g.equipment_type_id = h.container_type_code (+) "})
    @Results(id = "EquipmentDetailsAndFullIndicatorResult", value = {
            @Result(column = "codevalue", property = "equipmentSizeCodeValue"),
            @Result(column = "equipmentSizeDescription", property = "equipmentSizeDescription"),
            @Result(column = "fullindicator", property = "fullIndicator"),
            @Result(column = "equipmentIdentifier", property = "equipmentIdentifier")})
    public EquipmentDetails getEquipmentDetailsAndFullIndicator(@Param("transactionId") String transactionId);


    @Select({"SELECT DECODE (d.location_qualifier, 175, 'ContainerEventLocation', d.location_qualifier ) AS locationtype, " +
            " IKVF.PKG_GET_SE_DETAILS.fun_getlocidentifiervalue (d.location_id, d.location_res_agen, d.location_place ) AS locationidentifiervalue, " +
            " d.location_place AS locationname, " +
            " IKVF.PKG_GET_SE_DETAILS.fun_getlocsysliteral (IKVF.PKG_GET_SE_DETAILS.fun_getlocidentifiervalue (d.location_id, d.location_res_agen, d.location_place ) ) AS locationsysliteral " +
            " FROM inttra.iftsta_in_status_loc d " +
            " WHERE d.tx_set_hdr_number = #{transactionId} "})
    @Results(id = "getEventLocationDetailsResult", value = {
            @Result(column = "locationtype", property = "eventLocationType"),
            @Result(column = "locationidentifiervalue", property = "eventLocationIdentifierValue"),
            @Result(column = "locationname", property = "eventLocationName"),
            @Result(column = "locationsysliteral", property = "eventLocationLiteral")})
    public EventLocationDetails getEventLocationDetails(@Param("transactionId") String transactionId);
}
