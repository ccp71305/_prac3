package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.country.CountryClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.*;
import com.inttra.mercury.oceanschedules.process.common.model.external.msc.*;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
public class MscScheduleMapper implements InttraSchedulesMapper {
    public static final String LINER = "Liner";

    private final CarrierConfig mscCarrierConfig;
    private final EnrichmentService enrichmentService;
    private static final DateTimeFormatter MSC_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Inject
    public MscScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                             @Named("msc") CarrierConfig mscCarrierConfig, EnrichmentService enrichmentService) {

        this.mscCarrierConfig = mscCarrierConfig;
        this.enrichmentService = enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return mscCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {

        MSCScheduleRoot mscScheduleRoot = ObjectMapperUtil.fromJsonString(externalAPIResponse.getCarrierAPIResponse(), MSCScheduleRoot.class);
        if (mscScheduleRoot != null && mscScheduleRoot.getMscSchedule() != null && !mscScheduleRoot.getMscSchedule().getTransactions().isEmpty()) {

            return mscScheduleRoot.getMscSchedule().getTransactions()
                    .parallelStream()
                    .map(this::createInttraSchedule)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        }

        return  Collections.emptySet();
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

            enrichmentService.enrichInttraSchedule(inttraSchedule);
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
            inttraSchedule.setOriginDepartureDate(inttraFirstLeg.getDepartureDepartureDate());
        }

        if (inttraLastLeg != null) {
            inttraSchedule.setDestinationUnloc(inttraLastLeg.getArrivalUnloc());
            inttraSchedule.setDestinationTerminal(inttraLastLeg.getArrivalTerminal());
            inttraSchedule.setDestinationArrivalDate(inttraLastLeg.getArrivalArrivalDate());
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
            for (CallDateType callDate : call.getCallDates()) {
                if ("ETD".equalsIgnoreCase(callDate.getType())) {
                    inttraLeg.setDepartureDepartureDate(parseDate(callDate.getCallDateTime()));
                }
            }
        }

        if ("POD".equalsIgnoreCase(call.getType())) {
            inttraLeg.setArrivalUnloc(call.getCode());
            inttraLeg.setArrivalTerminal(call.getEhf().getDescription());
            for (CallDateType callDate : call.getCallDates()) {
                if ("ETA".equalsIgnoreCase(callDate.getType())) {
                    inttraLeg.setArrivalArrivalDate(parseDate(callDate.getCallDateTime()));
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
