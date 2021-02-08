package com.inttra.mercury.reportbridge.booking.persistence.mapper;

import com.inttra.mercury.reportbridge.booking.persistence.model.BookingAdditionalDetails;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingLocation;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingParty;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingVersion;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

public interface BookingFeedInttraMapper {

    @Insert("INSERT INTO " + DBConstants.TABLE_NAME_INTTRA_BOOKING_VERSION  +
            " (VERSION_ID, PARTITION_DATE, VERSION_DATE, BOOKING_ID, SEQUENCE_NUMBER, STATUS, CHANNEL, BOOKER_ID, " +
            " BOOKER_COUNTRY_NAME, CARRIER_ID, CARRIER_COUNTRY_NAME, INTTRA_REFERENCE_NUMBER, CARRIER_REFERENCE_NUMBER, " +
            " SHIPMENT_ID, SERVICE_TYPE, MOVE_TYPE, MAIN_CONVEYANCE_NUMBER, MAIN_TRANSPORT_NAME, TOTAL_CONTAINER_COUNT, " +
            " HAZMAT_FLAG, REEFER_FLAG, CREATION_DATE, BOOKER_NAME, CARRIER_NAME, POL_ESTIMATED_DEPARTURE_DATE, POD_ESTIMATED_ARRIVAL_DATE) " +
            " VALUES (#{versionId, jdbcType=NUMERIC}, #{partitionDate, jdbcType=DATE}, " +
            " #{versionDate , jdbcType=DATE}, #{bookingId , jdbcType=VARCHAR}, #{sequenceNumber , jdbcType=VARCHAR}, " +
            " #{status , jdbcType=VARCHAR}, #{channel , jdbcType=VARCHAR}, " +
            " #{bookerId, jdbcType=VARCHAR}, #{bookerCountryName, jdbcType=VARCHAR}, #{carrierId , jdbcType=VARCHAR}, " +
            " #{carrierCountryName , jdbcType=VARCHAR}, #{inttraReferenceNumber , jdbcType=VARCHAR}, #{carrierReferenceNumber , jdbcType=VARCHAR}, " +
            " #{shipmentId , jdbcType=VARCHAR}, #{serviceType , jdbcType=VARCHAR}, #{moveType , jdbcType=VARCHAR}, " +
            " #{mainConveyanceNumber, jdbcType=VARCHAR}, #{mainTransportName , jdbcType=VARCHAR}, #{totalContainerCount , jdbcType=NUMERIC}, " +
            " #{hazmatFlag , jdbcType=BOOLEAN}, #{reeferFlag, jdbcType=VARCHAR}, #{createdDateTime, jdbcType=TIMESTAMP}," +
            " #{bookerName, jdbcType=VARCHAR}, #{carrierName, jdbcType=VARCHAR}, #{portOfLoadETD, jdbcType=DATE}, #{portOfDischargeETA, jdbcType=DATE})")
    void insertBooking(BookingVersion Version);

    // Supplement booker info in Carrier status
    @Update( "UPDATE " + DBConstants.TABLE_NAME_INTTRA_BOOKING_VERSION + " BK " +
          " SET (BK.BOOKER_ID, BK.BOOKER_COUNTRY_NAME, BK.BOOKER_NAME) = (SELECT BOOKER_ID, BOOKER_COUNTRY_NAME, BOOKER_NAME FROM " +
            "                                               (SELECT BOOKER_ID, BOOKER_COUNTRY_NAME, BOOKER_NAME FROM " +
                                                          DBConstants.TABLE_NAME_INTTRA_BOOKING_VERSION +
                                                         " WHERE BOOKING_ID = #{bookingId , jdbcType=VARCHAR} AND STATUS IN " +
                                                         " ('Requested', 'Amended') ORDER BY VERSION_ID DESC) WHERE ROWNUM = 1) " +
          " WHERE VERSION_ID = #{versionId, jdbcType=NUMERIC} " +
          " AND (BK.BOOKER_ID IS NULL OR BK.BOOKER_COUNTRY_NAME IS NULL)")
    void updateBookerInfo(BookingVersion version);

    @Select("SELECT COUNT(1) versioncount FROM " + DBConstants.TABLE_NAME_INTTRA_BOOKING_VERSION + " WHERE VERSION_ID = #{versionId, jdbcType=NUMERIC}")
    int getVersionCount(Long versionId);

