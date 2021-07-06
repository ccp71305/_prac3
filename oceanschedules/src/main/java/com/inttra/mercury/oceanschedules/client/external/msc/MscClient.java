package com.inttra.mercury.oceanschedules.client.external.msc;


import com.google.common.base.Strings;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.msc.auth.model.MscToken;
import com.inttra.mercury.oceanschedules.client.external.msc.model.*;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;


import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;

@Singleton
@Slf4j
public class MscClient extends ExternalClient<MSCScheduleRoot> {
    private static final GenericType<MSCScheduleRoot> responseType = new GenericType<>(){};

    public static final String MSC_ORIGIN_PORT = "fromPortUNCode";
    public static final String MSC_DESTINATION_PORT = "toPortUNCode";
    public static final String MSC_SEARCH_TO_DATE = "toDate";
    public static final String MSC_SEARCH_FROM_DATE = "fromDate";
    private static final DateTimeFormatter MSC_REQUEST_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MSC_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private final MscAuthClient mscAuthClient;


    @Inject
    public MscClient(@Named(MSC_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                     Client client,
                     ElasticSearchClient elasticSearchClient,
                     MscAuthClient mscAuthClient) {
        super(externalServiceDefinition, client, elasticSearchClient);
        this.mscAuthClient = mscAuthClient;
    }


    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> mscRequest = new MultivaluedHashMap<>();
        mscRequest.add(MSC_ORIGIN_PORT, inputQueryParam.get(ORIGIN_PORT));
        mscRequest.add(MSC_DESTINATION_PORT, inputQueryParam.get(DESTINATION_PORT));
        getMscRequestToDate(mscRequest, inputQueryParam);
        return mscRequest;
    }


