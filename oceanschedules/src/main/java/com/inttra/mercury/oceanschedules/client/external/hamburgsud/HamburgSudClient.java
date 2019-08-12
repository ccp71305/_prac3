package com.inttra.mercury.oceanschedules.client.external.hamburgsud;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.model.HsLeg;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.model.HsPort;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.model.HsProduct;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.model.HsRouting;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.model.HsSchedule;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.model.HsVessel;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import com.inttra.mercury.oceanschedules.util.SharedUtil;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT_ONLY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.LINER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCHEDULE_REQUEST_DATE_FORMATTER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.TRANSSHIPMENT;

/**
 * Manages submitting requests to HS Schedule API and converting responses to INTTRA Schedules
 */
@Singleton
@Slf4j
public class HamburgSudClient extends ExternalClient<String> {
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String HS_API_KEY = "hs";
    private static final GenericType<String> responseType = new GenericType<String>(){};
    private static final String HS_REQUEST_DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    private static final DateTimeFormatter HS_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern(HS_REQUEST_DATE_PATTERN);
    private static final String HS_RESPONSE_DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss[xxx]['Z']";
    private static final DateTimeFormatter HS_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern(HS_RESPONSE_DATE_PATTERN);
    private static final String HS_TERMINAL_CUTOFF_DATE_TYPE = "Hamburg Sud Terminal Cutoff Date";

    // Request Parameters
    private static final String HS_REQUEST_FROM = "from";
    private static final String HS_REQUEST_TO = "to";
    private static final String HS_REQUEST_SEARCH_DATE = "searchDate";
    private static final String HS_REQUEST_DATE_QUALIFIER = "dateQualifier";
    private static final String HS_REQUEST_EQUIPMENT_TYPE = "equipmentType";
    private static final String HS_REQUEST_CARGO_TYPE = "cargoType";
    private static final String HS_REQUEST_LIMIT = "limit";
    private static final String HS_REQUEST_DIRECT_ONLY = "directOnly";
    private static final String HS_REQUEST_SCAC = "scac";

    // Request Parameter Values
    private enum HS_DATE_QUALIFIERS_VALUE {
        earliestDeparture, latestArrival;
    }
    private static final String HS_DEFAULT_REQUEST_EQUIPMENT_TYPE = "GeneralPurpose";
    private static final String HS_DEFAULT_REQUEST_CARGO_TYPE = "General";
    private static final int HS_DEFAULT_REQUEST_RESULT_LIMIT = 20;

    // Date types
    private static final String HS_DEPARTURE_DATE_TYPE = "Hamburg Sud From Departure Date (Local)";
    private static final String HS_ARRIVAL_DATE_TYPE = "Hamburg Sud To Arrival Date (Local";

    @Inject
    public HamburgSudClient(@Named(HS_API_KEY) ExternalServiceDefinition externalServiceDefinition,
                     Client client,
                     ElasticSearchClient elasticSearchClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> hsRequest = new MultivaluedHashMap<>();
        hsRequest.add(HS_REQUEST_FROM, (String) inputQueryParam.get(ORIGIN_PORT));
        hsRequest.add(HS_REQUEST_TO, (String) inputQueryParam.get(DESTINATION_PORT));
        hsRequest.add(HS_REQUEST_SEARCH_DATE, getHsRequestSearchDate(inputQueryParam));
        hsRequest.add(HS_REQUEST_DATE_QUALIFIER, getHsRequestSearchDateType(inputQueryParam));
        hsRequest.add(HS_REQUEST_EQUIPMENT_TYPE, HS_DEFAULT_REQUEST_EQUIPMENT_TYPE);
        hsRequest.add(HS_REQUEST_CARGO_TYPE, HS_DEFAULT_REQUEST_CARGO_TYPE);
        hsRequest.add(HS_REQUEST_LIMIT, HS_DEFAULT_REQUEST_RESULT_LIMIT);
        hsRequest.add(HS_REQUEST_DIRECT_ONLY, (Boolean) inputQueryParam.getOrDefault(DIRECT_ONLY, Boolean.FALSE));
        hsRequest.add(HS_REQUEST_SCAC, (String) inputQueryParam.get(SCACS));
        return hsRequest;
    }

    private String getHsRequestSearchDate(Map<String, Object> inputQueryParam) {
        String searchDateStr = (String) inputQueryParam.get(SEARCH_DATE);
        LocalDate searchDate = LocalDate.parse(searchDateStr, SCHEDULE_REQUEST_DATE_FORMATTER);
        return searchDate.atStartOfDay().format(HS_REQUEST_DATE_FORMATTER);
    }

