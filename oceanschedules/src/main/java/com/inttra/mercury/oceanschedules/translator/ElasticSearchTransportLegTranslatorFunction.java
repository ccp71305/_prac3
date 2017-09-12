package com.inttra.mercury.oceanschedules.translator;

import java.time.ZonedDateTime;
import java.util.Map;

/**
 * handles data extraction from elastic-search transport leg data
 *
 */
public class ElasticSearchTransportLegTranslatorFunction extends TransportLegTranslatorFunction {

    @Override
    public Integer getSequence(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getTransportId(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getServiceName(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getTransportType(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getTransportName(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getConveyanceNumber(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureUnloc(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureCityName(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureCountry(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureSubdivision(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureTerminal(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ZonedDateTime getDepartureDate(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalUnloc(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalCityName(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalCountry(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalSubdivision(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalTerminal(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ZonedDateTime getArrivalDate(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Boolean getTransshipmentIndicator(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Integer getTransitDuration(Map leg) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
