package com.inttra.mercury.oceanschedules.client.external.hapagLloyd;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.auth.HapagLloydAuthClient;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.auth.model.HapagLloydToken;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.model.CutOffTime;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.model.HapagLloydResponse;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.model.Leg;
import com.inttra.mercury.oceanschedules.client.timezone.TimezoneServiceClient;
import com.inttra.mercury.oceanschedules.client.timezone.model.Result;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;

@Slf4j
public class HapagLloydClient<T> extends ExternalClient<List<HapagLloydResponse>> {
    private static final GenericType<List<HapagLloydResponse>> responseType = new GenericType<>() {
    };
    private HapagLloydAuthClient hapagLloydAuthClient;

    public static final String HL_SCAC = "HLCU";
    public static final String VESSEL = "VESSEL";
    public static final String PLACEOFRECEIPT = "placeOfReceipt";
    public static final String PLACEOFDELIVERY = "placeOfDelivery";
    public static final String SEARCHBYDEPARTUREDATE = "departureDateTime:gte";
    public static final String SEARCHBYARRIVALDATE = "arrivalDateTime:lte";
    public static final String CLIENTID = "x-ibm-client-id";
    public static final String CLIENTSECRET = "x-ibm-client-secret";
    public static final String AUTHORIZATION = "Authorization";
    private static final Pattern ISO_UTC_DATE_TIME_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z$");
    private static final Pattern ISO_OFFSET_DATE_TIME_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\+|\\-)\\d{2}:\\d{2}$");
    private static final DateTimeFormatter ISO_OFFSET_DATE_TIME_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    private static  final String TERMINALCUTOFFDATETIMECODE = "FCO";
    private static  final String SICUTOFFDATETIMECODE = "DCO";
    private static  final String HAZBKCUTOFFDATETIMECODE = "DGC";
    private static  final String VGMCUTOFFDATETIMECODE = "VCO";
    private static  final String REEFERCUTOFFDATETIMECODE = "RCO";


    private TimezoneServiceClient timezoneServiceClient;

    @Inject
    public HapagLloydClient(@Named(HAPAGLLOYD_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                            Client client,
                            ElasticSearchClient elasticSearchClient, RealTimeCacheDao realTimeCacheDao,
                            HapagLloydAuthClient hapagLloydAuthClient, TimezoneServiceClient timezoneServiceClient) {
        super(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        this.hapagLloydAuthClient = hapagLloydAuthClient;
        this.timezoneServiceClient = timezoneServiceClient;
    }

    @Override
    protected List<HapagLloydResponse> getCarrierResponse(Map<String, Object> requestQueryParams, GenericType<List<HapagLloydResponse>> responseType, Map<String, Object> carrierResponseHeaders) {
        T carrierResponse = (T) super.getCarrierResponse(requestQueryParams, responseType, carrierResponseHeaders);
        if (carrierResponse != null && List.class.isAssignableFrom(carrierResponse.getClass())) {
            return (List<HapagLloydResponse>) carrierResponse;
        }
        return null;
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map inputQueryParam) {
        MultivaluedMap<String, Object> hapagLloydRequest = new MultivaluedHashMap<>();
        hapagLloydRequest.add(PLACEOFRECEIPT, inputQueryParam.get(ORIGIN_PORT));
        hapagLloydRequest.add(PLACEOFDELIVERY, inputQueryParam.get(DESTINATION_PORT));
        setHapagLloydRequestDate(hapagLloydRequest, inputQueryParam);
        return hapagLloydRequest;
    }

    private void setHapagLloydRequestDate(MultivaluedMap<String, Object> hapagLloydRequest, Map<String, Object> inputQueryParam) {
        String dateString = inputQueryParam.get(SEARCH_DATE).toString();
        LocalDate localDate = LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE);
        OffsetDateTime offsetDateTime = localDate.atStartOfDay().atOffset(ZoneOffset.UTC);
        if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase((String) inputQueryParam.get(SEARCH_DATE_TYPE))) {
            String departureSearchDate = offsetDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            hapagLloydRequest.add(SEARCHBYDEPARTUREDATE, departureSearchDate);
        } else {
            Integer weeksOut = (Integer) inputQueryParam.get(WEEKS_OUT);
            int days = weeksOut * 7;
            String arrivalSearchDate = offsetDateTime.plusDays(days).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            hapagLloydRequest.add(SEARCHBYARRIVALDATE, arrivalSearchDate);
        }
    }

    @Override
    protected MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add(CLIENTID, externalServiceDefinition.getHeaders().get(CLIENTID));
        headers.add(CLIENTSECRET, externalServiceDefinition.getHeaders().get(CLIENTSECRET));
        HapagLloydToken token = hapagLloydAuthClient.getToken();
        headers.add(AUTHORIZATION, "Bearer " + token.getToken());
        return headers;
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(List<HapagLloydResponse> hlSchedules) {
        if (hlSchedules.isEmpty() || hlSchedules == null) {
            return Collections.emptyList();
        }

        return hlSchedules
                .parallelStream()
                .map(this::createInttraSchedule)
                .filter(inttraSchedule -> null != inttraSchedule)
                .collect(Collectors.toList());
    }

    private InttraSchedule createInttraSchedule(HapagLloydResponse hlSchedule) {
        try {
            List<Leg> HlLegs = hlSchedule.getLegs();
            if (isHlLegsValid(HlLegs)) {
                List<InttraLeg> inttraLegs = createlegs(HlLegs);
                int noOfLegs = inttraLegs.size();
                Optional<InttraLeg> firstInttraLeg = Optional.ofNullable(inttraLegs.get(0));
                Optional<InttraLeg> linerLeg = getFirstInttraLinerLeg(inttraLegs);
                Optional<InttraLeg> lastInttraLeg = Optional.ofNullable(inttraLegs.get(noOfLegs - 1));
                InttraSchedule inttraSchedule = InttraSchedule.builder()
                        .scac(HL_SCAC)
                        .serviceName(linerLeg.map(InttraLeg::getServiceName).orElse(null))
                        .vesselName(linerLeg.map(InttraLeg::getTransportName).orElse(null))
                        .voyageNumber(linerLeg.map(InttraLeg::getConveyanceNumber).orElse(null))
                        .imoNumber(linerLeg.map(InttraLeg::getTransportID).orElse(null))
                        .originUnloc(firstInttraLeg.map(InttraLeg::getDepartureUnloc).orElse(null))
                        .destinationUnloc(lastInttraLeg.map(InttraLeg::getArrivalUnloc).orElse(null))
                        .originDepartureDate(firstInttraLeg.map(InttraLeg::getDepartureDate).orElse(null))
                        .destinationArrivalDate(lastInttraLeg.map(InttraLeg::getArrivalDate).orElse(null))
                        .legs(inttraLegs)
                        .build();

                setCutOffDates(hlSchedule.getCutOffTimes(), inttraSchedule);
                if (inttraSchedule.getLegs() != null && inttraSchedule.getLegs().size() > 1) {
                    inttraSchedule.setScheduleType(TRANSSHIPMENT);
                } else {
                    inttraSchedule.setScheduleType(DIRECT);
                    inttraSchedule.setLegs(null);
                }
                return inttraSchedule;
            }
            return null;
        } catch (Exception e) {
            log.warn("Skipping the schedule because of the exception: " + e.getMessage());
            return null;
        }
    }

    private void setCutOffDates(List<CutOffTime> cutOffTimes, InttraSchedule inttraSchedule) throws Exception {
        Map<String, String> cutOffMap = createCutOffMap(cutOffTimes);

        inttraSchedule.setTerminalCutoff(setCutOffDateTime(cutOffMap.get(TERMINALCUTOFFDATETIMECODE)));
        inttraSchedule.setSiCutoff(setCutOffDateTime(cutOffMap.get(SICUTOFFDATETIMECODE)));
        inttraSchedule.setHazBkCutoff(setCutOffDateTime(cutOffMap.get(HAZBKCUTOFFDATETIMECODE)));
        inttraSchedule.setVgmCutoff(setCutOffDateTime(cutOffMap.get(VGMCUTOFFDATETIMECODE)));
        inttraSchedule.setReeferCutoff(setCutOffDateTime(cutOffMap.get(REEFERCUTOFFDATETIMECODE)));
    }

    private LocalDateTime setCutOffDateTime(String date) {
        if (date==null || date.isEmpty()){
            return null;
        }
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(date, ISO_OFFSET_DATE_TIME_FORMATTER);
            return localDateTime;
        }catch (Exception e) {
            log.error("Failed to parse cutoff date: {}. Error: {}", date, e.getMessage());
            return null;
        }
    }

    private Map<String, String> createCutOffMap(List<CutOffTime> cutOffTimes) {
        if (cutOffTimes == null || cutOffTimes.isEmpty()) {
            return Collections.emptyMap();
        }
        return cutOffTimes.stream()
                .collect(Collectors.toMap(CutOffTime::getCutOffDateTimeCode, CutOffTime::getCutOffDateTime));
    }
    private boolean isHlLegsValid(List<Leg> hlLegs) throws Exception {
        try {
            if (hlLegs == null || hlLegs.isEmpty()) {
                throw new Exception("Hapag Lloyd legs not present");
            }
            return hlLegs.stream().noneMatch(hlLeg -> hlLeg.getArrival().getLocation().getUNLocationCode().isEmpty() || hlLeg.getDeparture().getLocation().getUNLocationCode().isEmpty());
        } catch (Exception e) {
            throw new Exception("UnLocode not present in Hapag Lloyd legs");
        }
    }

    private Optional<InttraLeg> getFirstInttraLinerLeg(List<InttraLeg> inttraLegs) {
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> LINER.equals(inttraLeg.getTransportType())).findFirst().orElse(null));
    }

    private List<InttraLeg> createlegs(List<Leg> hlLegs) {
        AtomicInteger sequence = new AtomicInteger();
        return hlLegs
                .stream()
                .map(hlLeg -> {
                    sequence.getAndIncrement();
                    try {
                        return InttraLeg.builder()
                                .sequence(sequence.get())
                                .transportID(StringUtils.isNotBlank(hlLeg.getVesselIMONumber()) ? hlLeg.getVesselIMONumber() : null)
                                .serviceName(hlLeg.getCarrierServiceCode())
                                .transportType(VESSEL.equalsIgnoreCase(hlLeg.getModeOfTransport()) ? LINER : hlLeg.getModeOfTransport())
                                .transportName(VESSEL.equalsIgnoreCase(hlLeg.getModeOfTransport()) ? hlLeg.getVesselName() : hlLeg.getModeOfTransport())
                                .conveyanceNumber(hlLeg.getUniversalExportVoyageReference())
                                .departureUnloc(hlLeg.getDeparture().getLocation().getUNLocationCode())
                                .departureDate(setDateTime(hlLeg.getDeparture().getLocation().getUNLocationCode(), hlLeg.getDeparture().getDateTime()))
                                .arrivalUnloc(hlLeg.getArrival().getLocation().getUNLocationCode())
                                .arrivalDate(setDateTime(hlLeg.getArrival().getLocation().getUNLocationCode(), hlLeg.getArrival().getDateTime()))
                                .transshipmentIndicator(sequence.get() != 1)
                                .build();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .collect(Collectors.toList());

    }

    public LocalDateTime setDateTime(String unLocationCode, String hlResponseDataTime) throws Exception {
        LocalDateTime localDateTime = null;
        try {
            if (ISO_OFFSET_DATE_TIME_PATTERN.matcher(hlResponseDataTime).matches()) {
                localDateTime = LocalDateTime.parse(hlResponseDataTime, ISO_OFFSET_DATE_TIME_FORMATTER);
            } else if (ISO_UTC_DATE_TIME_PATTERN.matcher(hlResponseDataTime).matches()) {
                Optional<Result> timeZoneResult = timezoneServiceClient.getTimezoneByUnLocode(unLocationCode);
                if (timeZoneResult.isEmpty() || timeZoneResult.get() == null || timeZoneResult.get().getJavaTimezoneID().isEmpty()) {
                    throw new Exception("TimezoneId not found");
                }
                String timeZone = timeZoneResult.get().getJavaTimezoneID();
                ZonedDateTime utcZonedDateTime = ZonedDateTime.parse(hlResponseDataTime, DateTimeFormatter.ISO_DATE_TIME);
                ZonedDateTime targetZonedDateTime = utcZonedDateTime.withZoneSameInstant(ZoneId.of(timeZone));
                localDateTime = targetZonedDateTime.toLocalDateTime();
            } else {
                throw new Exception("Invalid dateTime format");
            }
            return localDateTime;
        } catch (Exception e) {
            log.error("Failed to set time {} for unlocode {} due to exception {}", hlResponseDataTime, unLocationCode, e.getMessage());
            throw new Exception("Failed to set time with error" + e.getMessage());
        }
    }

    @Override
    protected GenericType getResponseType() {
        return responseType;
    }

    @Override
    protected <T, P> T handleRequestAndResponse(final WebTarget webTarget,
                                                final String method,
                                                final int retries,
                                                final MultivaluedMap<String, Object> headers,
                                                MultivaluedMap<String, P> payload,
                                                final GenericType<T> responseType,
                                                final long startTime, Map<String, Object> carrierResponseHeaders) {
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            Invocation.Builder request = prepareRequest(webTarget, headers);
            try {
                Response carrierResponse = request.get(Response.class);

                if (401 == carrierResponse.getStatus()) {
                    String responseMessage = carrierResponse.readEntity(String.class);
                    if (StringUtils.isNotBlank(responseMessage)) {
                        responseMessage = responseMessage.replace("\r\n", "").replace("\n", "");
                    }
                    log.warn("{} request made to {} failed with status {} and  response of {}, retry {}", method, webTarget.getUri().toString(), carrierResponse.getStatus(), responseMessage, i);
                    headers.remove(AUTHORIZATION);
                    HapagLloydToken token = hapagLloydAuthClient.newToken();
                    headers.add(AUTHORIZATION, "Bearer " + token.getToken());
                } else {
                    return super.processResponse(webTarget, method, responseType, startTime, carrierResponseHeaders, carrierResponse);
                }
            } catch (Exception e) {
                long durationInMillis = System.currentTimeMillis() - startTime;
                log.error("{} request made to {} took {} ms, with error {}"
                        , method
                        , webTarget.getUri().toString()
                        , durationInMillis
                        , e.getMessage() + getResponsePayload(e));
                return null;
            }
        }
        throw new CommonClientException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), retries), lastException);
    }
}
