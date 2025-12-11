package com.inttra.mercury.bkfeed.dao;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookingFeedSqlTest {

    @Test
    void testBookingFeedSupplementSql_ShouldContainCorrectColumns() {
        String sql = BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL;
        
        assertNotNull(sql);
        assertTrue(sql.contains("CARRIER_REFERENCE"));
        assertTrue(sql.contains("CarrierBookingNumber"));
        assertTrue(sql.contains("CUSTOMER_SHIPMENT_ID"));
        assertTrue(sql.contains("CustomerShipmentId"));
        assertTrue(sql.contains("VGM_CUTOFF_DATE"));
        assertTrue(sql.contains("VGMCutoffDate"));
        assertTrue(sql.contains("VERSION_DATE"));
        assertTrue(sql.contains("VersionDate"));
    }

    @Test
    void testBookingFeedSupplementSql_ShouldContainFromClause() {
        String sql = BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL;
        
        assertTrue(sql.contains("FROM"));
        assertTrue(sql.contains("INTTRA.BK_VERSION"));
    }

    @Test
    void testBookingFeedSupplementSql_ShouldContainWhereClause() {
        String sql = BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL;
        
        assertTrue(sql.contains("WHERE"));
        assertTrue(sql.contains("VERSION_ID"));
        assertTrue(sql.contains("?"));
    }

    @Test
    void testBookingFeedSupplementSql_ShouldBeValidSelectStatement() {
        String sql = BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL;
        
        assertTrue(sql.trim().startsWith("SELECT"));
        assertTrue(sql.contains("AS"));
    }
}
