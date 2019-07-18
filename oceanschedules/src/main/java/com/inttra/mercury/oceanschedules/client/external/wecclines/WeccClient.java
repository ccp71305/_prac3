package com.inttra.mercury.oceanschedules.client.external.wecclines;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.wecclines.model.WeccSchedule;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.LINER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCHEDULE_REQUEST_DATE_FORMATTER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.TRANSSHIPMENT;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.parseDate;

@Singleton
@Slf4j
public class WeccClient extends ExternalClient<Object, List<WeccSchedule>> {
    private static final String WECC_API_KEY = "wecc";
    private static final GenericType<List<WeccSchedule>> responseType = new GenericType<List<WeccSchedule>>(){};

    private static final String WECC_RESPONSE_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final DateTimeFormatter WECC_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern(WECC_RESPONSE_DATE_PATTERN);

    private static final String WECC_SCAC = "WECC";
    private static final String ORIGIN_DATE_TYPE = WECC_SCAC + " Origin Departure Date";
    private static final String DESTINATION_DATE_TYPE = WECC_SCAC + " Destination Arrival Date";
    private static final String TERMINAL_CUTOFF_DATE_TYPE = WECC_SCAC + " Terminal Cutoff Date";
    private static final String BK_CUTOFF_DATE_TYPE = WECC_SCAC + " Booking Cutoff Date";
    private static final String SI_CUTOFF_DATE_TYPE = WECC_SCAC + " SI Cutoff Date";
    private static final String HZ_BK_CUTOFF_DATE_TYPE = WECC_SCAC + " Hazardous BK Cutoff Date";
    private static final String VGM_CUTOFF_DATE_TYPE = WECC_SCAC + " VGM Cutoff Date";
    private static final String REEFER_CUTOFF_DATE_TYPE = WECC_SCAC + " Reefer Cutoff Date";
    private static final String LEG_DEPARTURE_DATE_TYPE = WECC_SCAC + " Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = WECC_SCAC + " Leg Arrival Date";


    private static final String WECC_REQUEST_DATE_FORMAT = "yyyy-MM-dd";
    private static final DateTimeFormatter WECC_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern(WECC_REQUEST_DATE_FORMAT);
    private static final String WECC_ORIGIN_PORT_KEY = "originPort";
    private static final String WECC_DESTINATION_PORT_KEY = "destinationPort";
    private static final String WECC_SEARCH_DATE_KEY = "searchDate";
    private static final String WECC_SEARCH_DATE_TYPE_KEY = "searchDateType";
    private static final String WECC_DURATION_KEY = "duration";
    private static final String WECC_SCAC_KEY = "scac";
    private static final String OCEAN_VESSEL = "Ocean Vessel";


    @Inject
    public WeccClient(@Named(WECC_API_KEY) ExternalServiceDefinition externalServiceDefinition,
                      CommonClient client,
                      ElasticSearchClient elasticSearchClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> weccRequest = new MultivaluedHashMap<>();
        setWeccRequestDates(weccRequest, inputQueryParam);
        weccRequest.add(WECC_ORIGIN_PORT_KEY, inputQueryParam.get(ORIGIN_PORT));
        weccRequest.add(WECC_DESTINATION_PORT_KEY, inputQueryParam.get(DESTINATION_PORT));
        weccRequest.add(WECC_SCAC_KEY, inputQueryParam.get(SCACS));
        return weccRequest;
    }

    private void setWeccRequestDates(MultivaluedMap<String, Object> weccRequest, Map<String, Object> inputQueryParam) {
        LocalDate startDate = LocalDate.parse((String)inputQueryParam.get(SEARCH_DATE), SCHEDULE_REQUEST_DATE_FORMATTER);
        weccRequest.add( WECC_SEARCH_DATE_KEY, startDate.format(WECC_REQUEST_DATE_FORMATTER));
        weccRequest.add( WECC_DURATION_KEY, inputQueryParam.get(SharedConstants.WEEKS_OUT));
        weccRequest.add( WECC_SEARCH_DATE_TYPE_KEY, inputQueryParam.get(SharedConstants.SEARCH_DATE_TYPE));
    }