    private String getHsRequestSearchDateType(Map<String, Object> inputQueryParam) {
        String searchDateType = (String) inputQueryParam.get(SEARCH_DATE_TYPE);
        if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase(searchDateType)) {
            return HS_DATE_QUALIFIERS_VALUE.earliestDeparture.name();
        } else {
            return HS_DATE_QUALIFIERS_VALUE.latestArrival.name();
        }
    }

    @Override
    protected GenericType<String> getResponseType() {
        return responseType;
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(String carrierResponse) {
        if (Strings.isNullOrEmpty(carrierResponse)) {
            return Collections.emptyList();
        }
        List<HsSchedule> hsSchedules = mapStringToHsSchedules(carrierResponse);
        return hsSchedules
                .parallelStream()
                .map(this::createInttraSchedule)
                .collect(Collectors.toList());
    }

    private InttraSchedule createInttraSchedule(HsSchedule hsSchedule) {
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac(getScac(hsSchedule));
        schedule.setTerminalCutoff( getTerminalCutoff(hsSchedule) );
        schedule.setTotalDuration( getCommercialDuration(hsSchedule) );
        schedule.setLegs(createInttraLegList(hsSchedule));

        setInttraScheduleOriginDetails(schedule);
        setInttraScheduleDestinationDetails(schedule);
        setInttraScheduleVesselDetails(schedule);

        setInttraScheduleScheduleType(schedule);
        return schedule;
    }

    private String getScac(HsSchedule hsSchedule) {
        HsProduct product = hsSchedule.getProducts();
        if (product != null && product.getScac() != null && !product.getScac().isEmpty()) {
            return product.getScac().get(0);
        }
        log.warn("HS API did not return a SCAC code");
        return null;
    }

    private LocalDateTime getTerminalCutoff(HsSchedule hsSchedule) {
        List<HsLeg> hsLegs = hsSchedule.getLeg();
        if (hsLegs != null && hsLegs.size() > 0) {
            HsLeg firstLeg = hsLegs.get(0);
            return SharedUtil.parseDate(HS_TERMINAL_CUTOFF_DATE_TYPE, firstLeg.getCargoCutOffLT(), HS_RESPONSE_DATE_FORMATTER);
        }
        return null;
    }

    // Create Inttra Legs, by combining ports pairs with the same vessel
    private List<InttraLeg> createInttraLegList(HsSchedule hsSchedule) {
        List<HsLeg> hsLegs = getHsLegs(hsSchedule);
        if (hsLegs.isEmpty()) {
            return null;
        }

        List<InttraLeg> inttraLegs = new ArrayList<>();
        AtomicInteger legSequence = new AtomicInteger(0);
        // Convert first leg from HS into an INTTRA Leg
        inttraLegs.add( createInttraLeg(hsLegs.remove(0),  legSequence));

        // Now add each leg of HS to INTTRA, reducing (as noted below) if needed.
        // Vessel 1 has A -> B, B -> C, reduces to A -> C
        for (HsLeg hsLeg : hsLegs) {
            InttraLeg currentLeg = inttraLegs.get(inttraLegs.size()-1);
            InttraLeg nextLeg = createInttraLeg(hsLeg,  legSequence);
            // For vessels only, reduce A->B, B->C to A->C
            if (LINER.equalsIgnoreCase(currentLeg.getTransportType()) &&
                    LINER.equalsIgnoreCase(nextLeg.getTransportType()) &&
                    Strings.nullToEmpty(nextLeg.getTransportName()).equalsIgnoreCase(Strings.nullToEmpty(currentLeg.getTransportName()))) {
                currentLeg.setArrivalUnloc(nextLeg.getArrivalUnloc());
                currentLeg.setArrivalTerminal(nextLeg.getArrivalTerminal());
                currentLeg.setArrivalDate(nextLeg.getArrivalDate());
                legSequence.set(currentLeg.getSequence());
            } else {
                if (!LINER.equalsIgnoreCase(nextLeg.getTransportType())) {
                    nextLeg.setTransshipmentIndicator(Boolean.FALSE);
                }
                inttraLegs.add(nextLeg);
            }
        }
        return inttraLegs;
    }

    private List<HsLeg> getHsLegs(HsSchedule hsSchedule) {
        List<HsLeg> hsLegs = hsSchedule.getLeg();
        if (hsLegs == null || hsLegs.isEmpty()) {
            log.warn("HS API did not return any port pairs");
            return Collections.emptyList();
        }
        return hsLegs;
    }

    private InttraLeg createInttraLeg(HsLeg hsLeg, AtomicInteger legSequence ) {
        InttraLeg inttraLeg = new InttraLeg();
        setInttraLegSequenceDetails(legSequence, inttraLeg);
        setInttraLegTransportDetails(hsLeg, inttraLeg);
        setInttraLegOriginDetails(hsLeg, inttraLeg);
        setInttraLegDestinationDetails(hsLeg, inttraLeg);
        return inttraLeg;
    }

    private void setInttraLegSequenceDetails(AtomicInteger legSequence, InttraLeg inttraLeg) {
        inttraLeg.setSequence(legSequence.incrementAndGet());
        if (inttraLeg.getSequence() > 1) {
            inttraLeg.setTransshipmentIndicator(true);
        } else {
            inttraLeg.setTransshipmentIndicator(false);
        }
    }

    private void setInttraLegTransportDetails(HsLeg hsLeg, InttraLeg inttraLeg) {
        inttraLeg.setTransportType(hsLeg.getTransportMode());
        HsVessel vessel = hsLeg.getVessel();
        if (vessel != null) {
            inttraLeg.setTransportName(vessel.getName());
            inttraLeg.setTransportID(vessel.getImo());
            inttraLeg.setConveyanceNumber(vessel.getVoyage());
        } else {
            inttraLeg.setTransportName(hsLeg.getTransportMode());
        }
    }

    private void setInttraLegOriginDetails(HsLeg hsLeg, InttraLeg inttraLeg) {
        HsPort fromPort = hsLeg.getFrom();
        if (fromPort != null) {
            inttraLeg.setDepartureUnloc(fromPort.getUnlocode());
            inttraLeg.setDepartureTerminal(fromPort.getFacilityName());
        }
        inttraLeg.setDepartureDate(SharedUtil.parseDate(HS_DEPARTURE_DATE_TYPE, hsLeg.getExpectedDepartureLT(), HS_RESPONSE_DATE_FORMATTER));
    }

    private void setInttraLegDestinationDetails(HsLeg hsLeg, InttraLeg inttraLeg) {
        HsPort toPort = hsLeg.getTo();
        if (toPort != null) {
            inttraLeg.setArrivalUnloc(toPort.getUnlocode());
            inttraLeg.setArrivalTerminal(toPort.getFacilityName());
        }
        inttraLeg.setArrivalDate(SharedUtil.parseDate(HS_ARRIVAL_DATE_TYPE, hsLeg.getExpectedArrivalLT(), HS_RESPONSE_DATE_FORMATTER));
    }

    private void setInttraScheduleOriginDetails(InttraSchedule schedule ) {
        List<InttraLeg> legs = schedule.getLegs();
        if (legs.size() > 0) {
            InttraLeg firstLeg = legs.get(0);
            schedule.setOriginUnloc(firstLeg.getDepartureUnloc());
            schedule.setOriginTerminal(firstLeg.getDepartureTerminal());
            schedule.setOriginDepartureDate(firstLeg.getDepartureDate());
        }
    }

    private void setInttraScheduleDestinationDetails(InttraSchedule schedule ) {
        List<InttraLeg> legs = schedule.getLegs();
        if (legs.size() > 0) {
            InttraLeg lastLeg = legs.get(legs.size() - 1);
            schedule.setDestinationUnloc(lastLeg.getArrivalUnloc());
            schedule.setDestinationTerminal(lastLeg.getArrivalTerminal());
            schedule.setDestinationArrivalDate(lastLeg.getArrivalDate());
        }
    }

    private void setInttraScheduleVesselDetails(InttraSchedule schedule) {
        InttraLeg firstLinerLeg = schedule
                .getLegs()
                .stream()
                .filter(inttraLeg -> LINER.equalsIgnoreCase(inttraLeg.getTransportType()))
                .findFirst()
                .orElse(null);

        if (firstLinerLeg != null) {
            schedule.setVesselName( firstLinerLeg.getTransportName() );
            schedule.setVoyageNumber( firstLinerLeg.getConveyanceNumber() );
            schedule.setImoNumber( firstLinerLeg.getTransportID() );
        }
    }

    private Integer getCommercialDuration(HsSchedule hsSchedule) {
        HsRouting routing = hsSchedule.getRouting();
        if (routing != null) {
            return routing.getCommercialTransitTime();
        }
        log.warn("HS API did not return a Commercial Transit Time, Calculating duration");
        return null;
    }

    private void setInttraScheduleScheduleType(InttraSchedule schedule) {
        long vesselLegCount = schedule.getLegs().stream().filter(inttraLeg -> LINER.equalsIgnoreCase(inttraLeg.getTransportType())).count();
        if (vesselLegCount > 1) {
            schedule.setScheduleType(TRANSSHIPMENT);
        } else {
            schedule.setScheduleType(DIRECT);
            if (schedule.getLegs().size() <= 1){
                schedule.setLegs(null);
            }
        }
    }

    private List<HsSchedule> mapStringToHsSchedules(String stringResponseFromCarrier) {
        List<HsSchedule> hsSchedules = new ArrayList<>();
        try {
            if (stringResponseFromCarrier.startsWith("[")) {
                hsSchedules.addAll(mapper.readValue(stringResponseFromCarrier, new TypeReference<List<HsSchedule>>() {}));
            } else {
                hsSchedules.add(mapper.readValue(stringResponseFromCarrier, new TypeReference<HsSchedule>() {}));
            }
        } catch (IOException e) {
            log.error("Could not parse string to HsSchedule(s) ", e);
        }
        return hsSchedules;
    }
}
