package com.inttra.mercury.oceanschedules.translator;

import java.time.ZonedDateTime;
import java.util.Map;


/**
 * handles data extraction from elastic-search transport leg data
 *
 */
public class DefaultTransportLegTranslator implements TransportLegTranslator<Map> {

    @Override
    public int getSequence(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getTransportId(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getServiceName(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getTransportType(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getTranportName(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getConveyanceNumber(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureUnloc(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureCityName(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureCountry(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureSubdivision(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getDepartureTerminal(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ZonedDateTime getDepartureDate(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalUnloc(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalCityName(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalCountry(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalSubdivision(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getArrivalTerminal(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ZonedDateTime getArrivalDate(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getTransshipmentIndicator(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public String getTransitDuration(Map object) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