    @Update("MERGE INTO "+ DBConstants.TABLE_NAME_INTTRA_BOOKING_CURRENT + " BC " +
            " USING (" +
            " SELECT #{bookingId , jdbcType=VARCHAR} BOOKING_ID, " +
            "        #{partitionDate, jdbcType=DATE} PARTITION_DATE," +
            "        #{versionId, jdbcType=NUMERIC} VERSION_ID, " +
            "        #{versionDate , jdbcType=DATE} VERSION_DATE," +
            "        #{status , jdbcType=VARCHAR} STATUS, " +
            "        #{first_ConfirmedDate , jdbcType=DATE} FIRST_CONFIRMED_DATE, " +
            "        #{createdDateTime, jdbcType=TIMESTAMP} CREATED_DATE FROM DUAL ) PAYLOAD " +
            " ON (BC.BOOKING_ID = PAYLOAD.BOOKING_ID) " +
            " WHEN MATCHED THEN " +
            " UPDATE SET " +
            "        BC.FIRST_VERSION_ID = CASE WHEN PAYLOAD.VERSION_ID < BC.FIRST_VERSION_ID THEN PAYLOAD.VERSION_ID ELSE BC.FIRST_VERSION_ID END, " +
            "        BC.FIRST_VERSION_DATE = CASE WHEN PAYLOAD.VERSION_ID < BC.FIRST_VERSION_ID THEN PAYLOAD.VERSION_DATE ELSE BC.FIRST_VERSION_DATE END," +
            "        BC.LAST_VERSION_ID = CASE WHEN PAYLOAD.VERSION_ID > BC.LAST_VERSION_ID THEN PAYLOAD.VERSION_ID ELSE BC.LAST_VERSION_ID END," +
            "        BC.LAST_VERSION_DATE = CASE WHEN PAYLOAD.VERSION_ID > BC.LAST_VERSION_ID THEN PAYLOAD.VERSION_DATE ELSE BC.LAST_VERSION_DATE END, " +
            "        BC.LAST_STATUS = CASE WHEN PAYLOAD.VERSION_ID > BC.LAST_VERSION_ID THEN PAYLOAD.STATUS ELSE BC.LAST_STATUS END, " +
            "        BC.FIRST_CARRIER_VERSION_DATE = CASE WHEN BC.FIRST_CARRIER_VERSION_DATE IS NULL THEN PAYLOAD.FIRST_CONFIRMED_DATE ELSE BC.FIRST_CARRIER_VERSION_DATE END " +
            " WHEN NOT MATCHED THEN " +
            " INSERT (BC.BOOKING_ID, BC.PARTITION_DATE, BC.FIRST_VERSION_ID, BC.FIRST_VERSION_DATE, BC.LAST_VERSION_ID, BC.LAST_VERSION_DATE, BC.LAST_STATUS, BC.CREATED_DATE, BC.FIRST_CARRIER_VERSION_DATE) " +
            " VALUES(PAYLOAD.BOOKING_ID, PAYLOAD.PARTITION_DATE, PAYLOAD.VERSION_ID, PAYLOAD.VERSION_DATE, PAYLOAD.VERSION_ID, PAYLOAD.VERSION_DATE, PAYLOAD.STATUS, PAYLOAD.CREATED_DATE, PAYLOAD.FIRST_CONFIRMED_DATE)")
    void upsertBookingCurrent(BookingVersion bookingVersion);

    @Insert({
          "<script>",
            "INSERT INTO "
             + DBConstants.TABLE_NAME_INTTRA_BOOKING_PARTIES
             + " (PARTY_ID, VERSION_ID, PARTITION_DATE, PARTY_TYPE, INTTRA_COMPANY_ID, NAME, SCAC, CITYNAME, SUBDIVISION, COUNTRY_NAME, COUNTRY_CODE, BOOKING_ID) "
             + " WITH PARTIES AS (",
               "<foreach item='BookingParty' collection='partyList' separator=' UNION ALL'>",
                "SELECT " +
                        " #{BookingParty.versionId, jdbcType=NUMERIC} VERSION_ID, " +
                        " #{BookingParty.partitionDate, jdbcType=DATE} PARTITION_DATE, " +
                        " #{BookingParty.partyType , jdbcType=VARCHAR} PARTY_TYPE, " +
                        " #{BookingParty.inttraCompanyId , jdbcType=VARCHAR} INTTRA_COMPANY_ID, " +
                        " #{BookingParty.name , jdbcType=VARCHAR} NAME," +
                        " #{BookingParty.scac , jdbcType=VARCHAR} SCAC, " +
                        " #{BookingParty.cityName , jdbcType=VARCHAR} CITYNAME, " +
                        " #{BookingParty.subDivision , jdbcType=VARCHAR} SUBDIVISION, " +
                        " #{BookingParty.countryName , jdbcType=VARCHAR} COUNTRY_NAME, " +
                        " #{BookingParty.countryCode , jdbcType=VARCHAR} COUNTRY_CODE, " +
                        " #{BookingParty.bookingId , jdbcType=VARCHAR} BOOKING_ID  FROM DUAL ",
               "</foreach> ) " +
                       "SELECT " + DBConstants.SEQUENCE_INTTRA_BOOKING_PARTIES + ".NEXTVAL PARTY_ID, VERSION_ID, PARTITION_DATE, PARTY_TYPE, " +
                       "INTTRA_COMPANY_ID, NAME, SCAC, CITYNAME, SUBDIVISION, COUNTRY_NAME, COUNTRY_CODE, BOOKING_ID FROM PARTIES " +
                       "</script>"
           })
    void insertBookingParties(@Param("partyList") List<BookingParty> partyList);



