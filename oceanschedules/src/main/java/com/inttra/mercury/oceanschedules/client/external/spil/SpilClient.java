package com.inttra.mercury.oceanschedules.client.external.spil;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.spil.model.SpilRequest;
import com.inttra.mercury.oceanschedules.client.external.spil.model.SpilResponse;
import com.inttra.mercury.oceanschedules.client.external.spil.model.SpilSchedule;
import com.inttra.mercury.oceanschedules.client.external.spil.model.SpilService;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.INTTRA;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCHEDULE_REQUEST_DATE_FORMATTER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;

@Slf4j
public class SpilClient extends ExternalClient<SpilRequest, SpilResponse> {
    private static final GenericType<SpilResponse> responseType = new GenericType<SpilResponse>(){};
    private static final String SPIL_REQUEST_DATE_FORMAT = "yyyyMMdd";
    private static final DateTimeFormatter SPIL_REQUEST_FORMATTER = DateTimeFormatter.ofPattern(SPIL_REQUEST_DATE_FORMAT);
    private static final String SPIL_RESPONSE_DATE_FORMAT = "dd/MM/yyyy HH:mm";
    private static final DateTimeFormatter SPIL_RESPONSE_FORMATTER = DateTimeFormatter.ofPattern(SPIL_RESPONSE_DATE_FORMAT);
    private static final String SPIL_RESPONSE_FORMAT = TimeAttribute.SPIL_SCHEDULE_DATE_PATTERN.getAttribute();
    private static final String SPIL_API_KEY = "spil";
    private static final String PLATFORM = "platform";
    private static final String UN_LOADPORTID = "un_loadportid";
    private static final String UN_DISCPORTID = "un_discportid";
    private static final String START_DATE = "start_date";
    private static final String END_DATE = "end_date";

    private static final String ORIGIN_DATE_TYPE = "Origin Departure Date";
    private static final String DESTINATION_DATE_TYPE = "Destination Arrival Date";
    private static final String TERMINAL_CUTOFF_DATE_TYPE = "Terminal Cutoff Date";
    private static final String BK_CUTOFF_DATE_TYPE = "Booking Cutoff Date";
    private static final String SI_CUTOFF_DATE_TYPE = "SI Cutoff Date";
    private static final String HZ_BK_CUTOFF_DATE_TYPE = "Hazardous BK Cutoff Date";
    private static final String VGM_CUTOFF_DATE_TYPE = "VGM Cutoff Date";
    private static final String REEFER_CUTOFF_DATE_TYPE = "Reefer Cutoff Date";

    @Inject
    public SpilClient(@Named(SPIL_API_KEY) ExternalServiceDefinition externalServiceDefinition,
                      CommonClient client,
                      ElasticSearchClient elasticSearchClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> spilRequest = new MultivaluedHashMap<>();
        spilRequest.add(PLATFORM, INTTRA);
        spilRequest.add(UN_LOADPORTID, inputQueryParam.get(ORIGIN_PORT));
        spilRequest.add(UN_DISCPORTID, inputQueryParam.get(DESTINATION_PORT));
        setSpilRequestDates(spilRequest, inputQueryParam);
        return spilRequest;
    }

    private void setSpilRequestDates(MultivaluedMap<String, Object> spilRequest, Map<String, Object> inputQueryParam) {
        LocalDate startDate = LocalDate.parse((String)inputQueryParam.get(SEARCH_DATE), SCHEDULE_REQUEST_DATE_FORMATTER);
        spilRequest.add( START_DATE, startDate.format(SPIL_REQUEST_FORMATTER));

        Integer weeksOut = (Integer)inputQueryParam.get(SharedConstants.WEEKS_OUT);
        spilRequest.add( END_DATE, startDate.plusWeeks(weeksOut).format(SPIL_REQUEST_FORMATTER));
    }

    @Override
    protected GenericType<SpilResponse> getResponseType() {
        return responseType;
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(SpilResponse carrierResponse) {
        if (carrierResponse == null) {
            return Collections.emptyList();
        }
        List<SpilService> spilServices = carrierResponse.getData();
        if (spilServices == null || spilServices.isEmpty()) {
            return Collections.emptyList();
        }
        return spilServices
                .parallelStream()
                .flatMap(spilService -> spilService.getServices().parallelStream())
                .filter(Objects::nonNull)
                .map(spilSchedule -> {
                    InttraSchedule schedule = new InttraSchedule();
                    schedule.setScac(spilSchedule.getScac());
                    schedule.setServiceName(spilSchedule.getServiceName());
                    schedule.setVesselName(spilSchedule.getVesselName());
                    schedule.setVoyageNumber(spilSchedule.getVoyageNumber());
                    schedule.setImoNumber(spilSchedule.getImoNumber());

                    schedule.setOriginUnloc(spilSchedule.getOriginUnloc());
                    schedule.setOriginTerminal(spilSchedule.getOriginTerminal());
                    schedule.setOriginDepartureDate(parseDate(ORIGIN_DATE_TYPE, spilSchedule.getOriginDepartureDate()));

                    schedule.setDestinationUnloc(spilSchedule.getDestinationUnloc());
                    schedule.setDestinationTerminal(spilSchedule.getDestinationTerminal());
                    schedule.setDestinationArrivalDate(parseDate(DESTINATION_DATE_TYPE, spilSchedule.getDestinationArrivalDate()));

                    schedule.setTerminalCutoff(parseDate(TERMINAL_CUTOFF_DATE_TYPE, spilSchedule.getTerminalCutoff()));
                    schedule.setBkCutoff(parseDate(BK_CUTOFF_DATE_TYPE, spilSchedule.getBkCutoff()));
                    schedule.setSiCutoff(parseDate(SI_CUTOFF_DATE_TYPE, spilSchedule.getSiCutoff()));
                    schedule.setHazBkCutoff(parseDate(HZ_BK_CUTOFF_DATE_TYPE, spilSchedule.getHazBkCutoff()));
                    schedule.setVgmCutoff(parseDate(VGM_CUTOFF_DATE_TYPE, spilSchedule.getVgmCutoff()));
                    schedule.setReeferCutoff(parseDate(REEFER_CUTOFF_DATE_TYPE, spilSchedule.getReeferCutoff()));
                    schedule.setScheduleType(DIRECT);

                    setDuration(schedule, spilSchedule);
                    return schedule;
                })
                .collect(Collectors.toList());
    }

    private void setDuration(InttraSchedule schedule, SpilSchedule spilSchedule) {
        String duration = spilSchedule.getTransitDuration();
        if (duration != null) {
            try {
                schedule.setTotalDuration(Integer.valueOf(duration));
            } catch (Exception e) {
                log.warn("SPIL provided an invalid value for total duration {}", duration);
            }
        }
    }

    /**
     * Convert String date to LocalDate
     * @param dateType Type of date to be parsed
     * @param dateValue Date value to be parsed
     * @return LocalDate
     */
    private LocalDateTime parseDate(String dateType, String dateValue) {
        try {
            if (Strings.isNullOrEmpty(dateValue)) {
                return null;
            }
            return LocalDateTime.parse(dateValue, SPIL_RESPONSE_FORMATTER);
        } catch (Exception e) {
            log.warn("Could not parse date type {} due to {}, using {} format", dateType, e.getMessage(), SPIL_RESPONSE_FORMAT);
            return null;
        }
    }
}
