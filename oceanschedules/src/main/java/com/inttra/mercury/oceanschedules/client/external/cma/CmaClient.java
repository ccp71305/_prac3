package com.inttra.mercury.oceanschedules.client.external.cma;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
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
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.LINER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.WEEKS_OUT;

@Singleton
@Slf4j
public class CmaClient extends ExternalClient<Object, List<CmaResult>> {
    private static final GenericType<List<CmaResult>> responseType = new GenericType<List<CmaResult>>(){};
    private static final String CMA_RESPONSE_FORMAT = "yyyy-MM-dd'T'HH:mm:ssxxx";
    private static final DateTimeFormatter CMA_RESPONSE_FORMATTER = DateTimeFormatter.ofPattern(CMA_RESPONSE_FORMAT);
    private static final ImmutableMap<String, String> scacToShippingCompany =
            ImmutableMap.of(
                    "CMDU", "0001",
                    "ANNU", "0002",
                    "APLU", "0015");
    private static final ImmutableMap<String, String> shippingCompanyToScac =
            ImmutableMap.of(
                    "0001", "CMDU",
                    "0002", "ANNU",
                    "0015", "APLU");

    private static final String CMA_API_KEY = "cma";
    private static final String CMDU = "CMDU";
    private static final String CMA_ORIGIN_KEY = "portOfLoading";
    private static final String CMA_DESTINATION_KEY = "portOfDischarge";
    private static final String CMA_SHIPPING_COMPANY = "shippingCompany";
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
        cmaRequest.add(CMA_ORIGIN_KEY, inputQueryParam.get(ORIGIN_PORT));
        cmaRequest.add(CMA_DESTINATION_KEY, inputQueryParam.get(DESTINATION_PORT));
        cmaRequest.add(CMA_SHIPPING_COMPANY, scacToShippingCompany.get((String)inputQueryParam.get(SCACS)));
        setCmaRequestDate(cmaRequest, inputQueryParam);
        setCmaSearchRange(cmaRequest, inputQueryParam);
        return cmaRequest;
    }

    private void setCmaRequestDate(MultivaluedMap<String, Object> cmaRequest, Map<String, Object> inputQueryParam) {
        if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase( (String)inputQueryParam.get(SEARCH_DATE_TYPE))) {
            cmaRequest.add(CMA_SEARCH_BY_DEPARTURE, inputQueryParam.get(SEARCH_DATE));
        } else {
            cmaRequest.add(CMA_SEARCH_BY_ARRIVAL, inputQueryParam.get(SEARCH_DATE));
        }
    }

    private void setCmaSearchRange(MultivaluedMap<String, Object> cmaRequest, Map<String, Object> inputQueryParam) {
        Integer weeksOut = (Integer)inputQueryParam.get(WEEKS_OUT);
        int days = weeksOut * 7;
        int cmaDays = Math.min(days, CMA_MAX_SEARCH_DAYS);
        cmaRequest.add(CMA_SEARCH_RANGE_IN_DAYS, cmaDays);
    }

    @Override
    protected GenericType<List<CmaResult>> getResponseType() {
        return responseType;
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(List<CmaResult> carrierResponse) {
        if (carrierResponse == null || carrierResponse.isEmpty()) {
            return Collections.emptyList();
        }
        return carrierResponse
                .parallelStream()
                .map(cmaSchedule ->{
                    InttraSchedule schedule = new InttraSchedule();
                    schedule.setScac(shippingCompanyToScac.get(cmaSchedule.getShippingCompany()));
                    schedule.setTotalDuration(cmaSchedule.getTransitTime());
                    List<InttraLeg> scheduleLegs = new ArrayList<>();
                    for (int sequence = 0; sequence < cmaSchedule.getRoutingDetails().size(); sequence++) {
                        Leg cmaLeg = cmaSchedule.getRoutingDetails().get(sequence);
                        InttraLeg inttraLeg = new InttraLeg();
                        inttraLeg.setSequence(sequence+1);
                        inttraLeg.setTransitDuration(cmaLeg.getLegTransitTime());
                        setDeparture(inttraLeg, cmaLeg.getPointFrom());
                        setDestination(inttraLeg, cmaLeg.getPointTo());
                        setVessel(inttraLeg, cmaLeg);
                        setService(inttraLeg, cmaLeg);
                        setTransportMode(inttraLeg, cmaLeg);
                        setTransshipmentIndicator(schedule, sequence, inttraLeg, cmaLeg);
                        scheduleLegs.add(inttraLeg);
                    }
                    setScheduleArrivalPortAndLegs(schedule, scheduleLegs);
                    return schedule;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList())
                ;
    }

    private void setDeparture(InttraLeg inttraLeg, PortDetails origin) {
        if (origin.getPoint() != null) {
            inttraLeg.setDepartureUnloc(origin.getPoint().getCode());
        }
        if (origin.getTerminal() != null) {
            inttraLeg.setDepartureTerminal(origin.getTerminal().getName());
        }
        LocalDateTime departureDate = parseDate("departureDate", origin.getDate());
        inttraLeg.setDepartureDate(departureDate);
    }

    private void setDestination(InttraLeg inttraLeg, PortDetails destination) {
        if (destination.getPoint() != null) {
            inttraLeg.setArrivalUnloc(destination.getPoint().getCode());
        }
        if (destination.getTerminal() != null) {
            inttraLeg.setArrivalTerminal(destination.getTerminal().getName());
        }
        LocalDateTime arrivalDate = parseDate("arrivalDate", destination.getDate());
        inttraLeg.setArrivalDate(arrivalDate);
    }

    private void setVessel(InttraLeg inttraLeg, Leg cmaLeg) {
        if (cmaLeg.hasVessel()) {
            inttraLeg.setTransportName(cmaLeg.getVessel().getName());
            inttraLeg.setTransportID(cmaLeg.getVessel().getImo());
        }
        inttraLeg.setConveyanceNumber(cmaLeg.getVoyageReference());
    }

    private void setService(InttraLeg inttraLeg, Leg cmaLeg) {
        if (cmaLeg.hasService()) {
            inttraLeg.setServiceName(cmaLeg.getService().getName());
            if (Strings.isNullOrEmpty(inttraLeg.getServiceName())) {
                inttraLeg.setServiceName(cmaLeg.getService().getCode());
            }
        }
    }

    private void setTransportMode(InttraLeg inttraLeg, Leg cmaLeg) {
        if (cmaLeg.getTransportMode() == null) {
            inttraLeg.setTransportType(LINER);
        } else {
            inttraLeg.setTransportType(cmaLeg.getTransportMode());
        }
    }

    private void setTransshipmentIndicator(InttraSchedule schedule, int sequence, InttraLeg inttraLeg, Leg cmaLeg) {
        if (sequence > 0) {
            inttraLeg.setTransshipmentIndicator(true);
        } else {
            inttraLeg.setTransshipmentIndicator(false);
            schedule.setOriginUnloc(inttraLeg.getDepartureUnloc());
            schedule.setOriginTerminal(inttraLeg.getDepartureTerminal());
            schedule.setOriginDepartureDate(inttraLeg.getDepartureDate());

            String terminalCutoff  = cmaLeg.getPointFrom().getPortCutoffDate();
            if (!Strings.isNullOrEmpty(terminalCutoff)) {
                schedule.setTerminalCutoff(parseDate("terminalCutoff", terminalCutoff));
            }
            String vgmCutoff  = cmaLeg.getPointFrom().getVgmCutoffDate();
            if (!Strings.isNullOrEmpty(vgmCutoff)) {
                schedule.setVgmCutoff(parseDate("vgmCutoff", vgmCutoff));
            }
        }
    }

    private void setScheduleArrivalPortAndLegs(InttraSchedule schedule, List<InttraLeg> scheduleLegs) {
        //Set Vessel of schedule to the first Liner
        for (InttraLeg leg: scheduleLegs) {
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

    private LocalDateTime parseDate(String dateType, String cmaDateValue) {
        try {
            if (Strings.isNullOrEmpty(cmaDateValue)) {
                return null;
            }
            return LocalDateTime.parse(cmaDateValue, CMA_RESPONSE_FORMATTER);
        } catch (Exception e) {
            log.warn("Could not parse {} with date value {}, using {} format", dateType, cmaDateValue, CMA_RESPONSE_FORMAT);
            return null;
        }
    }
}
