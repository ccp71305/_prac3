package com.inttra.mercury.shipment.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.shipment.client.NetworkParticipantServiceClient;
import com.inttra.mercury.shipment.mapper.RestMapper;
import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.rto.Shipment;
import com.inttra.mercury.shipment.rto.Si;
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
    private final SiDataService siDataService;

    @Inject
    public ShipmentDataService(NetworkParticipantServiceClient networkParticipantServiceClient, BookingDataService bookingDataService,
            SiDataService siDataService) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.bookingDataService = bookingDataService;
        this.siDataService = siDataService;
    }

    public Shipment searchShipmentData(String billOfLadingNumber, String scac, String source) {
        String inttraCompanyId = networkParticipantServiceClient.getInttraCompanyIdByScac(scac);
        System.out.println("InttraCompanyId = " + inttraCompanyId);
        List<Booking> bookingData = bookingDataService.searchBookingDataByInttraCompanyId(billOfLadingNumber, inttraCompanyId, source);
        List<Si> siData = siDataService.searchSiDataByInttraCompanyId(billOfLadingNumber, inttraCompanyId, source);
        return buildShipment(billOfLadingNumber, scac, source, bookingData, siData);
    }

    private Shipment buildShipment(String billOfLadingNumber, String scac, String source, List<Booking> bookingData, List<Si> siData) {
        Shipment shipment = RestMapper.mapBaseShipmentAttributes(billOfLadingNumber, source, scac);
        setBookingResults(bookingData, shipment);
        setSiResults(siData, shipment);
        return shipment;
    }

    private void setSiResults(List<Si> siData, Shipment shipment) {
        if (siData != null) {
            shipment.setSi(siData);
        } else {
            shipment.setSi(Collections.emptyList());
        }
    }

    private void setBookingResults(List<Booking> bookingData, Shipment shipment) {
        if (bookingData != null && !bookingData.isEmpty()) {
            shipment.setBooking(bookingData);
        } else {
            shipment.setBooking(Collections.emptyList());
        }
    }

}
