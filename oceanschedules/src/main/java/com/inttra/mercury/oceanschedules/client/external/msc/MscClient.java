package com.inttra.mercury.oceanschedules.client.external.msc;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.msc.model.*;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.*;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;

@Singleton
@Slf4j
public class MscClient extends ExternalClient<MSCScheduleRoot> {
    private static final GenericType<MSCScheduleRoot> responseType = new GenericType<>(){};

    public static final String MSC_PARTNER_CODE_VAL = "JTAS";
    public static final String MSC_ORIGIN_PORT = "fromPortUNCode";
    public static final String MSC_DESTINATION_PORT = "toPortUNCode";
    public static final String MSC_PARTNER_CODE = "partnerCode";
    public static final String MSC_SEARCH_TO_DATE = "toDate";
    public static final String MSC_SEARCH_FROM_DATE = "fromDate";
    private static final String MSC_REQUEST_DATE_FORMAT = "yyyy-MM-dd";
    private static final DateTimeFormatter MSC_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern(MSC_REQUEST_DATE_FORMAT);


    @Inject
    public MscClient(@Named(MSC_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                     Client client,
                     ElasticSearchClient elasticSearchClient) {
        super(preProcess(externalServiceDefinition), client, elasticSearchClient);
    }


    private static ExternalServiceDefinition preProcess(ExternalServiceDefinition externalServiceDefinition) {
        return getAuthTokenForMSC(externalServiceDefinition);
    }


    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> mscRequest = new MultivaluedHashMap<>();
        mscRequest.add(MSC_ORIGIN_PORT, inputQueryParam.get(ORIGIN_PORT));
        mscRequest.add(MSC_DESTINATION_PORT, inputQueryParam.get(DESTINATION_PORT));
        mscRequest.add(MSC_PARTNER_CODE, MSC_PARTNER_CODE_VAL);
        getMscRequestToDate(mscRequest, inputQueryParam);

        return mscRequest;
    }


    private static ExternalServiceDefinition getAuthTokenForMSC(ExternalServiceDefinition externalServiceDefinition) {
        Map<String, String> header = new HashMap<>();
        GenerateAuthToken authToken = new GenerateAuthToken();

        String token = "Bearer " + authToken.getAuthToken();
        header.put("Authorization", token);
        externalServiceDefinition.setHeaders(header);
        return externalServiceDefinition;
    }


    private void getMscRequestToDate(MultivaluedMap<String, Object> mscRequest,Map<String, Object> inputQueryParam) {
        LocalDate fromDate = LocalDate.parse((String) inputQueryParam.get(SEARCH_DATE), MSC_REQUEST_DATE_FORMATTER);
        Integer weeksOut = (Integer)inputQueryParam.get(WEEKS_OUT);
        int days = weeksOut * 7;

        Date date = DateUtils.addDays(java.sql.Date.valueOf(fromDate), days);
        LocalDate toDate = LocalDate.ofInstant(date.toInstant(), ZoneId.systemDefault());

        mscRequest.add(MSC_SEARCH_FROM_DATE, fromDate);
        mscRequest.add(MSC_SEARCH_TO_DATE, LocalDate.parse(toDate.toString(), MSC_REQUEST_DATE_FORMATTER));
    }


    @Override
    protected GenericType<MSCScheduleRoot> getResponseType() {
        return responseType;
    }


    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(MSCScheduleRoot carrierResponse) {
        if (carrierResponse == null) {
          return Collections.emptyList();
        }

        List<ScheduleType> schedules = getSchedules(carrierResponse);
            if (schedules.isEmpty()) {
            return Collections.emptyList();
        }

        return schedules
              .parallelStream()
              .map(this::createInttraSchedule)
              .collect(Collectors.toList());
    }


    private InttraSchedule createInttraSchedule(ScheduleType schedule) {
        return InttraSchedule.builder()
                .scac(MSC_PARTNER_CODE_VAL)
                .carrierName(schedule.getCarrier().getCode())
                .serviceName(schedule.getService().getDescription())
                .vesselName(schedule.getTransportationMeansName())
                .voyageNumber(schedule.getVoyages().get(0).getDescription())
                .imoNumber(schedule.getImoNumber())

                .legs(createlegs(schedule))
                .build();
    }


    private List<InttraLeg> createlegs(ScheduleType schedule) {
        List<CallType> mscLegs = schedule.getCalls();
        if (mscLegs == null || mscLegs.isEmpty()) {
          return Collections.emptyList();
        }

        return mscLegs
                .stream()
                .map(mscLeg -> setInttraLeg(schedule, mscLeg))
                .collect(Collectors.toList());
    }


    private InttraLeg setInttraLeg(ScheduleType schedule, CallType mscLeg) {
        InttraLeg inttraLeg = new InttraLeg();
        inttraLeg.setSequence(mscLeg.getSeqNo());
        inttraLeg.setTransportID(schedule.getTransportationMeansCode());
        inttraLeg.setTransportName(schedule.getTransportationMeansName());
        inttraLeg.setConveyanceNumber(schedule.getImoNumber());

        if (mscLeg.getTypeName().equalsIgnoreCase("POL")) {
            inttraLeg.setDepartureUnloc(mscLeg.getCode());
            inttraLeg.setDepartureTerminal(mscLeg.getEhf().getDescription());
            for (CallDateType callDate: mscLeg.getCallDates()) {
                if (callDate.getType().equals("ETD")) {
                    inttraLeg.setDepartureDate(LocalDateTime.parse(callDate.getCallDateTime(), MSC_REQUEST_DATE_FORMATTER));
                }
            }
        }

        if (mscLeg.getTypeName().equalsIgnoreCase("POD")) {
            inttraLeg.setArrivalUnloc(mscLeg.getCode());
            inttraLeg.setArrivalTerminal(mscLeg.getEhf().getDescription());
            for (CallDateType callDate: mscLeg.getCallDates()) {
                if (callDate.getType().equals("ETA")) {
                    inttraLeg.setArrivalDate(LocalDateTime.parse(callDate.getCallDateTime(), MSC_REQUEST_DATE_FORMATTER));
                }
            }
        }
        return inttraLeg;
    }


    private List<ScheduleType> getSchedules(MSCScheduleRoot carrierResponse) {
        List<ScheduleType> schedules = new ArrayList<>();

        if (carrierResponse.getMscSchedule() != null) {
          List<TransactionType> transactions = carrierResponse.getMscSchedule().getTransactions();
            for (TransactionType transaction : transactions) {
                schedules.addAll(transaction.getSchedules());
            }
        }
        return schedules;
    }

}
