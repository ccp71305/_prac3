package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.oracle;

import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.utils.OracleSqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.utils.SqlUtils;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.DateRangeName;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Deprecated
public class BookingDetailSqlBuilder {

    private static final String PARTNER_FILTER_CLAUSE_FORMAT = "EXISTS (SELECT 1 FROM IWH_CLOUD.BOOKING_PARTIES BP " +
                            "WHERE BP.BOOKING_ID = BCR.BOOKING_ID AND BP.INTTRA_COMPANY_ID IN (%s))";

    private static final String LOCATION_FILTER_CLAUSE_FORMAT = "EXISTS ( SELECT 1 FROM IWH_CLOUD.BOOKING_LOCATIONS bl " +
            "INNER JOIN IWH_CLOUD.BOOKING_VERSION bv2 ON bl.VERSION_ID = bv2.VERSION_ID " +
            "WHERE bv2.BOOKING_ID = bcr.BOOKING_ID AND bl.LOCATION_TYPE = '%s' AND bl.UNLOCCODE IN (%s) )";

    private static final String VERSION_ID_REPLACE_FORMAT = "$VERSION_ID_LIST";


    public String buildBookingDetailQuery_INTTRA(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        if(requestParameters == null || requestParameters.getRequestParameterList() == null || requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Request Parameters cannot be empty.");
        }

        return new SQL() {{

            SELECT("bcr.LAST_VERSION_ID")
                    .FROM("IWH_CLOUD.BOOKING_CURRENT bcr")
                    .INNER_JOIN("IWH_CLOUD.BOOKING_VERSION bv ON bcr.LAST_VERSION_ID = bv.VERSION_ID");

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
                WHERE(SqlUtils.buildClause("BV.CARRIER_ID", carrierIdList));
            }

            // add requestorID
            List<Long> requestorIdList = requestParameters.getLongCollection(Parameter.REQUESTOR_ID);
            if(requestorIdList != null && !requestorIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause(null, requestorIdList, PARTNER_FILTER_CLAUSE_FORMAT));
            }

            // add PartnerId
            List<Long> partnerIdList = requestParameters.getLongCollection(Parameter.PARTNER_ID);
            if(partnerIdList != null && !partnerIdList.isEmpty()) {
                WHERE(SqlUtils.buildClause(null, partnerIdList, PARTNER_FILTER_CLAUSE_FORMAT));
            }

            // Location filter
            for (String locationFieldName : Arrays.asList(Parameter.PLACE_OF_RECEIPT_ID,
                    Parameter.PORT_OF_LOAD_ID, Parameter.PORT_OF_DISCHARGE_ID, Parameter.PLACE_OF_DELIVERY_ID)) {
                String locationClause = getLocationClause(locationFieldName, requestParameters, locationCodeList);
                if(!Strings.isNullOrEmpty(locationClause)) {
                    WHERE(locationClause);
                }
            }

        }}.toString();
    }

    private String getLocationClause(String locationFieldName, RequestParameters requestParameters, List<LocationCode> locationCodeList) {
        List<Long> locationIdList = requestParameters.getLongCollection(locationFieldName);
        List<String> unlocCodeList = getUnlocCodesForIds(locationIdList, locationCodeList);
        if(unlocCodeList != null && !unlocCodeList.isEmpty()) {
            return SqlUtils.buildClause(getLocationTypeValue(locationFieldName), unlocCodeList, LOCATION_FILTER_CLAUSE_FORMAT);
        }
        return null;
    }

    private String getBookingDateTypeColumnName(String value) {
        switch (value.toUpperCase()) {
            case "<OCEAN_START_DATE>":
                return "BV.POL_ESTIMATED_DEPARTURE_DATE";

            case "<OCEAN_END_DATE>":
                return "BV.POD_ESTIMATED_ARRIVAL_DATE";

            default:
                throw new IllegalArgumentException(String.format("%s datetype is not supported", value));
        }
    }

    private String getLocationTypeValue(String locationParam)
    {
        switch (locationParam)
        {
            case Parameter.PLACE_OF_DELIVERY_ID: return "bl.PlaceOfDelivery";
            case Parameter.PLACE_OF_RECEIPT_ID:  return "bl.PlaceOfReceipt";
            case Parameter.PORT_OF_LOAD_ID:      return "bl.PlaceOfLoad";
            case Parameter.PORT_OF_DISCHARGE_ID: return "bl.PlaceOfDischarge";
            default:
                throw new IllegalArgumentException("Not supported Location name");
        }
    }

    public String getBk3GetBookingDetails_INTTRA(@Param("versionIdList") List<Long> lastVersionIds) {
        if(lastVersionIds == null || lastVersionIds.isEmpty()) {
            throw new IllegalArgumentException("VersionId list cannot be empty.");
        }
        String joinStr = String.join(", ", lastVersionIds.stream().map(val -> String.valueOf(val)).collect(Collectors.toList()));
        return BK3_BOOKING_DETAIL_INTTRA_SQL.replace(VERSION_ID_REPLACE_FORMAT, joinStr);
    }

    private List<String> getUnlocCodesForIds(List<Long> locationIdList, List<LocationCode> locationCodeList) {
        if(locationIdList != null && !locationCodeList.isEmpty()) {
            return locationIdList.stream().map(locationId ->
                    locationCodeList.stream().filter(locationCode -> locationId.equals(locationCode.getGeographyAreaId()))
                    .map(LocationCode::getUnlocCode).findFirst().orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }


    private static final String BK3_BOOKING_DETAIL_INTTRA_SQL = "WITH bcr AS\n" +
            "         (\n" +
            "             SELECT distinct bc.*, bv3.CARRIER_REFERENCE_NUMBER FROM IWH_CLOUD.BOOKING_CURRENT bc\n" +
            "                    INNER JOIN IWH_CLOUD.BOOKING_VERSION bv3 ON bc.LAST_VERSION_ID  = bv3.VERSION_ID WHERE bc.LAST_VERSION_ID IN\n" +
            "                    ($VERSION_ID_LIST)\n" +
            "         ), b_plor AS\n" +
            "         (\n" +
            "             SELECT bcr.LAST_VERSION_ID VERSION_ID,\n" +
            "                    (bl.CITY_NAME || ' (' || bl.UNLOCCODE || ')') location,\n" +
            "                    bl.EARLIEST_DEPARTURE_DATE,\n" +
            "                    row_number() over (partition by bcr.BOOKING_ID order by bl.VERSION_ID DESC) as row_numDesc\n" +
            "             FROM IWH_CLOUD.BOOKING_LOCATIONS bl INNER JOIN IWH_CLOUD.BOOKING_VERSION bv2 ON bl.VERSION_ID = bv2.VERSION_ID\n" +
            "                                                 INNER JOIN bcr ON bcr.BOOKING_ID = bv2.BOOKING_ID\n" +
            "             WHERE bl.LOCATION_TYPE = 'PlaceOfReceipt'\n" +
            "               AND bv2.STATUS IN ('Requested', 'Amended')\n" +
            "         ), b_plod AS\n" +
            "         (\n" +
            "             SELECT bcr.LAST_VERSION_ID VERSION_ID,\n" +
            "                    (bl.CITY_NAME || ' (' || bl.UNLOCCODE || ')') location,\n" +
            "                    bl.LATEST_DELIVERY_DATE,\n" +
            "                    row_number() over (partition by bcr.BOOKING_ID order by bl.VERSION_ID DESC) as row_numDesc\n" +
            "             FROM IWH_CLOUD.BOOKING_LOCATIONS bl INNER JOIN IWH_CLOUD.BOOKING_VERSION bv2 ON bl.VERSION_ID = bv2.VERSION_ID\n" +
            "                                                 INNER JOIN bcr ON bcr.BOOKING_ID = bv2.BOOKING_ID\n" +
            "             WHERE bl.LOCATION_TYPE = 'PlaceOfDelivery'\n" +
            "               AND bv2.STATUS IN ('Requested', 'Amended')\n" +
            "         ), c_container AS\n" +
            "         (\n" +
            "             SELECT bcr.LAST_VERSION_ID VERSION_ID,\n" +
            "                    c.CONTAINER_PROFILE_CODE,\n" +
            "                    c.CONTAINER_TYPE,\n" +
            "                    c.CONTAINER_NUMBER,\n" +
            "                    ce.TRANSPORT_NAME LATEST_EVENT_VESSEL,\n" +
            "                    ce.CONVEYANCE_NUMBER LATEST_EVENT_VOYAGE,\n" +
            "                    ce.EVENT_TYPE,\n" +
            "                    ce.EVENT_DATE,\n" +
            "                    (ce.EVENT_GEOGRAPHY.CITY_NAME || ' (' || ce.EVENT_GEOGRAPHY.CITY_UN_CODE || ')') EVENT_LOCATION,\n" +
            "                    row_number() over (partition by c.container_number order by ce.container_event_id desc) as row_num\n" +
            "             FROM bcr\n" +
            "                      INNER JOIN iwh.container_event_reference cer on bcr.carrier_reference_number = UPPER(cer.value)\n" +
            "                      inner join iwh.container_event ce on cer.container_event_id = ce.container_event_id\n" +
            "                      inner join iwh.container c on ce.container_number = c.container_number\n" +
            "             WHERE cer.reference_type = 'Carrier Booking Number'\n" +
            "               AND bcr.carrier_reference_number is not null\n" +
            "         ),b_confirmation_dates AS\n" +
            "         (\n" +
            "             SELECT bcr.BOOKING_ID ,\n" +
            "                    bv3.VERSION_DATE,\n" +
            "                    row_number() over (partition by bcr.BOOKING_ID order by bv3.VERSION_ID ASC) as row_numASC,\n" +
            "                     row_number() over (partition by bcr.BOOKING_ID order by bv3.VERSION_ID DESC) as row_numDESC\n" +
            "             FROM bcr INNER JOIN IWH_CLOUD.BOOKING_VERSION bv3 ON bcr.BOOKING_ID = bv3.BOOKING_ID\n" +
            "             WHERE bv3.STATUS = 'Confirmed'\n" +
            "         ), b_parties AS\n" +
            "         (\n" +
            "             SELECT bcr.BOOKING_ID,\n" +
            "                    bcr.LAST_VERSION_ID VERSION_ID,\n" +
            "                    (bp.PARTY_TYPE || '|' || bp.NAME || '|' || bp.INTTRA_COMPANY_ID) PARTY FROM IWH_CLOUD.BOOKING_PARTIES bp\n" +
            "                                                                                                    INNER JOIN bcr ON bp.BOOKING_ID = bcr.BOOKING_ID\n" +
            "         )\n" +
            "SELECT\n" +
            "    bcr.BOOKING_ID ,\n" +
            "    bcr.LAST_VERSION_ID ,\n" +
            "    bcr.LAST_STATUS,\n" +
            "    bv.CARRIER_ID ,\n" +
            "    bv.CARRIER_NAME ,\n" +
            "    bv.CARRIER_REFERENCE_NUMBER ,\n" +
            "    bd.\"REFERENCES\" REFERENCES_ARRAY,\n" +
            "    bv.MOVE_TYPE,\n" +
            "    b_plor.location PLOR_LOCATION,\n" +
            "    b_plor.EARLIEST_DEPARTURE_DATE,\n" +
            "    bd.TRANSPORT_LEGS,\n" +
            "    bv.POL_ESTIMATED_DEPARTURE_DATE,\n" +
            "    bv.POD_ESTIMATED_ARRIVAL_DATE,\n" +
            "    b_plod.location PLOD_LOCATION,\n" +
            "    b_plod.LATEST_DELIVERY_DATE,\n" +
            "    bv.TOTAL_CONTAINER_COUNT,\n" +
            "    bd.PACKAGES ,\n" +
            "    (CASE bv.REEFER_FLAG WHEN 1 THEN 'Y' ELSE 'N' END) REEFER_FLAG,\n" +
            "    (CASE bv.HAZMAT_FLAG WHEN 1 THEN 'Y' ELSE 'N' END) HAZMAT_FLAG,\n" +
            "    bv.SHIPMENT_ID,\n" +
            "    bv.INTTRA_REFERENCE_NUMBER,\n" +
            "    'INTTRA' BOOKING_TYPE,\n" +
            "    c.CONTAINER_PROFILE_CODE,\n" +
            "    c.CONTAINER_TYPE,\n" +
            "    c.CONTAINER_NUMBER,\n" +
            "    c.LATEST_EVENT_VESSEL,\n" +
            "    c.LATEST_EVENT_VOYAGE,\n" +
            "    c.EVENT_TYPE LAST_REPORTED_EVENT,\n" +
            "    c.EVENT_DATE LAST_REPORTED_EVENT_DATE,\n" +
            "    c.EVENT_LOCATION LAST_REPORTED_EVENT_LOCATION,\n" +
            "    bcr.FIRST_VERSION_DATE,\n" +
            "    (SELECT VERSION_DATE FROM b_confirmation_dates WHERE BOOKING_ID = bcr.BOOKING_ID AND row_numASC = 1) FIRST_CONFIRMATION_DATE,\n" +
            "    (SELECT VERSION_DATE FROM b_confirmation_dates WHERE BOOKING_ID = bcr.BOOKING_ID AND row_numDESC = 1) LAST_CONFIRMATION_DATE,\n" +
            "    bv.VERSION_DATE,\n" +
            "    bv.BOOKER_NAME,\n" +
            "    bv.BOOKER_ID,\n" +
            "    (SELECT LISTAGG(bp.PARTY, '$$') WITHIN GROUP (ORDER BY bp.VERSION_ID DESC) FROM b_parties bp WHERE bp.BOOKING_ID = bcr.BOOKING_ID) PARTIES\n" +
            "    FROM bcr INNER JOIN IWH_CLOUD.BOOKING_VERSION bv ON bcr.LAST_VERSION_ID = bv.VERSION_ID\n" +
            "    LEFT OUTER JOIN b_plor ON b_plor.VERSION_ID = bv.VERSION_ID AND b_plor.row_numDesc = 1\n" +
            "    LEFT OUTER JOIN IWH_CLOUD.BOOKING_DETAILS bd ON bd.VERSION_ID = bv.VERSION_ID\n" +
            "    LEFT OUTER JOIN b_plod ON b_plod.VERSION_ID = bv.VERSION_ID AND b_plod.row_numDesc = 1\n" +
            "    LEFT OUTER JOIN c_container c ON c.VERSION_ID = bv.VERSION_ID AND c.row_num = 1";

}
