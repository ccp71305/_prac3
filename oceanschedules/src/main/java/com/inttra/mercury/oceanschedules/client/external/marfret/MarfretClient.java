package com.inttra.mercury.oceanschedules.client.external.marfret;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.marfret.model.MarfretResponse;
import com.inttra.mercury.oceanschedules.client.external.marfret.model.MarfretSchedule;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.LINER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.OCEAN_VESSEL;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCHEDULE_REQUEST_DATE_FORMATTER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.TRANSSHIPMENT;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.parseDate;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.stringToInteger;

@Singleton
@Slf4j
public class MarfretClient extends ExternalClient<Object, MarfretResponse> {
    private static final String MF_API_KEY = "mf";
    private static final GenericType<MarfretResponse> responseType = new GenericType<MarfretResponse>(){};

    private static final String MF_RESPONSE_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final DateTimeFormatter MF_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern(MF_RESPONSE_DATE_PATTERN);

    private static final String MF_SCAC = "MFUS";
    private static final String ORIGIN_DATE_TYPE = MF_SCAC + " Origin Departure Date";
    private static final String DESTINATION_DATE_TYPE = MF_SCAC + " Destination Arrival Date";
    private static final String TERMINAL_CUTOFF_DATE_TYPE = MF_SCAC + " Terminal Cutoff Date";
    private static final String BK_CUTOFF_DATE_TYPE = MF_SCAC + " Booking Cutoff Date";
    private static final String SI_CUTOFF_DATE_TYPE = MF_SCAC + " SI Cutoff Date";
    private static final String HZ_BK_CUTOFF_DATE_TYPE = MF_SCAC + " Hazardous BK Cutoff Date";
    private static final String VGM_CUTOFF_DATE_TYPE = MF_SCAC + " VGM Cutoff Date";
    private static final String REEFER_CUTOFF_DATE_TYPE = MF_SCAC + " Reefer Cutoff Date";
    private static final String LEG_DEPARTURE_DATE_TYPE = MF_SCAC + " Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = MF_SCAC + " Leg Arrival Date";


    private static final String MF_REQUEST_DATE_FORMAT = "yyyy-MM-dd";
    private static final DateTimeFormatter MF_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern(MF_REQUEST_DATE_FORMAT);
    private static final String MF_ORIGIN_PORT_KEY = "originPort";
    private static final String MF_DESTINATION_PORT_KEY = "destinationPort";
    private static final String MF_SEARCH_DATE_KEY = "searchDate";
    private static final String MF_SEARCH_DATE_TYPE_KEY = "searchDateType";
    private static final String MF_WEEKS_OUT_KEY = "weeksOut";
    private static final String MF_SCAC_KEY = "scacs";


    @Inject
    public MarfretClient(@Named(MF_API_KEY) ExternalServiceDefinition externalServiceDefinition,
                         CommonClient client,
                         ElasticSearchClient elasticSearchClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
    }

    @Override
    protected MarfretResponse getCarrierResponse(Map<String, Object> requestQueryParams, GenericType<MarfretResponse> responseType) {
        MultivaluedMap<String, Object> carrierQueryParams = mapInputQueryParamsToCarrierRequestQueryParams(requestQueryParams);
        MultivaluedMap<String, Object> mergedCarrierQueryParams = combineCarrierAndRequestedParams(carrierQueryParams);
        try {
            return client.postWithQueryParam(
                    externalServiceDefinition.getUri(),
                    mergedCarrierQueryParams,
                    null,
                    externalServiceDefinition.getRetry(),
                    defaultHeaders,
                    responseType);
        } catch (Exception e) {
            log.error("Call to {} failed with input {}", externalServiceDefinition.getUri(), mergedCarrierQueryParams, e);
        }
        return null;
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> mfRequest = new MultivaluedHashMap<>();
        mfRequest.add(MF_ORIGIN_PORT_KEY, inputQueryParam.get(ORIGIN_PORT));
        mfRequest.add(MF_DESTINATION_PORT_KEY, inputQueryParam.get(DESTINATION_PORT));
        mfRequest.add(MF_SCAC_KEY, inputQueryParam.get(SCACS));
        mfRequest.add( MF_WEEKS_OUT_KEY, inputQueryParam.get(SharedConstants.WEEKS_OUT));
        mfRequest.add( MF_SEARCH_DATE_TYPE_KEY, inputQueryParam.get(SharedConstants.SEARCH_DATE_TYPE));
        mfRequest.add( MF_SEARCH_DATE_KEY, getMfRequestDate(inputQueryParam));
        return mfRequest;
    }

    private String getMfRequestDate(Map<String, Object> inputQueryParam) {
        LocalDate startDate = LocalDate.parse((String)inputQueryParam.get(SEARCH_DATE), SCHEDULE_REQUEST_DATE_FORMATTER);
        return startDate.format(MF_REQUEST_DATE_FORMATTER);
    }

