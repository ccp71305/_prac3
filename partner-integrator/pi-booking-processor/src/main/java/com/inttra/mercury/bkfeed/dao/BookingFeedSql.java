package com.inttra.mercury.bkfeed.dao;

public class BookingFeedSql {

  public static final String BOOKING_FEED_SUPPLIMENT_SQL =
      "SELECT \n"
          + "CARRIER_REFERENCE AS CarrierBookingNumber, \n"
          + "CUSTOMER_SHIPMENT_ID AS CustomerShipmentId, \n"
          + "VGM_CUTOFF_DATE AS VGMCutoffDate, \n"
          + "VERSION_DATE AS VersionDate \n"
          + "FROM INTTRA.BK_VERSION WHERE VERSION_ID = ?";
}
