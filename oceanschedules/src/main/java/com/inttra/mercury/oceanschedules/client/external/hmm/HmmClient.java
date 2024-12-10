package com.inttra.mercury.oceanschedules.client.external.hmm;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.hmm.model.*;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;

@Singleton
@Slf4j
public class HmmClient extends ExternalClient<HmmResponse> {
    public static final String PAYLOAD = "_PAYLOAD";
    private static final GenericType<HmmResponse> responseType = new GenericType<HmmResponse>() {
    };
    private static final DateTimeFormatter INTTRA_INPUT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter HMM_INPUT_DATE_PATTERN = DateTimeFormatter.ofPattern("yyyyMMdd");
    public static final String HMM_SCAC = "HDMU";

    private static final String RECEIVE_TERM_CODE = "CY";
    private static final String DELIVERY_TERM_CODE = "CY";
    private static final String WEBSORT = "D";
    private static final String WEBPRIORITY = "A";
    private static final Integer HMM_MAX_SEARCH_WEEKS = 4;

    private static final String TBD = "TBD";

    private final ObjectMapper mapper = new ObjectMapper();


    @Inject
    public HmmClient(@Named(HMM_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                     Client client,
                     ElasticSearchClient elasticSearchClient, RealTimeCacheDao realTimeCacheDao) {
        super(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> paramMap = new MultivaluedHashMap<>(1);
        HmmRequest hmmRequest = new HmmRequest();
        hmmRequest.setFromLocationCode(inputQueryParam.get(ORIGIN_PORT).toString());
        hmmRequest.setReceiveTermCode(RECEIVE_TERM_CODE);
        hmmRequest.setToLocationCode(inputQueryParam.get(DESTINATION_PORT).toString());
        hmmRequest.setDeliveryTermCode(DELIVERY_TERM_CODE);
        hmmRequest.setWebSort(WEBSORT);
        hmmRequest.setWebPriority(WEBPRIORITY);
        setHmmRequestDate(hmmRequest, inputQueryParam);
        JsonNode hmmRequestNode = mapper.valueToTree(hmmRequest);
        paramMap.add(HMM_SCAC + PAYLOAD, hmmRequestNode);
        return paramMap;
    }

    public void setHmmRequestDate(HmmRequest values, Map<String, Object> inputQueryParam) {
        LocalDate date = LocalDate.parse(inputQueryParam.get(SEARCH_DATE).toString(), INTTRA_INPUT_DATE_FORMATTER);
        String formattedDate = date.format(HMM_INPUT_DATE_PATTERN);
        Integer weeksOut = (Integer) inputQueryParam.get(WEEKS_OUT);
        int hmmWeekTerm = Math.min(weeksOut, HMM_MAX_SEARCH_WEEKS);

        values.setPeriodDate(formattedDate);
        values.setWeekTerm(String.valueOf(hmmWeekTerm));
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(HmmResponse carrierResponse) {
        if (carrierResponse == null) {
            return Collections.emptyList();
        }
        List<ResultData> resultData = carrierResponse.getResultData();
        if (resultData == null || resultData.isEmpty()) {
            return Collections.emptyList();
        }
        return resultData
                .parallelStream()
                .map(this::createInttraSchedule)
                .collect(Collectors.toList());
    }

    @Override
    protected GenericType<HmmResponse> getResponseType() {
        return responseType;
    }


    private InttraSchedule createInttraSchedule(ResultData resultData) {
        List<InttraLeg> inttraLegs = createlegs(resultData);
        int noOfLegs = inttraLegs.size();

        Optional<InttraLeg> firstInttraLeg = Optional.ofNullable(inttraLegs.isEmpty() ? null : inttraLegs.get(0));
        Optional<InttraLeg> firstInttraLinerLeg = getFirstInttraLinerLeg(inttraLegs);
        Optional<InttraLeg> lastInttraLeg = Optional.ofNullable(inttraLegs.isEmpty() ? null : inttraLegs.get(noOfLegs - 1));

        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac("HDMU")
                .serviceName(firstInttraLinerLeg.map(InttraLeg::getServiceName).orElse(null))
                .vesselName(firstInttraLinerLeg.map(InttraLeg::getTransportName).orElse(null))
                .voyageNumber(firstInttraLinerLeg.map(InttraLeg::getConveyanceNumber).orElse(null))
                .imoNumber(firstInttraLinerLeg.map(InttraLeg::getTransportID).orElse(null))
                .originUnloc(firstInttraLeg.map(InttraLeg::getDepartureUnloc).orElse(null))
                .originDepartureDate(firstInttraLeg.map(InttraLeg::getDepartureDate).orElse(null))
                .destinationUnloc(lastInttraLeg.map(InttraLeg::getArrivalUnloc).orElse(null))
                .destinationArrivalDate(lastInttraLeg.map(InttraLeg::getArrivalDate).orElse(null))
                .terminalCutoff(Optional.ofNullable(resultData.getCargoCutOffTime()).map(this::formatDate).orElse(null))
                .siCutoff(Optional.ofNullable(resultData.getDocuCutOffTime()).map(this::formatDate).orElse(null))
                .legs(inttraLegs)
                .build();

        if (inttraSchedule.getLegs() != null && inttraSchedule.getLegs().size() > 1) {
            inttraSchedule.setScheduleType(TRANSSHIPMENT);
        } else {
            inttraSchedule.setScheduleType(DIRECT);
            inttraSchedule.setLegs(null);
        }

        return inttraSchedule;
    }

    private Optional<InttraLeg> getFirstInttraLinerLeg(List<InttraLeg> inttraLegs) {
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> LINER.equals(inttraLeg.getTransportType())).findFirst().orElse(null));
    }


    private List<InttraLeg> createlegs(ResultData resultData) {
        AtomicInteger sequence = new AtomicInteger();

        List<InttraLeg> legs = new ArrayList<>();

        if (resultData.getOutboundInland() != null) {
            InttraLeg outboundLeg = createLegFromInland(sequence, resultData.getOutboundInland());
            if (outboundLeg != null) {
                legs.add(outboundLeg);
            }
        }

        if (resultData.getVessel() != null) {
            resultData.getVessel().stream()
                    .map(vessel -> createLegFromVessel(sequence, vessel))
                    .filter(Objects::nonNull)
                    .forEach(legs::add);
        }

        if (resultData.getInboundInland() != null) {
            InttraLeg inboundLeg = createLegFromInland(sequence, resultData.getInboundInland());
            if (inboundLeg != null) {
                legs.add(inboundLeg);
            }
        }

        return legs;
    }

    private InttraLeg createLegFromInland(AtomicInteger sequence, InLand hmmInland) {
        sequence.getAndIncrement();
        return InttraLeg.builder()
                .sequence(sequence.get())
                .transportName(hmmInland.getTransMode())
                .transportType(hmmInland.getTransMode())
                .departureUnloc(hmmInland.getFromUnLocationCode())
                .departureDate(formatDate(hmmInland.getFromLocationDepatureDate()))
                .arrivalUnloc(hmmInland.getToUnLocationCode())
                .arrivalDate(formatDate(hmmInland.getToLocationArrivalDate()))
                .transshipmentIndicator(sequence.get() != 1)
                .build();
    }

    private InttraLeg createLegFromVessel(AtomicInteger sequence, Vessel vessel) {
        if (vessel.getLoadPort() == null || vessel.getDischargePort() == null) {
            return null;
        }
        sequence.getAndIncrement();
        return InttraLeg.builder()
                .sequence(sequence.get())
                .transportName(StringUtils.isNotEmpty(vessel.getVesselName()) ? vessel.getVesselName() : TBD)
                .transportID(vessel.getLloydRegisterNo())
                .transportType(LINER)
                .conveyanceNumber(StringUtils.isNotEmpty(vessel.getVoyageNumber()) ? vessel.getVoyageNumber() : TBD)
                .serviceName(vessel.getVesselLoop())
                .departureUnloc(vessel.getLoadPortCode())
                .departureDate(formatDate(vessel.getVesselDepartureDate()))
                .arrivalUnloc(vessel.getDischargePortCode())
                .arrivalDate(formatDate(vessel.getVesselArrivalDate()))
                .transshipmentIndicator(sequence.get() != 1)
                .build();
    }

    private LocalDateTime formatDate(String date) {
        if (date != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            return LocalDateTime.parse(date, formatter);
        }
        return null;
    }

}