    @Override
    protected GenericType<List<WeccSchedule>> getResponseType() {
        return responseType;
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(List<WeccSchedule> carrierResponse) {
        if (carrierResponse == null || carrierResponse.isEmpty()) {
            return Collections.emptyList();
        }
        return carrierResponse
                .parallelStream()
                .map(this::createInttraSchedule)
                .collect(Collectors.toList());
    }
    
    private InttraSchedule createInttraSchedule(WeccSchedule weccSchedule) {
        InttraSchedule inttraSchedule =  InttraSchedule.builder()
                .scac(WECC_SCAC)
                .serviceName(weccSchedule.getServiceName())
                .vesselName(weccSchedule.getVesselName())
                .voyageNumber(weccSchedule.getVoyageNumber())
                .imoNumber(weccSchedule.getImoNumber())

                .originUnloc(weccSchedule.getOriginUnloc())
                .originTerminal(weccSchedule.getOriginTerminal())
                .originDepartureDate(parseDate(ORIGIN_DATE_TYPE, weccSchedule.getOriginDepartureDate(), WECC_RESPONSE_DATE_FORMATTER))

                .destinationUnloc(weccSchedule.getDestinationUnloc())
                .destinationTerminal(weccSchedule.getDestinationTerminal())
                .destinationArrivalDate(parseDate(DESTINATION_DATE_TYPE, weccSchedule.getDestinationArrivalDate(), WECC_RESPONSE_DATE_FORMATTER))

                .terminalCutoff(parseDate(TERMINAL_CUTOFF_DATE_TYPE, weccSchedule.getTerminalCutoff(), WECC_RESPONSE_DATE_FORMATTER))
                .bkCutoff(parseDate(BK_CUTOFF_DATE_TYPE, weccSchedule.getBkCutoff(), WECC_RESPONSE_DATE_FORMATTER))
                .siCutoff(parseDate(SI_CUTOFF_DATE_TYPE, weccSchedule.getSiCutoff(), WECC_RESPONSE_DATE_FORMATTER))
                .hazBkCutoff(parseDate(HZ_BK_CUTOFF_DATE_TYPE, weccSchedule.getHazBkCutoff(), WECC_RESPONSE_DATE_FORMATTER))
                .vgmCutoff(parseDate(VGM_CUTOFF_DATE_TYPE, weccSchedule.getVgmCutoff(), WECC_RESPONSE_DATE_FORMATTER))
                .reeferCutoff(parseDate(REEFER_CUTOFF_DATE_TYPE, weccSchedule.getReeferCutoff(), WECC_RESPONSE_DATE_FORMATTER))
                .totalDuration(weccSchedule.getTransitDuration())
                .legs(createlegs(weccSchedule))
                .build();
        if (inttraSchedule.getLegs() == null || inttraSchedule.getLegs().size() == 1) {
            inttraSchedule.setScheduleType(DIRECT);
            inttraSchedule.setLegs(null);
        } else {
            inttraSchedule.setScheduleType(TRANSSHIPMENT);
        }
        return inttraSchedule;
    }
    
    private List<InttraLeg> createlegs(WeccSchedule weccSchedule) {
        if (weccSchedule.getLegs() == null) {
            return null;
        }
        return weccSchedule.getLegs()
                .stream()
                .map(weccLeg ->{
                    return InttraLeg.builder()
                            .sequence(weccLeg.getSequence())
                            .transportID(weccLeg.getTransportID())
                            .serviceName(weccLeg.getServiceName())
                            .transportType(OCEAN_VESSEL.equalsIgnoreCase(weccLeg.getTransportType())?LINER:weccLeg.getTransportType())
                            .transportName(weccLeg.getTransportName())
                            .conveyanceNumber(weccLeg.getConveyanceNumber())
                            .departureUnloc(weccLeg.getDepartureUnloc())
                            .departureTerminal(weccLeg.getDepartureTerminal())
                            .departureDate(parseDate(LEG_DEPARTURE_DATE_TYPE, weccLeg.getDepartureDate(), WECC_RESPONSE_DATE_FORMATTER))
                            .arrivalUnloc(weccLeg.getArrivalUnloc())
                            .arrivalTerminal(weccLeg.getArrivalTerminal())
                            .arrivalDate(parseDate(LEG_ARRIVAL_DATE_TYPE, weccLeg.getArrivalDate(), WECC_RESPONSE_DATE_FORMATTER))
                            .transshipmentIndicator(weccLeg.getSequence() != 1)
                            .transitDuration(weccLeg.getTransitDuration())
                            .build();
                })
                .collect(Collectors.toList());
    }

}
