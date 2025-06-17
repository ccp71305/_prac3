package com.inttra.mercury.oceanschedules.client.external.cma;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ErrorResponse;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.cma.model.*;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.dynamodb.RealTimeCache;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_DESTINATION_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_MAX_SEARCH_DAYS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_ORIGIN_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_SEARCH_BY_ARRIVAL;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_SEARCH_BY_DEPARTURE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_SEARCH_RANGE_IN_DAYS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_SHIPPING_COMPANY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_TERMINAL_FACILITY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.LINER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.WEEKS_OUT;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Singleton
@Slf4j
public class CmaClient<T> extends ExternalClient<List<CmaResult>> {
    public static final String RETRY_AFTER = "retry-after-";

    public static final String RETRY_AFTER_HEADER = "Retry-After";

    private static final GenericType<List<CmaResult>> responseType = new GenericType<List<CmaResult>>(){};
    private static final DateTimeFormatter CMA_RESPONSE_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    private static final ImmutableMap<String, String> scacToShippingCompany =
            ImmutableMap.of(
                    "CMDU", "0001",
                    "ANNU", "0002",
                    "CHNL", "0011",
                    "APLU", "0015");
    private static final ImmutableMap<String, String> shippingCompanyToScac =
            ImmutableMap.of(
                    "0001", "CMDU",
                    "0002", "ANNU",
                    "0011", "CHNL",
                    "0015", "APLU");


