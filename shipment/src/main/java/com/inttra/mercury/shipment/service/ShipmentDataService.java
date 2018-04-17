package com.inttra.mercury.shipment.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.shipment.client.NetworkParticipantServiceClient;
import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.rto.Shipment;
import static com.inttra.mercury.shipment.source.DataSourceType.MIXED;
import java.util.Collections;
import java.util.List;

/**
 *
 *
 */
@Singleton
public class ShipmentDataService {

    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final BookingDataService bookingDataService;

    @Inject
    public ShipmentDataService(NetworkParticipantServiceClient networkParticipantServiceClient, BookingDataService bookingDataService) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.bookingDataService = bookingDataService;
    }

    public Shipment searchShipmentData(String billOfLadingNumber, String scac, String source) {
        String inttraCompanyId = networkParticipantServiceClient.getInttraCompanyIdByScac(scac);

        List<Booking> bookings = bookingDataService.searchBookingData(billOfLadingNumber, inttraCompanyId, source);
        if (bookings != null && !bookings.isEmpty()) {
            return buildShipment(billOfLadingNumber, scac, source, bookings);
        }
        return null;
    }

    private Shipment buildShipment(String billOfLadingNumber, String scac, String source, List<Booking> bookings) {
        Shipment shipment = new Shipment();
        shipment.setBooking(bookings);
        shipment.setSi(Collections.emptyList());
        shipment.setBillOfLadingNumber(billOfLadingNumber);
        if (source == null) {
            shipment.setSource(MIXED.getType());
        } else {
            shipment.setSource(source);
        }
        shipment.setScac(scac);
        return shipment;
    }

}