    @Override
    protected GenericType<MarfretResponse> getResponseType() {
        return responseType;
    }


    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(MarfretResponse carrierResponse) {
        if (carrierResponse == null) {
            return Collections.emptyList();
        }
        List<MarfretSchedule> marfretSchedules = mergeSchedule(carrierResponse);
        if (marfretSchedules.isEmpty()) {
            return Collections.emptyList();
        }
        return marfretSchedules
                .parallelStream()
                .map(this::createInttraSchedule)
                .collect(Collectors.toList());
    }

    private List<MarfretSchedule> mergeSchedule(MarfretResponse response) {
        List<MarfretSchedule> marfretSchedules = new ArrayList<>();
        List<MarfretSchedule> directs = response.getDirect();
        if (directs != null && !directs.isEmpty()) {
            marfretSchedules.addAll(directs);
        }

        List<MarfretSchedule> transshipments = response.getTransshipment();
        if (transshipments != null && !transshipments.isEmpty()) {
            marfretSchedules.addAll(transshipments);
        }
        return marfretSchedules;
    }

    private InttraSchedule createInttraSchedule(MarfretSchedule mfSchedule) {
        InttraSchedule inttraSchedule =  InttraSchedule.builder()
                .scac(MF_SCAC)
                .serviceName(mfSchedule.getServiceName())
                .vesselName(mfSchedule.getVesselName())
                .voyageNumber(mfSchedule.getVoyageNumber())
                .imoNumber(mfSchedule.getImoNumber())

                .originUnloc(mfSchedule.getOriginUnloc())
                .originTerminal(mfSchedule.getOriginTerminal())
                .originDepartureDate(parseDate(ORIGIN_DATE_TYPE, mfSchedule.getOriginDepartureDate(), MF_RESPONSE_DATE_FORMATTER))

                .destinationUnloc(mfSchedule.getDestinationUnloc())
                .destinationTerminal(mfSchedule.getDestinationTerminal())
                .destinationArrivalDate(parseDate(DESTINATION_DATE_TYPE, mfSchedule.getDestinationArrivalDate(), MF_RESPONSE_DATE_FORMATTER))

                .terminalCutoff(parseDate(TERMINAL_CUTOFF_DATE_TYPE, mfSchedule.getTerminalCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .bkCutoff(parseDate(BK_CUTOFF_DATE_TYPE, mfSchedule.getBkCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .siCutoff(parseDate(SI_CUTOFF_DATE_TYPE, mfSchedule.getSiCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .hazBkCutoff(parseDate(HZ_BK_CUTOFF_DATE_TYPE, mfSchedule.getHazBkCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .vgmCutoff(parseDate(VGM_CUTOFF_DATE_TYPE, mfSchedule.getVgmCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .reeferCutoff(parseDate(REEFER_CUTOFF_DATE_TYPE, mfSchedule.getReeferCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .totalDuration(mfSchedule.getTotalDuration())
                .legs(createlegs(mfSchedule))
                .build();
        if (inttraSchedule.getLegs() == null || inttraSchedule.getLegs().size() == 1) {
            inttraSchedule.setScheduleType(DIRECT);
            inttraSchedule.setLegs(null);
        } else {
            inttraSchedule.setScheduleType(TRANSSHIPMENT);
        }
        return inttraSchedule;
    }
    
    private List<InttraLeg> createlegs(MarfretSchedule mfSchedule) {
        if (mfSchedule.getLegs() == null) {
            return null;
        }
        return mfSchedule.getLegs()
                .stream()
                .map(mfLeg ->{
                    return InttraLeg.builder()
                            .sequence(mfLeg.getSequence())
                            .transportID(mfLeg.getTransportID())
                            .serviceName(mfLeg.getServiceName())
                            .transportType(OCEAN_VESSEL.equalsIgnoreCase(mfLeg.getTransportType())?LINER:mfLeg.getTransportType())
                            .transportName(mfLeg.getTransportName())
                            .conveyanceNumber(mfLeg.getConveyanceNumber())
                            .departureUnloc(mfLeg.getDepartureUnloc())
                            .departureTerminal(mfLeg.getDepartureTerminal())
                            .departureDate(parseDate(LEG_DEPARTURE_DATE_TYPE, mfLeg.getDepartureDate(), MF_RESPONSE_DATE_FORMATTER))
                            .arrivalUnloc(mfLeg.getArrivalUnloc())
                            .arrivalTerminal(mfLeg.getArrivalTerminal())
                            .arrivalDate(parseDate(LEG_ARRIVAL_DATE_TYPE, mfLeg.getArrivalDate(), MF_RESPONSE_DATE_FORMATTER))
                            .transshipmentIndicator(mfLeg.getSequence() != 1)
                            .transitDuration(stringToInteger(mfLeg.getTransitDuration()))
                            .build();
                })
                .collect(Collectors.toList());
    }

}
