package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleDataResponse;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;


/**
 * handles data extraction from hamburg sud schedule data
 *
 */
public class HamburgSudScheduleTranslator implements ScheduleTranslator<Map<String, Object>> {

    @Override
    public String getScac(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getCarrierName(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getServiceName(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getVesselName(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getVoyageNumber(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getImoNumber(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getOriginUnloc(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getOriginCountry(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getOriginCityName(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getOriginSubdivision(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getOriginTerminal(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getDestinationUnloc(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getDestinationCountry(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getDestinationSubdivision(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getDestinationCityName(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getDestinationTerminal(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public ZonedDateTime getOriginDepartureDate(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public ZonedDateTime getDestinationArrivalDate(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public ZonedDateTime getTerminalCutoff(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public ZonedDateTime getBkCutoff(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public ZonedDateTime getSiCutoff(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public ZonedDateTime getHazBkCutoff(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public ZonedDateTime getVgmCutoff(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public ZonedDateTime getReeferCutoff(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public Integer getTotalDuration(Map<String, Object> pointToPoint) {
        Map<String, Object> routingAttributes = FunctionUtils.extractMapAttributes().apply(pointToPoint, HamburgSudScheduleDataResponse.ROUTING.getAttribute());
        String commercialTransitTime = FunctionUtils.extractSingleMapAttribute().apply(routingAttributes, HamburgSudScheduleDataResponse.COMMERCIAL_TRANSIT_TIME.getAttribute());
        if(commercialTransitTime != null) {
            return Integer.parseInt(commercialTransitTime);
        }
        return null;
    }
    
    @Override
    public String getScheduleType(Map<String, Object> pointToPoint) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public List<Map<String, Object>> getTransportLegs(Map<String, Object> pointToPoint) {
        if(FunctionUtils.mapContainsKey(pointToPoint, HamburgSudScheduleDataResponse.LEG.getAttribute())) {
            return (ArrayList<Map<String, Object>>) pointToPoint.get(HamburgSudScheduleDataResponse.LEG.getAttribute());
        }
        return Collections.emptyList();
    }

    @Override
    public TransportLegTranslator getTransportLegTranslator() {
        return new HamburgSudTransportLegTranslator();
    }
}
