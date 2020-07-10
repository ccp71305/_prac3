package com.inttra.mercury.reportbridge.booking.persistence.mapper;

import com.inttra.mercury.reportbridge.booking.persistence.model.BookingAdditionalDetails;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingLocation;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingParty;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingVersion;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface BookingFeedInttraMapper {

    @Insert("INSERT INTO " + DBConstants.TABLE_NAME_INTTRA_BOOKING_VERSION  +
            " (VERSION_ID, PARTITION_DATE, VERSION_DATE, BOOKING_ID, SEQUENCE_NUMBER, STATUS, CHANNEL, BOOKER_ID, " +
            " BOOKER_COUNTRY_NAME, CARRIER_ID, CARRIER_COUNTRY_NAME, INTTRA_REFERENCE_NUMBER, CARRIER_REFERENCE_NUMBER, " +
            " SHIPMENT_ID, SERVICE_TYPE, MOVE_TYPE, MAIN_CONVEYANCE_NUMBER, MAIN_TRANSPORT_NAME, TOTAL_CONTAINER_COUNT, " +
            " HAZMAT_FLAG, REEFER_FLAG, CREATION_DATE, BOOKER_NAME, CARRIER_NAME) " +
            " VALUES (#{versionId, jdbcType=NUMERIC}, #{partitionDate, jdbcType=DATE}, " +
            " #{versionDate , jdbcType=DATE}, #{bookingId , jdbcType=VARCHAR}, #{sequenceNumber , jdbcType=VARCHAR}, " +
            " #{status , jdbcType=VARCHAR}, #{channel , jdbcType=VARCHAR}, " +
            " #{bookerId, jdbcType=VARCHAR}, #{bookerCountryName, jdbcType=VARCHAR}, #{carrierId , jdbcType=VARCHAR}, " +
            " #{carrierCountryName , jdbcType=VARCHAR}, #{inttraReferenceNumber , jdbcType=VARCHAR}, #{carrierReferenceNumber , jdbcType=VARCHAR}, " +
            " #{shipmentId , jdbcType=VARCHAR}, #{serviceType , jdbcType=VARCHAR}, #{moveType , jdbcType=VARCHAR}, " +
            " #{mainConveyanceNumber, jdbcType=VARCHAR}, #{mainTransportName , jdbcType=VARCHAR}, #{totalContainerCount , jdbcType=NUMERIC}, " +
            " #{hazmatFlag , jdbcType=BOOLEAN}, #{reeferFlag, jdbcType=VARCHAR}, #{createdDateTime, jdbcType=TIMESTAMP}," +
            " #{bookerName, jdbcType=VARCHAR}, #{carrierName, jdbcType=VARCHAR})")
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

    @Select("SELECT COUNT(1) bookingcount FROM " + DBConstants.TABLE_NAME_INTTRA_BOOKING_CURRENT + " WHERE BOOKING_ID = #{bookingId, jdbcType=VARCHAR}")
    int getBookingCurrentCount(String bookingId);

    @Insert("INSERT INTO " + DBConstants.TABLE_NAME_INTTRA_BOOKING_CURRENT +
          " (BOOKING_ID, PARTITION_DATE, FIRST_VERSION_ID, FIRST_VERSION_DATE, LAST_VERSION_ID, " +
          " LAST_VERSION_DATE, LAST_STATUS, CREATED_DATE) " +
          " VALUES (#{bookingId , jdbcType=VARCHAR}, #{partitionDate, jdbcType=DATE}, " +
          " #{versionId, jdbcType=NUMERIC}, #{versionDate , jdbcType=DATE}, " +
          " #{versionId, jdbcType=NUMERIC}, #{versionDate , jdbcType=DATE}, #{status , jdbcType=VARCHAR}, #{createdDateTime, jdbcType=TIMESTAMP}) ")
    void insertBookingCurrent(BookingVersion bookingVersion);

    @Update("UPDATE " + DBConstants.TABLE_NAME_INTTRA_BOOKING_CURRENT +
          " SET PARTITION_DATE = #{partitionDate, jdbcType=DATE}, LAST_VERSION_ID = #{versionId, jdbcType=NUMERIC}, " +
          " LAST_VERSION_DATE = #{versionDate , jdbcType=DATE}, LAST_STATUS = #{status , jdbcType=VARCHAR} " +
          " WHERE BOOKING_ID = #{bookingId, jdbcType=VARCHAR}")
    void updateBookingCurrent(BookingVersion bookingVersion);

    @Insert({
          "<script>",
            "INSERT INTO "
             + DBConstants.TABLE_NAME_INTTRA_BOOKING_PARTIES
             + " (PARTY_ID, VERSION_ID, PARTITION_DATE, PARTY_TYPE, INTTRA_COMPANY_ID, NAME, SCAC, CITYNAME, SUBDIVISION, COUNTRY_NAME, COUNTRY_CODE) "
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
                        " #{BookingParty.countryCode , jdbcType=VARCHAR} COUNTRY_CODE  FROM DUAL ",
               "</foreach> ) " +
                       "SELECT " + DBConstants.SEQUENCE_INTTRA_BOOKING_PARTIES + ".NEXTVAL PARTY_ID, VERSION_ID, PARTITION_DATE, PARTY_TYPE, " +
                       "INTTRA_COMPANY_ID, NAME, SCAC, CITYNAME, SUBDIVISION, COUNTRY_NAME, COUNTRY_CODE FROM PARTIES " +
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
}
