package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.external.evergreen.EvergreenResponse;
import com.inttra.mercury.oceanschedules.process.common.model.external.evergreen.Leg;
import com.inttra.mercury.oceanschedules.process.common.model.external.evergreen.CutOffTime;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.process.common.SharedUtil.*;

@Slf4j
public class EvergreenScheduleMapper implements InttraSchedulesMapper {
    public static final String EVERGREEN_SCAC = "EGLV";
    public static final String VESSEL = "VESSEL";

    private static final String TBD = "TBD";
    private static final String TRANSPORTID = "9999999";

    private final CarrierConfig evergeenCarrierConfig;
    private final EnrichmentService enrichmentService;
    private static final String TERMINALCUTOFFDATETIMECODE = "FCO";
    private static final String VGMCUTOFFDATETIMECODE = "VCO";

    private static final List<DateTimeFormatter> SUPPORTED_DATE_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd")
    );

    @Inject
    public EvergreenScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                                   @Named("evergreen") CarrierConfig evergeenCarrierConfig, EnrichmentService enrichmentService) {
        this.evergeenCarrierConfig = evergeenCarrierConfig;
        this.enrichmentService = enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return evergeenCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {
        List<EvergreenResponse> evergreenResponse = ObjectMapperUtil.fromJsonArrayString(
                externalAPIResponse.getCarrierAPIResponse(),
                new TypeReference<List<EvergreenResponse>>() {
                });
        if (evergreenResponse != null && !evergreenResponse.isEmpty()) {
            return evergreenResponse
                    .parallelStream()
                    .map(this::createInttraSchedule)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }

    private InttraSchedule createInttraSchedule(EvergreenResponse evergreenResponse) {
        List<Leg> evergreenLegs = evergreenResponse.getLegs();
        if (evergreenLegs == null || evergreenLegs.isEmpty()) {
            return null;
        }
        List<InttraLeg> inttraLegs = createlegs(evergreenLegs);
        Optional<InttraLeg> linerLeg = getFirstInttraLinerLeg(inttraLegs);
        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac(EVERGREEN_SCAC)
                .serviceName(linerLeg.map(InttraLeg::getServiceName).orElse(null))
                .vesselName(linerLeg.map(InttraLeg::getTransportName).orElse(null))
                .voyageNumber(linerLeg.map(InttraLeg::getConveyanceNumber).orElse(null))
                .imoNumber(linerLeg.map(InttraLeg::getTransportID).orElse(null))
                .originUnloc(evergreenResponse.getPlaceOfReceipt().getLocation().getUNLocationCode())
                .destinationUnloc(evergreenResponse.getPlaceOfDelivery().getLocation().getUNLocationCode())
                .originDepartureDate(parseEvergreenResponseDate(evergreenResponse.getPlaceOfReceipt().getDateTime()))
                .destinationArrivalDate(parseEvergreenResponseDate(evergreenResponse.getPlaceOfDelivery().getDateTime()))
                .legs(inttraLegs)
                .build();
        setCutOffDates(evergreenResponse.getCutOffTimes(), inttraSchedule);
        enrichmentService.enrichInttraSchedule(inttraSchedule);
        return inttraSchedule;
    }

    private void setCutOffDates(List<CutOffTime> cutOffTimes, InttraSchedule inttraSchedule) {
        Map<String, String> cutOffMap = createCutOffMap(cutOffTimes);

        inttraSchedule.setTerminalCutoff(parseEvergreenResponseDate(cutOffMap.get(TERMINALCUTOFFDATETIMECODE)));
        inttraSchedule.setVgmCutoff(parseEvergreenResponseDate(cutOffMap.get(VGMCUTOFFDATETIMECODE)));
    }

    private Map<String, String> createCutOffMap(List<CutOffTime> cutOffTimes) {
        if (cutOffTimes == null || cutOffTimes.isEmpty()) {
            return Collections.emptyMap();
        }
        return cutOffTimes.stream()
                .collect(Collectors.toMap(CutOffTime::getCutOffDateTimeCode, CutOffTime::getCutOffDateTime));
    }

    private List<InttraLeg> createlegs(List<Leg> evergreenLegs) {
        AtomicInteger sequence = new AtomicInteger();
        return evergreenLegs
                .stream()
                .map(evergreenLeg -> {
                    Boolean isLiner = VESSEL.equalsIgnoreCase(evergreenLeg.getTransport().getModeOfTransport());
                    Boolean carrierExportVoyageNumberPresent = null != evergreenLeg.getTransport().getServicePartners() && StringUtils.isNotEmpty(evergreenLeg.getTransport().getServicePartners().get(0).getCarrierExportVoyageNumber());
                    sequence.getAndIncrement();
                    return InttraLeg.builder()
                            .sequence(sequence.get())
                            .transportID(TRANSPORTID)
                            .serviceName(evergreenLeg.getTransport().getServicePartners().get(0).getCarrierServiceCode())
                            .transportType(isLiner ? LINER : evergreenLeg.getTransport().getModeOfTransport())
                            .transportName(isLiner ? evergreenLeg.getTransport().getVessel().getName() : evergreenLeg.getTransport().getModeOfTransport())
                            .conveyanceNumber(!isLiner || (isLiner && carrierExportVoyageNumberPresent) ? evergreenLeg.getTransport().getServicePartners().get(0).getCarrierExportVoyageNumber() : TBD)
                            .departureUnloc(evergreenLeg.getDeparture().getLocation().getUNLocationCode())
                            .departureDepartureDate(parseEvergreenResponseDate(evergreenLeg.getDeparture().getDateTime()))
                            .arrivalUnloc(evergreenLeg.getArrival().getLocation().getUNLocationCode())
                            .arrivalArrivalDate(parseEvergreenResponseDate(evergreenLeg.getArrival().getDateTime()))
                            .transshipmentIndicator(sequence.get() != 1)
                            .build();
                }).collect(Collectors.toList());
    }


    private static LocalDateTime parseEvergreenResponseDate(String evergreenDate) {
        if (evergreenDate == null) {
            return null;
        }
        for (DateTimeFormatter formatter : SUPPORTED_DATE_FORMATTERS) {
            try {
                // Try parsing as LocalDateTime
                return LocalDateTime.parse(evergreenDate, formatter);
            } catch (Exception e) {
                // Try parsing as LocalDate, then convert to LocalDateTime
                try {
                    LocalDate date = LocalDate.parse(evergreenDate, formatter);
                    return date.atStartOfDay();
                } catch (Exception ignored) {
                }
            }
        }
        log.warn("Failed to parse Evergreen date string: {}", evergreenDate);
        return null;
    }

    private Optional<InttraLeg> getFirstInttraLinerLeg(List<InttraLeg> inttraLegs) {
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> LINER.equals(inttraLeg.getTransportType())).findFirst().orElse(null));
    }

}
