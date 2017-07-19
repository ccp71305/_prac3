package com.inttra.mercury.oceanschedules.translator;

import java.time.ZonedDateTime;

/**
 * translator interface to map carrier transport leg data to internal
 * representation
 *
 * @param <T> object type for transport leg data needed to be translated from
 */
public interface TransportLegTranslator<T> {

    public Integer getSequence(T object);

    public String getTransportId(T object);

    public String getServiceName(T object);

    public String getTransportType(T object);

    public String getTransportName(T object);

    public String getConveyanceNumber(T object);

    public String getDepartureUnloc(T object);

    public String getDepartureCityName(T object);

    public String getDepartureCountry(T object);

    public String getDepartureSubdivision(T object);

    public String getDepartureTerminal(T object);

    public ZonedDateTime getDepartureDate(T object);

    public String getArrivalUnloc(T object);

    public String getArrivalCityName(T object);

    public String getArrivalCountry(T object);

    public String getArrivalSubdivision(T object);

    public String getArrivalTerminal(T object);

    public ZonedDateTime getArrivalDate(T object);

    public String getTransshipmentIndicator(T object);

    public Integer getTransitDuration(T object);
}
