package com.inttra.mercury.bkfeed.dao;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.vo.BookingSupplementDetails;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import lombok.extern.slf4j.Slf4j;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.Handle;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import static com.inttra.mercury.bkfeed.dao.BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL;

@Slf4j
public class BookingSupplementDao {
    private final Jdbi jdbi;

    @Inject
    public BookingSupplementDao(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    public BookingSupplementDetails getBookingSupplementDetails(CBookingVO bookingVO) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();

        if (bookingVO == null || bookingVO.getVersionId() == null) {
            throw new IllegalArgumentException("Version Id cannot be null");
        }

        BigDecimal version_id = bookingVO.getVersionId();
        ResultSet supplimentBookingDetails = null;
        CallableStatement call=null;
        BookingSupplementDetails bookingSupplementDetails = null;

        try {
            call = conn.prepareCall(BOOKING_FEED_SUPPLIMENT_SQL);
            call.setBigDecimal(1, version_id);
            supplimentBookingDetails = call.executeQuery();

            if (supplimentBookingDetails != null && supplimentBookingDetails.next()) {

                Date vgmDate = supplimentBookingDetails.getDate("VGMCutoffDate");
                Timestamp versionDate =  supplimentBookingDetails.getTimestamp("VersionDate");
                bookingSupplementDetails = BookingSupplementDetails.builder()
                        .carrierReferenceNumber(supplimentBookingDetails.getString("CarrierBookingNumber"))
                        .shipmentId(supplimentBookingDetails.getString("CustomerShipmentId"))
                        .vgmCutOffDate(vgmDate != null ? vgmDate.toLocalDate() : null)
                        .versionDate(versionDate != null ? versionDate.toLocalDateTime(): null)
                        .build();
            }

        } catch (SQLException ex) {
            log.error("Error in Booking Supplement DAO for versionid: " + version_id, ex);
        }finally{
            try {
                if (supplimentBookingDetails != null) {
                    supplimentBookingDetails.close();
                }

                if (call != null) {
                    call.close();
                }

                if (conn != null) {
                    conn.close();
                }

                if (handle != null) {
                    handle.close();
                }
            } catch (SQLException e) {
                log.warn("Error while closing:" , e);
            }
        }

        return bookingSupplementDetails;
    }
}