    @Override
    protected MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = super.getHeaders();
        try {
            MscToken token = mscAuthClient.getToken();
            headers.add("Authorization", "Bearer " + token.getAccess_token());
        } catch (Exception e) {
            log.error("{} request made to MSC Auth API resulted in error {}", HttpMethod.GET, e.getMessage());
        }
        return headers;
    }


    private void getMscRequestToDate(MultivaluedMap<String, Object> mscRequest, Map<String, Object> inputQueryParam) {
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

        List<TransactionType> transactions = carrierResponse.getMscSchedule().getTransactions();
        if (transactions.isEmpty()) {
            return Collections.emptyList();
        }

        List<InttraSchedule> schedules = new ArrayList<>();
        for(TransactionType transaction : transactions) {
            InttraSchedule schedule = createInttraSchedule(transaction);
            schedules.add(schedule);
        }
        return schedules;
    }


    private InttraSchedule createInttraSchedule(TransactionType transaction) {
        InttraSchedule inttraSchedule = new InttraSchedule();

        if (transaction.getSchedules() != null && !transaction.getSchedules().isEmpty()) {
            inttraSchedule.setScac(transaction.getSchedules().get(0).getCarrier().getCode());
            inttraSchedule.setServiceName(transaction.getSchedules().get(0).getService().getDescription());
            inttraSchedule.setVesselName(transaction.getSchedules().get(0).getTransportationMeansName());
            inttraSchedule.setVoyageNumber(transaction.getSchedules().get(0).getVoyages().get(0).getDescription());
            inttraSchedule.setImoNumber(transaction.getSchedules().get(0).getImoNumber());
            inttraSchedule.setLegs(createInttraLegs(transaction.getSchedules()));
            setOriginAndDestinationDetails(inttraSchedule, transaction.getSchedules());
        }
        return inttraSchedule;
    }


    private List<InttraLeg> createInttraLegs(List<ScheduleType> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            return Collections.emptyList();
        }

        return schedules
                .stream()
                .map(this::setInttraLeg)
                .collect(Collectors.toList());
    }


    private InttraLeg setInttraLeg(ScheduleType schedule) {
        InttraLeg inttraLeg = new InttraLeg();
        List<CallType> mscLegs = schedule.getCalls();

        inttraLeg.setSequence(schedule.getSeqNo());
        inttraLeg.setTransportID(schedule.getImoNumber());
        inttraLeg.setServiceName(schedule.getService().getDescription());
        inttraLeg.setTransportName(schedule.getTransportationMeansName());
        inttraLeg.setConveyanceNumber(schedule.getVoyages().get(0).getDescription());
        inttraLeg.setTransportType(LINER);
        if (mscLegs != null && !mscLegs.isEmpty()) {
            inttraLeg.setTransshipmentIndicator(true);
            mscLegs.forEach(mscLeg -> setArrivalAndDepartureDetails(inttraLeg, mscLeg));
        } else {
            inttraLeg.setTransshipmentIndicator(false);
        }
        return inttraLeg;
    }


    private void setOriginAndDestinationDetails(InttraSchedule inttraSchedule, List<ScheduleType> schedules) {
        int lastLeg = schedules.size() - 1;
        List<CallType> firstLegCalls = schedules.get(0).getCalls();
        List<CallType> lastLegCalls = schedules.get(lastLeg).getCalls();

        CallType firstLastLeg = firstLegCalls.stream()
                .filter(call -> ("POL".equalsIgnoreCase(call.getType())))
                .findAny()
                .orElse(null);
        CallType mscLastLeg = lastLegCalls.stream()
                .filter(call -> ("POD".equalsIgnoreCase(call.getType())))
                .findAny()
                .orElse(null);

        if (firstLastLeg != null) {
            inttraSchedule.setOriginUnloc(firstLastLeg.getCode());
            inttraSchedule.setOriginTerminal(firstLastLeg.getEhf().getDescription());
            for (CallDateType callDate: firstLastLeg.getCallDates()) {
                setCallDateTimeForFields(inttraSchedule, callDate.getType(), callDate.getCallDateTime());
            }
        }

        if (mscLastLeg != null) {
            inttraSchedule.setDestinationUnloc(mscLastLeg.getCode());
            inttraSchedule.setDestinationTerminal(mscLastLeg.getEhf().getDescription());
            for (CallDateType callDate: mscLastLeg.getCallDates()) {
                if ("ETA".equalsIgnoreCase(callDate.getType())) {
                    inttraSchedule.setDestinationArrivalDate(parseDate(callDate.getCallDateTime()));
                }
            }
        }
        inttraSchedule.setScheduleType((lastLeg > 0) ? "transshipment" : "direct");
    }


    private void setCallDateTimeForFields(InttraSchedule inttraSchedule, String type, String callDateTime) {
        switch (type) {
            case "ETD":
                inttraSchedule.setOriginDepartureDate(parseDate(callDateTime));
                break;
            case "CYCUTOFF":
                inttraSchedule.setTerminalCutoff(parseDate(callDateTime));
                break;
            case "REFCUTOFF":
                inttraSchedule.setReeferCutoff(parseDate(callDateTime));
                break;
            case "DCCUTOFF":
                inttraSchedule.setHazBkCutoff(parseDate(callDateTime));
                break;
            case "SI":
                inttraSchedule.setSiCutoff(parseDate(callDateTime));
                break;
            case "VGM":
                inttraSchedule.setVgmCutoff(parseDate(callDateTime));
                break;
        }
    }


    private void setArrivalAndDepartureDetails(InttraLeg inttraLeg, CallType call) {
        if ("POL".equalsIgnoreCase(call.getType())) {
            inttraLeg.setDepartureUnloc(call.getCode());
            inttraLeg.setDepartureTerminal(call.getEhf().getDescription());
            for (CallDateType callDate: call.getCallDates()) {
                if ("ETD".equalsIgnoreCase(callDate.getType())) {
                    inttraLeg.setDepartureDate(parseDate(callDate.getCallDateTime()));
                }
            }
        }

        if ("POD".equalsIgnoreCase(call.getType())) {
            inttraLeg.setArrivalUnloc(call.getCode());
            inttraLeg.setArrivalTerminal(call.getEhf().getDescription());
            for (CallDateType callDate: call.getCallDates()) {
                if ("ETA".equalsIgnoreCase(callDate.getType())) {
                    inttraLeg.setArrivalDate(parseDate(callDate.getCallDateTime()));
                }
            }
        }
    }


    private LocalDateTime parseDate(String mscDateValue) {
        try {
            if (Strings.isNullOrEmpty(mscDateValue)) {
                return null;
            }
            return LocalDateTime.parse(mscDateValue, MSC_RESPONSE_DATE_FORMATTER);
        } catch (Exception e) {
            log.warn("Could not parse {} with date value {}, using ISO_OFFSET_DATE_TIME (\"yyyy-MM-dd'T'HH:mm:ssxxx\") format", mscDateValue);
            return null;
        }
    }

}