    @Inject
    public CmaClient(@Named(CMA_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                     Client client,
                     ElasticSearchClient elasticSearchClient,RealTimeCacheDao realTimeCacheDao) {
        super(externalServiceDefinition, client, elasticSearchClient,realTimeCacheDao);
    }

    @Override
    protected List<CmaResult> getCarrierResponse(Map<String, Object> requestQueryParams, GenericType<List<CmaResult>> responseType, Map<String, Object> carrierResponseHeaders) {

        RealTimeCache retryAfterCache = realTimeCacheDao.findCacheByCacheKey(RETRY_AFTER + externalServiceDefinition.getName());
        if (retryAfterCache == null) {
            T carrierResponse = (T) super.getCarrierResponse(requestQueryParams, responseType, carrierResponseHeaders);
            if (carrierResponse != null && List.class.isAssignableFrom(carrierResponse.getClass())) {
                return (List<CmaResult>) carrierResponse;
            } else if (carrierResponse!=null && ErrorResponse.class.isAssignableFrom(carrierResponse.getClass())) {
                return handleErrorResponse((ErrorResponse) carrierResponse);
            }
        } else if (retryAfterCache != null && retryAfterCache.isReadWriteError()) {
            log.info("Error reading cache for cacheKey {}", RETRY_AFTER + externalServiceDefinition.getName());
            return null;
        }
        carrierResponseHeaders.put(SKIP_CACHING, "true");
        return null;
    }

    private List<CmaResult> handleErrorResponse(ErrorResponse carrierResponse) {
        if (carrierResponse.getHttpStatus() == 400){
            return new ArrayList<>();
        }else{
            /** 429 from CMA skip caching header  is added downstream
             429 - Fetch EDI schedules and won't cache the result
             404,500 or other errors Fetch EDI schedules and cache the result.
             **/
            return null;
        }
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> cmaRequest = new MultivaluedHashMap<>();
        cmaRequest.add(CMA_ORIGIN_KEY, inputQueryParam.get(ORIGIN_PORT));
        cmaRequest.add(CMA_DESTINATION_KEY, inputQueryParam.get(DESTINATION_PORT));
        cmaRequest.add(CMA_SHIPPING_COMPANY, scacToShippingCompany.get((String) inputQueryParam.get(SCACS)));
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
                .filter(Objects::nonNull)
                .map(cmaSchedule ->{
                    InttraSchedule schedule = new InttraSchedule();
                    schedule.setScac(shippingCompanyToScac.get(cmaSchedule.getShippingCompany()));
                    List<InttraLeg> scheduleLegs = new ArrayList<>();
                    for (int sequence = 0; sequence < cmaSchedule.getRoutingDetails().size(); sequence++) {
                        Leg cmaLeg = cmaSchedule.getRoutingDetails().get(sequence);
                        InttraLeg inttraLeg = new InttraLeg();
                        inttraLeg.setSequence(sequence+1);
                        setDeparture(inttraLeg, cmaLeg.getPointFrom());
                        setDestination(inttraLeg, cmaLeg.getPointTo());
                        setTransportation(inttraLeg, cmaLeg.getTransportation());
                        setTransshipmentIndicator(schedule, sequence, inttraLeg);
                        scheduleLegs.add(inttraLeg);
                    }
                    setScheduleArrivalPortAndLegs(schedule, scheduleLegs);
                    setCutOffDates(schedule, cmaSchedule);
                    return schedule;
                })
                .collect(Collectors.toList());
    }

    private void setCutOffDates(InttraSchedule schedule, CmaResult cmaSchedule) {
        if (cmaSchedule.getRoutingDetails() !=null && !cmaSchedule.getRoutingDetails().isEmpty()) {
            if (cmaSchedule.getRoutingDetails().get(0).getPointFrom() != null && cmaSchedule.getRoutingDetails().get(0).getPointFrom().getCutOff() != null) {
                CutOff cutOff = cmaSchedule.getRoutingDetails().get(0).getPointFrom().getCutOff();
                schedule.setTerminalCutoff(cutOff.getPortCutoff() != null ? parseDate("terminalCutoff", cutOff.getPortCutoff().getLocal()) : null);
                schedule.setBkCutoff(cutOff.getStandardBookingAcceptance() != null ? parseDate("bkCutoff", cutOff.getStandardBookingAcceptance().getLocal()) : null);
                schedule.setVgmCutoff(cutOff.getVgm() != null ? parseDate("vgmCutoff", cutOff.getVgm().getLocal()) : null);
                schedule.setSiCutoff(cutOff.getShippingInstructionAcceptance() != null ? parseDate("siCutoff", cutOff.getShippingInstructionAcceptance().getLocal()) : null);
            }
        }
    }

    private void setDeparture(InttraLeg inttraLeg, PortDetails origin) {
        if (origin != null) {
            inttraLeg.setDepartureUnloc(getUnlocFromLocation(origin.getLocation()));
            inttraLeg.setDepartureTerminal(getTerminalNameFromLocation(origin.getLocation()));
            inttraLeg.setDepartureDate(parseDate("departureDate", origin.getDepartureDateLocal()));
        }
    }

    private void setDestination(InttraLeg inttraLeg, PortDetails destination) {
        if (destination != null) {
            inttraLeg.setArrivalUnloc(getUnlocFromLocation(destination.getLocation()));
            inttraLeg.setArrivalTerminal(getTerminalNameFromLocation(destination.getLocation()));
            inttraLeg.setArrivalDate(parseDate("arrivalDate", destination.getArrivalDateLocal()));
        }
    }

    private void setTransportation(InttraLeg inttraLeg, Transportation transportation) {
        if (transportation != null) {

            if (transportation.isVessel()) {
                inttraLeg.setTransportType(LINER);
                setVessel(inttraLeg, transportation.getVehicule());
                setVoyage(inttraLeg, transportation.getVoyage());
            } else {
                inttraLeg.setTransportType(transportation.getMeanOfTransport());
                inttraLeg.setTransportName(transportation.getMeanOfTransport());
            }
        }
    }

    private void setVessel(InttraLeg inttraLeg, Vehicle vehicle) {
        inttraLeg.setTransportName(vehicle.getVehiculeName());
        String imoNumber = (ReferenceType.IMO == vehicle.getReferenceType()) ? vehicle.getReference() : null;
        inttraLeg.setTransportID(imoNumber);
    }

    private void setVoyage(InttraLeg inttraLeg, Voyage voyage) {
        if (voyage != null) {
            inttraLeg.setConveyanceNumber(voyage.getVoyageReference());
            if (voyage.getService() != null) {
                inttraLeg.setServiceName(voyage.getService().getCode());
            }
        }
    }

    private void setTransshipmentIndicator(InttraSchedule schedule, int sequence, InttraLeg inttraLeg) {
        if (sequence > 0) {
            inttraLeg.setTransshipmentIndicator(true);
        } else {
            inttraLeg.setTransshipmentIndicator(false);
            schedule.setOriginUnloc(inttraLeg.getDepartureUnloc());
            schedule.setOriginTerminal(inttraLeg.getDepartureTerminal());
            schedule.setOriginDepartureDate(inttraLeg.getDepartureDate());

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
            log.warn("Could not parse {} with date value {}, using ISO_OFFSET_DATE_TIME (\"yyyy-MM-dd'T'HH:mm:ssxxx\") format", dateType, cmaDateValue);
            return null;
        }
    }

    private String getUnlocFromLocation(Location location) {
        return ((location != null) && (location.getLocationCodifications() != null))
                ? location.getLocationCodifications().stream()
                .filter(code -> {
                    return code.getCodificationType() == CodificationType.UnLoc;
                })
                .map(LocationCodification::getCodification)
                .findFirst()
                .orElse(null)
                : location.getInternalCode() !=null ? location.getInternalCode():null;
    }

    private String getTerminalNameFromLocation(Location location) {
        return (location != null && location.getFacility() != null && CMA_TERMINAL_FACILITY.equalsIgnoreCase(location.getFacility().getFacilityType()))
                ? location.getFacility().getName()
                : null;
    }


    @Override
    protected <T,P> T handleRequestAndResponse(final WebTarget webTarget,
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

                if (carrierResponse.getStatus() == 429) {
                    String responseMessage = carrierResponse.readEntity(String.class);
                    if (StringUtils.isNotBlank(responseMessage)) {
                        responseMessage = responseMessage.replace("\r\n", "").replace("\n", "");
                    }
                    log.error("{} request made to {} took {} ms, with status {} and  response of {} and response_headers {} ", method, webTarget.getUri().toString(), (System.currentTimeMillis() - startTime), carrierResponse.getStatus(), responseMessage, carrierResponse.getHeaders());
                    if (carrierResponse.getHeaders().containsKey(RETRY_AFTER_HEADER)) {
                        String retryAfterSeconds = carrierResponse.getHeaders().getFirst(RETRY_AFTER_HEADER).toString();
                        RealTimeCache cacheObject = new RealTimeCache();
                        cacheObject.setHashKey(RETRY_AFTER + externalServiceDefinition.getName());
                        long writeTime = System.currentTimeMillis();
                        long expiryTime = writeTime + TimeUnit.SECONDS.toMillis(Long.parseLong(retryAfterSeconds));
                        cacheObject.setExpiresOn(new Date(expiryTime));
                        cacheObject.setWriteDateTime(new Date(writeTime));
                        cacheObject.setCarrierConfigName(externalServiceDefinition.getName());
                        realTimeCacheDao.addCache(cacheObject);
                        carrierResponseHeaders.put(SKIP_CACHING, "true");


                    }
                    return null;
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