    @Insert({
            "<script>",
            "INSERT INTO "
                    + DBConstants.TABLE_NAME_INTTRA_BOOKING_LOCATIONS
                    + " (LOCATION_ID, VERSION_ID, PARTITION_DATE, LOCATION_TYPE, CITY_NAME, UNLOCCODE, SUBDIVISION, COUNTRY_NAME, COUNTRY_CODE, " +
                    " EARLIEST_DEPARTURE_DATE, LATEST_DELIVERY_DATE, BL_RELEASE_DATE, ESTIMATED_ARRIVAL_DATE, ESTIMATED_DEPARTURE_DATE, CLOSING_DATE) "
                    + "WITH LOCATIONS AS ( ",
                    "<foreach item='BookingLocation' collection='locationList' separator=' UNION ALL'>",
                    " SELECT " +
                            " #{BookingLocation.versionId, jdbcType=NUMERIC} VERSION_ID, " +
                            " #{BookingLocation.partitionDate, jdbcType=DATE} PARTITION_DATE, " +
                            " #{BookingLocation.locationType , jdbcType=VARCHAR} LOCATION_TYPE, " +
                            " #{BookingLocation.cityName , jdbcType=VARCHAR} CITY_NAME, " +
                            " #{BookingLocation.unlocCode , jdbcType=VARCHAR} UNLOCCODE, " +
                            " #{BookingLocation.subDivision , jdbcType=VARCHAR} SUBDIVISION, " +
                            " #{BookingLocation.countryName , jdbcType=VARCHAR} COUNTRY_NAME, " +
                            " #{BookingLocation.countryCode , jdbcType=VARCHAR} COUNTRY_CODE, " +
                            " #{BookingLocation.earliestDepartureDate, jdbcType=DATE} EARLIEST_DEPARTURE_DATE, " +
                            " #{BookingLocation.latestDeliveryDate, jdbcType=DATE} LATEST_DELIVERY_DATE, " +
                            " #{BookingLocation.blReleaseDate, jdbcType=DATE} BL_RELEASE_DATE, " +
                            " #{BookingLocation.estimatedArrivalDate, jdbcType=DATE} ESTIMATED_ARRIVAL_DATE, " +
                            " #{BookingLocation.estimatedDepartureDate, jdbcType=DATE} ESTIMATED_DEPARTURE_DATE, " +
                            " #{BookingLocation.closingDate, jdbcType=DATE} CLOSING_DATE FROM DUAL",
                    "</foreach> )" +
                            "SELECT " + DBConstants.SEQUENCE_INTTRA_BOOKING_LOCATIONS + ".NEXTVAL LOCATION_ID,  VERSION_ID, PARTITION_DATE, LOCATION_TYPE, CITY_NAME, " +
                            " UNLOCCODE, SUBDIVISION, COUNTRY_NAME, COUNTRY_CODE, EARLIEST_DEPARTURE_DATE, LATEST_DELIVERY_DATE, BL_RELEASE_DATE, " +
                            " ESTIMATED_ARRIVAL_DATE, ESTIMATED_DEPARTURE_DATE, CLOSING_DATE FROM LOCATIONS" +
                            "</script>"
    })
    void insertBookingLocations(@Param("locationList") List<BookingLocation> locationList);

    @Insert("INSERT INTO " + DBConstants.TABLE_NAME_INTTRA_BOOKING_ADDITIONAL_DETAILS +
          " (VERSION_ID, PARTITION_DATE, COMMENTS, \"REFERENCES\", EQUIPMENTS, PACKAGES, PACKAGETYPES, CONTAINER_TYPES, TRANSPORT_LEGS, ENRICHED_LOCATIONS) " +
          " VALUES (#{versionId, jdbcType=NUMERIC}, #{partitionDate, jdbcType=DATE}, #{comments, jdbcType=CLOB}, #{references, jdbcType=CLOB}, " +
          " #{equipments, jdbcType=CLOB}, #{packages, jdbcType=CLOB}, #{packageTypes, jdbcType=CLOB}, #{containerTypes, jdbcType=CLOB}, " +
          " #{transportLegs, jdbcType=CLOB}, #{enrichedLocations, jdbcType=CLOB})")
    void insertBookingAdditionalDetails(BookingAdditionalDetails bookingAdditionalDetails);

    @Select("SELECT PARTITION_DATE FROM " + DBConstants.TABLE_NAME_INTTRA_BOOKING_CURRENT + " WHERE BOOKING_ID = #{bookingId , jdbcType=VARCHAR}")
    Date getPartitionDate(String bookingId);


}
