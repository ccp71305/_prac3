package com.inttra.mercury.oceanschedules.client.external.cma;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.cma.model.CmaResult;
import com.inttra.mercury.oceanschedules.client.external.cma.model.Leg;
import com.inttra.mercury.oceanschedules.client.external.cma.model.PortDetails;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class CmaClient extends ExternalClient<List<CmaResult>> {
    private static final GenericType<List<CmaResult>> responseType = new GenericType<List<CmaResult>>(){};
    private static final DateTimeFormatter CMA_DATE_FORMAT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    private static final String CMA_API_KEY = "cma";
    private static final String LINER = "LINER";
    private static final String CMDU = "CMDU";
    private static final String REQUEST_ORIGIN_KEY = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
    private static final String REQUEST_DESTINATION_KEY = ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute();
    private static final String REQUEST_SEARCH_BY_DATE_TYPE = ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute();
    private static final String REQUEST_SEARCH_BY_DATE = ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute();
    private static final String REQUEST_WEEKS_OUT = ScheduleSearchRequiredCriteria.WEEKS_OUT.getAttribute();
    private static final String CMA_ORIGIN_KEY = "portOfLoading";
    private static final String CMA_DESTINATION_KEY = "portOfDischarge";
    private static final String CMA_SEARCH_BY_DEPARTURE = "sailingDate";
    private static final String CMA_SEARCH_BY_ARRIVAL = "arrivalDate";
    private static final String CMA_SEARCH_RANGE_IN_DAYS = "searchRange";
    private static final Integer CMA_MAX_SEARCH_DAYS = 35;


    @Inject
    public CmaClient(@Named(CMA_API_KEY) ExternalServiceDefinition externalServiceDefinition,
                     CommonClient client,
                     ElasticSearchClient elasticSearchClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> cmaRequest = new MultivaluedHashMap<>();
        cmaRequest.add(CMA_ORIGIN_KEY, inputQueryParam.get(REQUEST_ORIGIN_KEY));
        cmaRequest.add(CMA_DESTINATION_KEY, inputQueryParam.get(REQUEST_DESTINATION_KEY));
        setCmaRequestDate(cmaRequest, inputQueryParam);
        setCmaSearchRange(cmaRequest, inputQueryParam);
        return cmaRequest;
    }

    private void setCmaRequestDate(MultivaluedMap<String, Object> cmaRequest, Map<String, Object> inputQueryParam) {
        if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase( (String)inputQueryParam.get(REQUEST_SEARCH_BY_DATE_TYPE))) {
            cmaRequest.add(CMA_SEARCH_BY_DEPARTURE, inputQueryParam.get(REQUEST_SEARCH_BY_DATE));
        } else {
            cmaRequest.add(CMA_SEARCH_BY_ARRIVAL, inputQueryParam.get(REQUEST_SEARCH_BY_DATE));
        }
    }

    private void setCmaSearchRange(MultivaluedMap<String, Object> cmaRequest, Map<String, Object> inputQueryParam) {
        Integer weeksOut = (Integer)inputQueryParam.get(REQUEST_WEEKS_OUT);
        int days = weeksOut * 7;
        int cmaDays = Math.min(days, CMA_MAX_SEARCH_DAYS);
        cmaRequest.add(CMA_SEARCH_RANGE_IN_DAYS, cmaDays);
    }

    @Override
    protected GenericType<List<CmaResult>> getResponseType() {
        return responseType;
    }

    @Override
    protected List<Schedule> mapCarrierResponseToSchedules(List<CmaResult> carrierResponse) {
        return carrierResponse
                .parallelStream()
                .map(cmaSchedule ->{
                    Schedule schedule = new Schedule();
                    // TODO: Missing SCAC Code or mapping from shippingCompany to scac code
                    schedule.setScac(CMDU);
                    schedule.setTotalDuration(cmaSchedule.getTransitTime());
                    List<TransportLeg> scheduleLegs = new ArrayList<>();
                    for (int sequence = 0; sequence < cmaSchedule.getRoutingDetails().size(); sequence++) {
                        Leg cmaLeg = cmaSchedule.getRoutingDetails().get(sequence);
                        TransportLeg transportLeg = new TransportLeg();
                        transportLeg.setSequence(sequence+1);
                        transportLeg.setTransitDuration(cmaLeg.getLegTransitTime());
                        setDeparture(transportLeg, cmaLeg.getPointFrom());
                        setDestination(transportLeg, cmaLeg.getPointTo());
                        setVessel(transportLeg, cmaLeg);
                        setService(transportLeg, cmaLeg);
                        setTransportMode(transportLeg, cmaLeg);
                        setTransshipmentIndicator(schedule, sequence, transportLeg, cmaLeg);
                        scheduleLegs.add(transportLeg);
                    }
                    setScheduleArrivalPortAndLegs(schedule, scheduleLegs);
                    return schedule;
                })
                .collect(Collectors.toList())
                ;
    }

    private void setDeparture(TransportLeg transportLeg, PortDetails origin) {
        if (origin.getPoint() != null) {
            transportLeg.setDepartureUnloc(origin.getPoint().getCode());
        }
        if (origin.getTerminal() != null) {
            transportLeg.setDepartureTerminal(origin.getTerminal().getName());
        }
        //TODO: Need to review how timezones are addressed. OS datetime should not have timezones
        //Treat localtime as UTC
        String departureDate = origin.getDate();
        transportLeg.setDepartureDate(parseDate(departureDate));
    }

    private void setDestination(TransportLeg transportLeg, PortDetails destination) {
        if (destination.getPoint() != null) {
            transportLeg.setArrivalUnloc(destination.getPoint().getCode());
        }
        if (destination.getTerminal() != null) {
            transportLeg.setArrivalTerminal(destination.getTerminal().getName());
        }
        String arrivalDate = destination.getDate();
        transportLeg.setArrivalDate(parseDate(arrivalDate));
    }

    private void setVessel(TransportLeg transportLeg, Leg cmaLeg) {
        if (cmaLeg.hasVessel()) {
            transportLeg.setTransportName(cmaLeg.getVessel().getName());
            transportLeg.setTransportID(cmaLeg.getVessel().getImo());
        }
        transportLeg.setConveyanceNumber(cmaLeg.getVoyageReference());
    }

    private void setService(TransportLeg transportLeg, Leg cmaLeg) {
        if (cmaLeg.hasService()) {
            transportLeg.setServiceName(cmaLeg.getService().getName());
            if (Strings.isNullOrEmpty(transportLeg.getServiceName())) {
                transportLeg.setServiceName(cmaLeg.getService().getCode());
            }
        }
    }

    private void setTransportMode(TransportLeg transportLeg, Leg cmaLeg) {
        if (cmaLeg.getTransportMode() == null) {
            transportLeg.setTransportType(LINER);
        } else {
            transportLeg.setTransportType(cmaLeg.getTransportMode());
        }
    }

    private void setTransshipmentIndicator(Schedule schedule, int sequence, TransportLeg transportLeg, Leg cmaLeg) {
        if (sequence > 0) {
            transportLeg.setTransshipmentIndicator(true);
        } else {
            transportLeg.setTransshipmentIndicator(false);
            schedule.setOriginUnloc(transportLeg.getDepartureUnloc());
            schedule.setOriginTerminal(transportLeg.getDepartureTerminal());
            schedule.setOriginDepartureDate(transportLeg.getDepartureDate());

            String terminalCutoff  = cmaLeg.getPointFrom().getPortCutoffDate();
            if (!Strings.isNullOrEmpty(terminalCutoff)) {
                schedule.setTerminalCutoff(parseDate(terminalCutoff));
            }
            String vgmCutoff  = cmaLeg.getPointFrom().getVgmCutoffDate();
            if (!Strings.isNullOrEmpty(vgmCutoff)) {
                schedule.setVgmCutoff(parseDate(vgmCutoff));
            }
        }
    }

    private void setScheduleArrivalPortAndLegs(Schedule schedule, List<TransportLeg> scheduleLegs) {
        //Set Vessel of schedule to the first Liner
        for (TransportLeg leg: scheduleLegs) {
            if (LINER.equalsIgnoreCase(leg.getTransportType())) {
                schedule.setServiceName(leg.getServiceName());
                schedule.setVesselName(leg.getTransportName());
                schedule.setVoyageNumber(leg.getConveyanceNumber());
                schedule.setImoNumber(leg.getTransportID());
                break;
            }
        }
        int lastLeg = scheduleLegs.size() - 1;
        schedule.setDestinationUnloc(scheduleLegs.get(lastLeg).getArrivalUnloc());
        schedule.setDestinationTerminal(scheduleLegs.get(lastLeg).getArrivalTerminal());
        schedule.setDestinationArrivalDate(scheduleLegs.get(lastLeg).getArrivalDate());
        if (lastLeg > 0) {
            schedule.setLegs(scheduleLegs);
            schedule.setScheduleType("transshipment");
        } else {
            schedule.setScheduleType("direct");
        }
    }

    private ZonedDateTime parseDate(String cmaDateValue) {
        return ZonedDateTime.parse(cmaDateValue,
                CMA_DATE_FORMAT.withZone(ZoneId.of("UTC")));
    }
}
