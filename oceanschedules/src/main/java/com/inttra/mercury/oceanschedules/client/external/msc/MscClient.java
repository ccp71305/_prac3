package com.inttra.mercury.oceanschedules.client.external.msc;


import com.google.common.base.Strings;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.msc.auth.MscAuthClient;
import com.inttra.mercury.oceanschedules.client.external.msc.auth.model.MscToken;
import com.inttra.mercury.oceanschedules.client.external.msc.model.*;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import lombok.extern.slf4j.Slf4j;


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
                     MscAuthClient mscAuthClient, RealTimeCacheDao realTimeCacheDao) {
        super(externalServiceDefinition, client, elasticSearchClient,realTimeCacheDao);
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
        MscToken token = mscAuthClient.getToken();
        headers.add("Authorization", "Bearer " + token.getAccess_token());
        return headers;
    }


    private void getMscRequestToDate(MultivaluedMap<String, Object> mscRequest, Map<String, Object> inputQueryParam) {
        LocalDate fromDate = LocalDate.parse((String) inputQueryParam.get(SEARCH_DATE), MSC_REQUEST_DATE_FORMATTER);
        Integer weeksOut = (Integer)inputQueryParam.get(WEEKS_OUT);
        int days = weeksOut * 7;

        LocalDate toDate = fromDate.plusDays(days);
        mscRequest.add(MSC_SEARCH_FROM_DATE, fromDate);
        mscRequest.add(MSC_SEARCH_TO_DATE, toDate);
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
        if (null == transactions || transactions.isEmpty()) {
            return Collections.emptyList();
        }

        return transactions
                .parallelStream()
                .map(this::createInttraSchedule)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }


    private InttraSchedule createInttraSchedule(TransactionType transaction) {
        InttraSchedule inttraSchedule = new InttraSchedule();

        if (transaction.getSchedules() != null && !transaction.getSchedules().isEmpty()) {
            ScheduleType scheduleType = transaction.getSchedules().get(0);

            inttraSchedule.setScac(scheduleType.getCarrier().getCode());
            inttraSchedule.setServiceName(scheduleType.getService().getDescription());
            inttraSchedule.setVesselName(scheduleType.getTransportationMeansName());
            inttraSchedule.setVoyageNumber(scheduleType.getVoyages().get(0).getDescription());
            inttraSchedule.setImoNumber(scheduleType.getImoNumber());
            inttraSchedule.setLegs(createInttraLegs(transaction.getSchedules()));

            setOriginAndDestinationDetails(inttraSchedule);
            setCutOffDates(inttraSchedule, scheduleType);

            if (inttraSchedule.getLegs() != null) {
                if (inttraSchedule.getLegs().size() <= 1) {
                    inttraSchedule.setLegs(null);
                    inttraSchedule.setScheduleType("direct");
                } else {
                    inttraSchedule.setScheduleType("transshipment");
                }
            }
            return inttraSchedule;
        }
        return null;
    }


    private List<InttraLeg> createInttraLegs(List<ScheduleType> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            return Collections.emptyList();
        }

        AtomicInteger counter = new AtomicInteger();
        return schedules
                .stream()
                .map(schedule -> {
                    int sequence = counter.incrementAndGet();
                    InttraLeg inttraLeg = setInttraLeg(schedule);
                    inttraLeg.setSequence(sequence);
                    inttraLeg.setTransshipmentIndicator(sequence > 1);
                    return inttraLeg;
                })
                .collect(Collectors.toList());
    }


    private InttraLeg setInttraLeg(ScheduleType schedule) {
        InttraLeg inttraLeg = new InttraLeg();
        List<CallType> mscPorts = schedule.getCalls();

        inttraLeg.setTransportID(schedule.getImoNumber());
        inttraLeg.setServiceName(schedule.getService().getDescription());
        inttraLeg.setTransportName(schedule.getTransportationMeansName());
        inttraLeg.setConveyanceNumber(schedule.getVoyages().get(0).getDescription());
        inttraLeg.setTransportType(LINER);
        if (mscPorts != null && !mscPorts.isEmpty()) {
            mscPorts.forEach(mscPort -> setArrivalAndDepartureDetails(inttraLeg, mscPort));
        }
        return inttraLeg;
    }


    private void setOriginAndDestinationDetails(InttraSchedule inttraSchedule) {
        int lastLeg = inttraSchedule.getLegs().size() - 1;
        InttraLeg inttraFirstLeg = inttraSchedule.getLegs().get(0);
        InttraLeg inttraLastLeg = inttraSchedule.getLegs().get(lastLeg);

        if (inttraFirstLeg != null) {
            inttraSchedule.setOriginUnloc(inttraFirstLeg.getDepartureUnloc());
            inttraSchedule.setOriginTerminal(inttraFirstLeg.getDepartureTerminal());
            inttraSchedule.setOriginDepartureDate(inttraFirstLeg.getDepartureDate());
        }

        if (inttraLastLeg != null) {
            inttraSchedule.setDestinationUnloc(inttraLastLeg.getArrivalUnloc());
            inttraSchedule.setDestinationTerminal(inttraLastLeg.getArrivalTerminal());
            inttraSchedule.setDestinationArrivalDate(inttraLastLeg.getArrivalDate());
        }
    }


    private void setCutOffDates(InttraSchedule inttraSchedule, ScheduleType scheduleType) {
        CallType call = scheduleType.getCalls().get(0);

        if (call != null) {
            for (CallDateType callDateType : call.getCallDates()) {
                switch (callDateType.getType()) {
                    case "CYCUTOFF":
                        inttraSchedule.setTerminalCutoff(parseDate(callDateType.getCallDateTime()));
                        break;
                    case "REFCUTOFF":
                        inttraSchedule.setReeferCutoff(parseDate(callDateType.getCallDateTime()));
                        break;
                    case "DCCUTOFF":
                        inttraSchedule.setHazBkCutoff(parseDate(callDateType.getCallDateTime()));
                        break;
                    case "SI":
                        inttraSchedule.setSiCutoff(parseDate(callDateType.getCallDateTime()));
                        break;
                    case "VGM":
                        inttraSchedule.setVgmCutoff(parseDate(callDateType.getCallDateTime()));
                        break;
                }
            }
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
