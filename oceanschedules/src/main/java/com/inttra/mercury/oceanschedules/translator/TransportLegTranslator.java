package com.inttra.mercury.oceanschedules.translator;

import java.time.ZonedDateTime;

/**
 * translator interface to map carrier transport leg data to internal
 * representation
 *
 */
public interface TransportLegTranslator {

    public int getSequence();

    public String getTransportid();

    public String getServicename();

    public String getTransportType();

    public String getTranportName();

    public String getConveyanceNumber();

    public String getDepartureUnloc();

    public String getDepartureCityName();

    public String getDepartureCountry();

    public String getDepartureSubdivision();

    public String getDepartureTerminal();

    public ZonedDateTime getDepartureDate();

    public String getArrivalUnloc();

    public String getArrivalCityName();

    public String getArrivalCountry();

    public String getArrivalSubdivision();

    public String getArrivalTerminal();

    public ZonedDateTime getArrivalDate();

    public String getTransshipmentIndicator();

    public String getTransitDuration();
}
