package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.oracle;

import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.utils.OracleSqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Deprecated
public class BookingDetailLegacySqlBuilder {

    private static final String PARTNER_WHERE_CLAUSE_FORMAT = " %s IN " +
            "(SELECT bcd.SECURITY_KEY FROM IWH.BOOKING_SECURITY_DETAIL bcd WHERE bcd.company_id IN (%s) )";

    private static final String VERSION_ID_REPLACE_FORMAT = "$REVISION_ID_LIST";

    public String buildBookingDetailQuery(RequestParameters requestParameters) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }

        return new SQL() {{
            // Add select
            SELECT("bcr.LAST_REVISION_ID ").FROM("IWH.BOOKING_CURRENT bcr")
            .INNER_JOIN("IWH.BOOKING b ON bcr.LAST_REVISION_ID = b.REVISION_ID ")
                    .INNER_JOIN("IWH.BOOKING_CONTAINER bc ON bcr.LAST_REVISION_ID = bc.REVISION_ID");

            // add Ocean Start Or Ocean End Where clause
            String bookingDateTypeColumnName = getBookingDateTypeColumnName(requestParameters.getString(Parameter.BOOKING_DATE_TYPE));
            DateRange startToEndRange = requestParameters.getDateRange(DateRangeName.StartToEnd);
            if(startToEndRange == null || !startToEndRange.hasBoth()) {
                throw new IllegalArgumentException("Missing Start - to - end date values");
            }
            WHERE(OracleSqlUtils.buildDateClause(bookingDateTypeColumnName, startToEndRange));

            // add booking creation date where clause
            DateRange bookingCreationDateRange = requestParameters.getDateRange(DateRangeName.BookingCreation);
            if(bookingCreationDateRange == null || !bookingCreationDateRange.hasBoth()) {
                throw new IllegalArgumentException("Missing BookingCreation date values");
            }
            WHERE(OracleSqlUtils.buildDateClause("bcr.partition_date", bookingCreationDateRange));

            // add CarrierID
            List<Long> carrierIdList = requestParameters.getLongCollection(Parameter.CARRIER_ID);
            if(carrierIdList != null && !carrierIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause("b.CARRIER_COMPANY_ID", carrierIdList));
            }

            // add requestorID
            List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
            if(requestorIdList != null && !requestorIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause("bcr.last_security_key", requestorIdList, PARTNER_WHERE_CLAUSE_FORMAT));
            }

            // add PartnerId
            List<Long> partnerIdList = requestParameters.getLongCollection(Parameter.PARTNER_ID);
            if(partnerIdList != null && !partnerIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause("bcr.last_security_key", partnerIdList, PARTNER_WHERE_CLAUSE_FORMAT));
            }

            // Location filter
            for (String locationFieldName : Arrays.asList(Parameter.PLACE_OF_RECEIPT_ID,
                                                          Parameter.PORT_OF_LOAD_ID,
                                                          Parameter.PORT_OF_DISCHARGE_ID,
                                                          Parameter.PLACE_OF_DELIVERY_ID)) {
                String locationClause = getLocationClause(locationFieldName, requestParameters);
                if(!Strings.isNullOrEmpty(locationClause)) {
                    WHERE(locationClause);
                }
            }
        }}.toString();
    }

    private String getLocationClause(String locationFieldName, RequestParameters requestParameters) {
        List<Integer> locationIdList = requestParameters.getIntegerCollection(locationFieldName);
        if(locationIdList != null && !locationIdList.isEmpty()) {
            return SqlUtils.buildClause(getLocationField(locationFieldName), locationIdList);
        }
        return null;
    }


    private String getBookingDateTypeColumnName(String value) {
        switch (value.toUpperCase()) {
            case "<OCEAN_START_DATE>":
                return "bcr.last_main_pol_etd";

            case "<OCEAN_END_DATE>":
                return "bcr.last_main_pod_eta";

            default:
                throw new IllegalArgumentException(String.format("%s datetype is not supported", value));
        }
    }

    private String getLocationField(String locationParam)
    {
        switch (locationParam)
        {
            case Parameter.PLACE_OF_DELIVERY_ID: return "b.plod_geo.geography_area_id";
            case Parameter.PLACE_OF_RECEIPT_ID:  return "b.plor_geo.geography_area_id";
            case Parameter.PORT_OF_LOAD_ID:      return "bcr.last_main_pol_geo.geography_area_id";
            case Parameter.PORT_OF_DISCHARGE_ID: return "bcr.last_main_pod_geo.geography_area_id";
            default:
                throw new IllegalArgumentException("Not supported Location name");
        }
    }

    public String getBk2GetBookingDetails(@Param("revisionIdList") List<Long> lastVersionIds) {
        if(lastVersionIds == null || lastVersionIds.isEmpty()) {
            throw new IllegalArgumentException("versionId list cannot be empty");
        }
        String joinStr = String.join(", ", lastVersionIds.stream().map(val -> String.valueOf(val)).collect(Collectors.toList()));
        return (BK2_BOOKING_DETAIL_SQL).replace(VERSION_ID_REPLACE_FORMAT, joinStr);
    }


    private static final String BK2_BOOKING_DETAIL_SQL = "WITH bcr AS\n" +
            "         (\n" +
            "             SELECT * FROM IWH.BOOKING_CURRENT bc WHERE bc.LAST_REVISION_ID IN\n" +
            "                ($REVISION_ID_LIST)\n" +
            "         ), b_parties AS\n" +
            "         (\n" +
            "             SELECT DISTINCT bcr.ORIGINAL_BOOKING_ID, BC2.COMPANY_TYPE , BC2.COMPANY_NAME , BC2.ES_COMPANY_ID ,\n" +
            "                             row_number() over (partition by BC2.COMPANY_TYPE order by BC2.PARTITION_DATE desc) as row_num\n" +
            "             FROM IWH.BOOKING_COMPANY BC2\n" +
            "                      INNER JOIN IWH.BOOKING B ON BC2.REVISION_ID = B.REVISION_ID\n" +
            "                      INNER JOIN bcr ON bcr.ORIGINAL_BOOKING_ID = b.ORIGINAL_BOOKING_ID\n" +
            "         ), b_transportation AS\n" +
            "         (\n" +
            "             SELECT bcr.ORIGINAL_BOOKING_ID, TRANSPORTATION_TYPE, ORIGIN_GEO, ORIGIN_ETD, DESTINATION_GEO, DESTINATION_ETA,\n" +
            "                    row_number() over (partition by bcr.ORIGINAL_BOOKING_ID order by TRANSPORTATION_ID ASC) as row_numASC\n" +
            "             FROM IWH.BOOKING_TRANSPORTATION bt INNER JOIN IWH.BOOKING B ON bt.REVISION_ID = B.REVISION_ID\n" +
            "                                                INNER JOIN bcr ON bcr.ORIGINAL_BOOKING_ID = b.ORIGINAL_BOOKING_ID\n" +
            "             WHERE bt.TRANSPORTATION_TYPE = 'Main Carriage'\n" +
            "\n" +
            "         ), b_PLOR AS\n" +
            "         (\n" +
            "             SELECT bcr.ORIGINAL_BOOKING_ID,\n" +
            "                    bcr.LAST_STATUS,\n" +
            "                    CASE bcr.LAST_STATUS\n" +
            "                        WHEN 'Requested' THEN b.PLOR_GEO\n" +
            "                        WHEN 'Amended' THEN b.PLOR_GEO\n" +
            "                        WHEN 'Pending' THEN b_transportation.ORIGIN_GEO\n" +
            "                        WHEN 'Confirmed' THEN b_transportation.ORIGIN_GEO\n" +
            "                        ELSE (SELECT lb.PLOR_GEO FROM IWH.BOOKING lb WHERE lb.ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID AND lb.STATUS = 'Requested' AND ROWNUM =1)\n" +
            "                        END PLOR,\n" +
            "                    CASE bcr.LAST_STATUS\n" +
            "                        WHEN 'Requested' THEN b.PLOR_ETD\n" +
            "                        WHEN 'Amended' THEN b.PLOR_ETD\n" +
            "                        WHEN 'Pending' THEN b_transportation.ORIGIN_ETD\n" +
            "                        WHEN 'Confirmed' THEN b_transportation.ORIGIN_ETD\n" +
            "                        ELSE (SELECT lb.PLOR_ETD FROM IWH.BOOKING lb WHERE lb.ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID AND lb.STATUS = 'Requested' AND ROWNUM =1)\n" +
            "                        END PLOR_ETD\n" +
            "             FROM IWH.BOOKING B INNER JOIN bcr ON bcr.LAST_REVISION_ID = b.REVISION_ID\n" +
            "                                LEFT OUTER JOIN b_transportation ON bcr.ORIGINAL_BOOKING_ID = b_transportation.ORIGINAL_BOOKING_ID AND  b_transportation.row_numASC = 1\n" +
            "         ), b_confirmationDates AS\n" +
            "         (\n" +
            "             SELECT bcr.ORIGINAL_BOOKING_ID, b2.REVISION_DATE,\n" +
            "                    row_number() over (partition by bcr.ORIGINAL_BOOKING_ID order by b2.REVISION_ID ASC) as row_numASC,\n" +
            "                     row_number() over (partition by bcr.ORIGINAL_BOOKING_ID order by b2.REVISION_ID DESC) as row_numDESC\n" +
            "             FROM IWH.BOOKING b2 INNER JOIN bcr ON bcr.ORIGINAL_BOOKING_ID = b2.ORIGINAL_BOOKING_ID\n" +
            "             WHERE b2.STATUS = 'Confirmed'\n" +
            "         )\n" +
            "    SELECT\n" +
            "    bcr.ORIGINAL_BOOKING_ID ,\n" +
            "    bcr.LAST_REVISION_ID,\n" +
            "    bcr.TOTAL_REVISIONS,\n" +
            "    bcr.LAST_STATUS,\n" +
            "    b.CARRIER_COMPANY_ID,\n" +
            "    b.CARRIER_COMPANY_NAME,\n" +
            "    b.CARRIER_REFERENCE,\n" +
            "    b.BL_REFERENCE_LIST,\n" +
            "    b.MOVE_TYPE,\n" +
            "    CONCAT(CONCAT(CONCAT(b_PLOR.PLOR.city_name , ' (' ), b_PLOR.PLOR.city_un_code) , ') ') PLOR_Location,\n" +
            "    b_PLOR.PLOR_ETD,\n" +
            "    CONCAT(CONCAT(CONCAT(b.MAIN_POL_GEO.city_name , ' (' ), b.MAIN_POL_GEO.city_un_code) , ') ') POL_Location,\n" +
            "    b.MAIN_POL_ETD,\n" +
            "    CONCAT(CONCAT(CONCAT(b.MAIN_POD_GEO.city_name , ' (' ), b.MAIN_POD_GEO.city_un_code) , ') ') POD_Location,\n" +
            "    b.MAIN_POD_ETA,\n" +
            "    CONCAT(CONCAT(CONCAT(b.PLOD_GEO.city_name , ' (' ), b.PLOD_GEO.city_un_code) , ') ') PLOD_Location,\n" +
            "    b.PLOD_ETA,\n" +
            "    bc.CONTAINER_PROFILE_CODE,\n" +
            "    bct.UI_DESCRIPTION ContainerType,\n" +
            "    bcl.CONTAINER_NUMBER ,\n" +
            "    ce.TRANSPORT_NAME LAST_EVENT_VESSEL,\n" +
            "    ce.CONVEYANCE_NUMBER LAST_EVENT_VOYAGE,\n" +
            "    bcl.LAST_CONTAINER_EVENT_TYPE LAST_REPORTED_EVENT,\n" +
            "    bcl.LAST_CONTAINER_EVENT_DATE LAST_REPORTED_EVENT_DATE,\n" +
            "    CONCAT(CONCAT(CONCAT(ce.EVENT_GEOGRAPHY.city_name , ' (' ), ce.EVENT_GEOGRAPHY.city_un_code) , ') ') LAST_REPORTED_EVENT_LOCATION,\n" +
            "    bcr.FIRST_REVISION_DATE,\n" +
            "    (SELECT REVISION_DATE FROM b_confirmationDates WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID AND row_numASC = 1) FIRST_CONFIRMATION_DATE,\n" +
            "    (SELECT REVISION_DATE FROM b_confirmationDates WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID AND row_numDESC = 1) LAST_CONFIRMATION_DATE,\n" +
            "    b.REVISION_DATE ,\n" +
            "    bcr.BOOKING_NUMBER INTTRA_REF_NUMBER,\n" +
            "    b.FW_REFERENCE_LIST,\n" +
            "    b.PO_REFERENCE_LIST,\n" +
            "    b.CT_REFERENCE_LIST,\n" +
            "    (SELECT LISTAGG(VALUE, ',') WITHIN GROUP (ORDER BY REVISION_ID) FROM IWH.BOOKING_REFERENCE br2\n" +
            "            WHERE br2.REVISION_ID = b.REVISION_ID AND br2.REFERENCE_TYPE = 'Tariff Number') TARIFFNUMBER_LIST,\n" +
            "    b.CP_REFERENCE_LIST,\n" +
            "    b.CN_REFERENCE_LIST,\n" +
            "    b.BOOKER_COMPANY_NAME,\n" +
            "    b.BOOKER_COMPANY_ID,\n" +
            "    b.SHIPPER_COMPANY_NAME,\n" +
            "    b.SHIPPER_COMPANY_ID,\n" +
            "    b.CONSIGNEE_COMPANY_NAME,\n" +
            "    b.CONSIGNEE_COMPANY_ID,\n" +
            "    (SELECT ES_COMPANY_ID  FROM b_parties WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID\n" +
            "            AND COMPANY_TYPE = 'ContractParty' AND ES_COMPANY_ID IS NOT NULL\n" +
            "            AND ROW_NUM = 1) CONTRACT_COMPANY_ID,\n" +
            "    (SELECT COMPANY_NAME  FROM b_parties WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID\n" +
            "            AND COMPANY_TYPE = 'ContractParty' AND ES_COMPANY_ID IS NOT NULL\n" +
            "            AND ROW_NUM = 1) CONTRACT_COMPANY_NAME,\n" +
            "    b.NOTIFY_COMPANY_NAME MAIN_NOTIFY_PARTY_NAME,\n" +
            "    b.NOTIFY_COMPANY_ID MAIN_NOTIFY_PARTY_ID,\n" +
            "    b.NOTIFY2_COMPANY_NAME,\n" +
            "    b.NOTIFY2_COMPANY_ID,\n" +
            "    (SELECT ES_COMPANY_ID  FROM b_parties WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID\n" +
            "        AND COMPANY_TYPE = 'NotifyParty3' AND ES_COMPANY_ID IS NOT NULL\n" +
            "        AND ROW_NUM = 1) NOTIFY3_COMPANY_ID,\n" +
            "    (SELECT COMPANY_NAME  FROM b_parties WHERE ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID\n" +
            "        AND COMPANY_TYPE = 'NotifyParty3' AND ES_COMPANY_ID IS NOT NULL\n" +
            "        AND ROW_NUM = 1) NOTIFY3_COMPANY_NAME,\n" +
            "    b.FORWARDER_COMPANY_NAME,\n" +
            "    b.FORWARDER_COMPANY_ID,\n" +
            "    bcr.BOOKING_TYPE,\n" +
            "    bcr.TOTAL_CONTAINER_COUNT,\n" +
            "    (SELECT bli.cargo_description_init FROM iwh.booking_line_item bli\n" +
            "            WHERE bli.revision_id = bcr.LAST_REVISION_ID\n" +
            "            AND rownum = 1) cargo_description,\n" +
            "    b.REEFER_FLAG,\n" +
            "    b.HAZMAT_FLAG,\n" +
            "    b.SH_REFERENCE_LIST,\n" +
            "    bcr.SHIPMENT_ID\n" +
            "    FROM\n" +
            "    IWH.BOOKING b INNER JOIN bcr ON bcr.LAST_REVISION_ID = b.REVISION_ID\n" +
            "    INNER JOIN IWH.BOOKING_CONTAINER bc ON bcr.LAST_REVISION_ID = bc.REVISION_ID\n" +
            "    INNER JOIN INTTRA.BK_CONTAINER_TYPE bct ON bc.CONTAINER_PROFILE_CODE = bct.CONTAINER_TYPE_CODE\n" +
            "    LEFT OUTER JOIN IWH.BOOKING_CONTAINER_LINK bcl ON bcr.ORIGINAL_BOOKING_ID = bcl.ORIGINAL_BOOKING_ID\n" +
            "    LEFT OUTER JOIN IWH.CONTAINER_EVENT ce ON bcl.LAST_CONTAINER_EVENT_ID = ce.CONTAINER_EVENT_ID\n" +
            "    LEFT OUTER JOIN b_PLOR ON b_PLOR.ORIGINAL_BOOKING_ID = bcr.ORIGINAL_BOOKING_ID\n" +
            "    ORDER BY bcr.PARTITION_DATE DESC";
}
