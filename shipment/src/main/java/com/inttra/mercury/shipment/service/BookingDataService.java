package com.inttra.mercury.shipment.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.shipment.client.NetworkParticipantServiceClient;
import com.inttra.mercury.shipment.mapper.RestMapper;
import com.inttra.mercury.shipment.model.DynamoDBShipmentBooking;
import com.inttra.mercury.shipment.persistence.ShipmentBookingDao;
import com.inttra.mercury.shipment.rto.Booking;
import java.util.List;

/**
 *
 *
 */
@Singleton
public class BookingDataService {

    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final ShipmentBookingDao shipmentBookingDao;
    private final static String INTTRA_COMAPANY_ID_TYPE = "inttra";

    @Inject
    public BookingDataService(NetworkParticipantServiceClient networkParticipantServiceClient, ShipmentBookingDao shipmentBookingDao) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.shipmentBookingDao = shipmentBookingDao;
    }

    public List<Booking> searchBookingData(String billOfLadingNumber, String inttraCompanyId, String source) {
        List<DynamoDBShipmentBooking> bookingData = shipmentBookingDao.getByInttraCompanyIdBillOfLading(inttraCompanyId, billOfLadingNumber);
        return RestMapper.mapBookingData(bookingData);
    }
}
