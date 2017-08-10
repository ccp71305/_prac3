package com.inttra.mercury.oceanschedules.translator;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * translator interface to map carrier schedule data to internal representation
 *
 * @param <T> object type for schedule data needed to be translated from
 */
public interface ScheduleTranslator<T> {

    public String getScac(T object);

    public String getCarrierName(T object);

    public String getServiceName(T object);

    public String getVesselName(T object);

    public String getVoyageNumber(T object);

    public String getImoNumber(T object);

    public String getOriginUnloc(T object);

    public String getOriginCountry(T object);

    public String getOriginCityName(T object);

    public String getOriginSubdivision(T object);

    public String getOriginTerminal(T object);

    public String getDestinationUnloc(T object);

    public String getDestinationCountry(T object);

    public String getDestinationSubdivision(T object);

    public String getDestinationCityName(T object);

    public String getDestinationTerminal(T object);

    public ZonedDateTime getOriginDepartureDate(T object);

    public ZonedDateTime getDestinationArrivalDate(T object);

    public ZonedDateTime getEstimatedTerminalCutoff(T object);

    public ZonedDateTime getTerminalCutoff(T object);

    public ZonedDateTime getBkCutoff(T object);

    public ZonedDateTime getSiCutoff(T object);

    public ZonedDateTime getHazBkCutoff(T object);

    public ZonedDateTime getVgmCutoff(T object);

    public ZonedDateTime getReeferCutoff(T object);

    public Integer getTotalDuration(T object);
    
    public String getScheduleType(T object);

    public List<T> getTransportLegs(T object);

    public TransportLegTranslator getTransportLegTranslator();

}
