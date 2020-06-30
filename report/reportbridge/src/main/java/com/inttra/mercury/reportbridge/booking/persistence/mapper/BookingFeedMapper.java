package com.inttra.mercury.reportbridge.booking.persistence.mapper;

import com.inttra.mercury.reportbridge.booking.persistence.model.BookingVersion;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface BookingFeedMapper {


    @Insert("INSERT INTO IWH.CLOUD_BOOKING " +
            " (VERSION_ID, PARTITION_DATE, VERSION_DATE, BOOKING_ID, SEQUENCE_NUMBER, STATUS, CHANNEL, BOOKER_ID, " +
            " BOOKER_COUNTRY_NAME, CARRIER_ID, CARRIER_COUNTRY_NAME, INTTRA_REFERENCE_NUMBER, CARRIER_REFERENCE_NUMBER, " +
            " SHIPMENT_ID, SERVICE_TYPE, MOVE_TYPE, MAIN_CONVEYANCE_NUMBER, MAIN_TRANSPORT_NAME, TOTAL_CONTAINER_COUNT, " +
            " HAZMAT_FLAG, REEFER_FLAG, CREATION_DATE) " +
            " VALUES(#{versionId, jdbcType=NUMERIC}, #{partitionDate, jdbcType=DATE}, " +
            " #{versionDate , jdbcType=DATE}, #{bookingId , jdbcType=VARCHAR}, #{sequenceNumber , jdbcType=VARCHAR}, " +
            " #{status , jdbcType=VARCHAR}, #{channel , jdbcType=VARCHAR}, " +
            " #{bookerId, jdbcType=VARCHAR}, #{bookerCountryName, jdbcType=VARCHAR}, #{carrierId , jdbcType=VARCHAR}, " +
            " #{carrierCountryName , jdbcType=VARCHAR}, #{inttraReferenceNumber , jdbcType=VARCHAR}, #{carrierReferenceNumber , jdbcType=VARCHAR}, " +
            " #{shipmentId , jdbcType=VARCHAR}, #{serviceType , jdbcType=VARCHAR}, #{moveType , jdbcType=VARCHAR}, " +
            " #{mainConveyanceNumber, jdbcType=VARCHAR}, #{mainTransportName , jdbcType=VARCHAR}, #{totalContainerCount , jdbcType=NUMERIC}, " +
            " #{hazmatFlag , jdbcType=BOOLEAN}, #{reeferFlag, jdbcType=VARCHAR}, #{createdDateTime, jdbcType=TIMESTAMP}) ")
    void insertBooking(BookingVersion Version);

    @Select("SELECT COUNT(1) versioncount FROM IWH.CLOUD_BOOKING WHERE VERSION_ID = #{versionId, jdbcType=NUMERIC}")
    int getVersionCount(Long versionId);

    @Select("SELECT COUNT(1) bookingcount FROM IWH.CLOUD_BOOKING_CURRENT WHERE BOOKING_ID = #{bookingId, jdbcType=VARCHAR}")
    int getBookingCurrentCount(String bookingId);

    @Insert("INSERT INTO IWH.CLOUD_BOOKING_CURRENT " +
          " (BOOKING_ID, PARTITION_DATE, FIRST_VERSION_ID, FIRST_VERSION_DATE, LAST_VERSION_ID, " +
          " LAST_VERSION_DATE, LAST_STATUS, CREATED_DATE) " +
          " VALUES(#{bookingId , jdbcType=VARCHAR}, #{partitionDate, jdbcType=DATE}, " +
          " #{versionId, jdbcType=NUMERIC}, #{versionDate , jdbcType=DATE}, " +
          " #{versionId, jdbcType=NUMERIC}, #{versionDate , jdbcType=DATE}, #{status , jdbcType=VARCHAR}), #{createdDateTime, jdbcType=TIMESTAMP} ")
    void insertBookingCurrent(BookingVersion bookingVersion);

    @Update("UPDATE IWH.CLOUD_BOOKING_CURRENT " +
          " SET PARTITION_DATE = #{partitionDate, jdbcType=DATE}, LAST_VERSION_ID = #{versionId, jdbcType=NUMERIC}, " +
          " LAST_VERSION_DATE = #{versionDate , jdbcType=DATE}, LAST_STATUS = #{status , jdbcType=VARCHAR} " +
          " WHERE BOOKING_ID = #{bookerId, jdbcType=VARCHAR};")
    void updateBookingCurrent(BookingVersion bookingVersion);
}
