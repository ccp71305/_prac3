package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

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
import com.inttra.mercury.oceanschedules.process.common.model.external.neptune.Funresponse;
import com.inttra.mercury.oceanschedules.process.common.model.external.neptune.NeptunePortPair;
import com.inttra.mercury.oceanschedules.process.common.model.external.neptune.NeptuneResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
public class NeptuneScheduleMapper implements InttraSchedulesMapper {

    private static final String NEPTUNE_RESPONSE_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss.S";
    private static final DateTimeFormatter NEPTUNE_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern(NEPTUNE_RESPONSE_DATE_PATTERN);

    public static final String NEPTUNE_SCAC = "NPDT";
    private static final String LINER = "Liner";
    private static final String MAINLINE = "Mainline";
    private static final String DEFAULTIMONUMBER = "9999999";


    private final CarrierConfig neptuneCarrierConfig;
    private final EnrichmentService enrichmentService;


    @Inject
    public NeptuneScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                                 @Named("neptune") CarrierConfig neptuneCarrierConfig, EnrichmentService enrichmentService) {

        this.neptuneCarrierConfig = neptuneCarrierConfig;
        this.enrichmentService = enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return neptuneCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {

        NeptuneResponse carrierResponse = ObjectMapperUtil.fromJsonString(externalAPIResponse.getCarrierAPIResponse(), NeptuneResponse.class);
        if (carrierResponse != null && carrierResponse.getFunresponse() != null && !carrierResponse.getFunresponse().isEmpty()) {
            return carrierResponse.getFunresponse()
                    .parallelStream()
                    .map(this::createInttraSchedule)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }


    private InttraSchedule createInttraSchedule(Funresponse neptuneSchedule) {
        List<InttraLeg> inttraLegs = createlegs(neptuneSchedule);
        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac(NEPTUNE_SCAC)
                .serviceName(neptuneSchedule.getServiceName())
                .vesselName(neptuneSchedule.getVesselName())
                .voyageNumber((neptuneSchedule.getVoyageNumber() != null ? neptuneSchedule.getVoyageNumber() : "") + (neptuneSchedule.getBound() != null ? neptuneSchedule.getBound() : ""))
                .imoNumber(StringUtils.isNotBlank(neptuneSchedule.getVesselImo()) ? neptuneSchedule.getVesselImo() : DEFAULTIMONUMBER)
                .originUnloc(neptuneSchedule.getOrigin())
                .destinationUnloc(neptuneSchedule.getDelivery())
                .originDepartureDate(parseNeptuneDate(neptuneSchedule.getEtd()))
                .destinationArrivalDate(parseNeptuneDate(neptuneSchedule.getEta()))
                .legs(inttraLegs)
                .build();

        enrichmentService.enrichInttraSchedule(inttraSchedule);
        return inttraSchedule;
    }

    private List<InttraLeg> createlegs(Funresponse neptuneSchedules) {
        List<NeptunePortPair> portPairs = neptuneSchedules.getNeptunePortPairs();
        if (portPairs == null || portPairs.isEmpty()) {
            return null;
        }
        AtomicInteger sequence = new AtomicInteger();
        return portPairs
                .stream()
                .map(portPair -> {
                    boolean isLiner = MAINLINE.equalsIgnoreCase(portPair.getScheduleType());
                    sequence.getAndIncrement();
                    return InttraLeg.builder()
                            .sequence(sequence.get())
                            .transportID(StringUtils.isNotBlank(portPair.getVesselImo()) ? portPair.getVesselImo() : (isLiner ? DEFAULTIMONUMBER : null))
                            .serviceName(portPair.getServiceName())
                            .transportType(isLiner ? LINER : portPair.getScheduleType())
                            .transportName(isLiner ? portPair.getVesselName() : portPair.getScheduleType())
                            .conveyanceNumber((portPair.getVoyageNumber() != null ? portPair.getVoyageNumber() : "") + (portPair.getBound() != null ? portPair.getBound() : ""))
                            .departureUnloc(portPair.getPol())
                            .departureTerminal(portPair.getPolTerminalName())
                            .departureDepartureDate(parseNeptuneDate(portPair.getEtd()))
                            .arrivalUnloc(portPair.getPod())
                            .arrivalTerminal(portPair.getPodTerminalName())
                            .arrivalArrivalDate(parseNeptuneDate(portPair.getEta()))
                            .transshipmentIndicator(sequence.get() != 1)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private LocalDateTime parseNeptuneDate(String dateStr) {
        if (StringUtils.isBlank(dateStr)) {
            log.warn("Date string is blank or null: [{}]", dateStr);
            return null;
        }
        try {
            return LocalDateTime.parse(dateStr, NEPTUNE_RESPONSE_DATE_FORMATTER);
        } catch (Exception e) {
            log.error("Failed to parse Neptune date [{}]: {}", dateStr, e.getMessage());
            return null;
        }
    }

}
