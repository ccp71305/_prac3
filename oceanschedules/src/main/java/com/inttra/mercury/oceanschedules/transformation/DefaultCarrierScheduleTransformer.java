package com.inttra.mercury.oceanschedules.transformation;

import com.inttra.mercury.oceanschedules.rto.ScheduleRTO;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Transforms the default inttra schedule data response to the scheduleRTO payload
 *
 */
public class DefaultCarrierScheduleTransformer {

    public DefaultCarrierScheduleTransformer() { };
    
    public static List<ScheduleRTO> transformDefaultCarrierSchedules(List<Map> scheduleResults) {
        if(null != scheduleResults && !scheduleResults.isEmpty()) {   
            List<ScheduleRTO> schedules = new ArrayList<>();
            scheduleResults.stream().filter(Objects::nonNull).forEach((Map schedule) -> {
                ScheduleRTO scheduleRTO = new ScheduleRTO();
                if (null != schedule.get("scac")) {
                    scheduleRTO.setScac(schedule.get("scac").toString());
                }
                scheduleRTO.setCarrierName("HamBurg Sud");
                scheduleRTO.setServiceName("NEUATL2");
                scheduleRTO.setVesselName("MSC Minnow");
                scheduleRTO.setVoyageNumber("035E");
                
                scheduleRTO.setOriginDepartureDate(ZonedDateTime.now());
                scheduleRTO.setOriginUnloc("NYC");
                scheduleRTO.setOriginCityname("New York");
                scheduleRTO.setOriginCountry("United States");
                scheduleRTO.setOriginSubdivision("");
                scheduleRTO.setOriginTerminal("APM Terminal");
                scheduleRTO.setTerminalCutoff(ZonedDateTime.now());
                
                scheduleRTO.setDestinationArrivalDate(ZonedDateTime.now());
                scheduleRTO.setDestinationUnloc("VAL");
                scheduleRTO.setDestinationCityname("Valencia");
                scheduleRTO.setDestinationCountry("Spain");
                scheduleRTO.setDestinationSubdivision("");
                scheduleRTO.setDestinationTerminal("MSC Terminal Valencia");
                scheduleRTO.setTotalDuration(22);
                
                List<TransportLeg> legs = new ArrayList<>();
                TransportLeg transportLeg = new TransportLeg();
                transportLeg.setSequence(1);
                transportLeg.setTransportType("Ocean Vessel");
                transportLeg.setTransportName("Transport 1");
                transportLeg.setConveyanceNumber("OBI1");
                transportLeg.setTransportId("Transport ID1");
                transportLeg.setServiceName("NEUATL2");
                
                transportLeg.setDepartureUnloc("NYC");
                transportLeg.setDepartureCityname("New York");
                transportLeg.setDepartureCountry("United States");
                transportLeg.setDepartureSubdivision("");
                transportLeg.setDepartureTerminal("APM Terminal");
                transportLeg.setDepartureDate(ZonedDateTime.now());
                
                transportLeg.setArrivalUnloc("NYC");
                transportLeg.setArrivalCityname("New York");
                transportLeg.setArrivalCountry("United States");
                transportLeg.setArrivalSubdivision("");
                transportLeg.setArrivalTerminal("APM Terminal");
                transportLeg.setArrivalDate(ZonedDateTime.now());
                
                transportLeg.setTransitDuration(11);
                transportLeg.setTransshipmentIndicator("y");
                
                legs.add(transportLeg);
                legs.add(transportLeg);
                legs.add(transportLeg);
                scheduleRTO.setLegs(legs);
                schedules.add(scheduleRTO);
            });
            return schedules;
        } else {
            return null;
        }
    }
}
