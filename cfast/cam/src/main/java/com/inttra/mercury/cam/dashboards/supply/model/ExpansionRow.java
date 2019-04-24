package com.inttra.mercury.cam.dashboards.supply.model;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@EqualsAndHashCode
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpansionRow implements BookingEventHandler {
    private DerivedFrom derivedFrom;
    private String forecastId;
    private String supplyId;
    private String allocationId;
    private String bookingRequestId;

    private CustomerUnit customer;
    private Seaport portOfLoad;
    private Seaport portOfDischarge;
    private float fulfilledTeu;
    private int bookedTeu;
    private List<Booked> bookings;
    private SupplyBy supplyBy;
    private Seaport supplyPortOfLoad;
    private List<Seaport> portOfLoadEquivalence;

    @Override
    public void onRequestAccepted(BookingEvent.RequestAccepted requestAccepted) {
        customer = requestAccepted.getConsignee() != null ? requestAccepted.getConsignee() : requestAccepted.getConsignor();
        portOfLoad = requestAccepted.getPortOfLoad();
        portOfDischarge = requestAccepted.getPortOfDischarge();
    }

    public void populatePortsOfEquivalence(Map<Integer, Geography> locationToGeography) {
        if (portOfLoad != null && locationToGeography.get(portOfLoad.getLocationId()) != null) {
            Geography geography = locationToGeography.get(portOfLoad.getLocationId());
            if (geography != null && geography.getPortsOfEquivalence() != null) {
                portOfLoadEquivalence = geography.getPortsOfEquivalence().stream()
                        .map(Seaport::new)
                        .collect(Collectors.toList());
            }
        }
    }

    public enum DerivedFrom {
        FORECAST,
        BOOKING
    }
}
