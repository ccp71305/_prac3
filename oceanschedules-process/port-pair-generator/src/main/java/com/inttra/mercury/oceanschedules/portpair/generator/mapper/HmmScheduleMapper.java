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
import com.inttra.mercury.oceanschedules.process.common.model.external.hmm.HmmResponse;
import com.inttra.mercury.oceanschedules.process.common.model.external.hmm.InLand;
import com.inttra.mercury.oceanschedules.process.common.model.external.hmm.ResultData;
import com.inttra.mercury.oceanschedules.process.common.model.external.hmm.Vessel;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.process.common.SharedUtil.*;

@Slf4j
public class HmmScheduleMapper implements InttraSchedulesMapper {

    private final CarrierConfig hmmCarrierConfig;
    private final EnrichmentService enrichmentService;

    private static final String TBD = "TBD";
    private static final String HMM_SCAC = "HDMU";

    @Inject
    public HmmScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                             @Named("hmm") CarrierConfig hmmCarrierConfig, EnrichmentService enrichmentService) {

        this.hmmCarrierConfig = hmmCarrierConfig;
        this.enrichmentService = enrichmentService;
    }


    @Override
    public List<String> getScacCodes() {
        return hmmCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {

        HmmResponse carrierResponse = ObjectMapperUtil.fromJsonString(externalAPIResponse.getCarrierAPIResponse(), HmmResponse.class);
        if (carrierResponse != null && carrierResponse.getResultData() != null && !carrierResponse.getResultData().isEmpty()) {
            return carrierResponse.getResultData()
                    .parallelStream()
                    .map(this::createInttraSchedule)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }

    private InttraSchedule createInttraSchedule(ResultData resultData) {
        List<InttraLeg> inttraLegs = createlegs(resultData);
        int noOfLegs = inttraLegs.size();

        Optional<InttraLeg> firstInttraLeg = Optional.ofNullable(inttraLegs.isEmpty() ? null : inttraLegs.get(0));
        Optional<InttraLeg> firstInttraLinerLeg = getFirstInttraLinerLeg(inttraLegs);
        Optional<InttraLeg> lastInttraLeg = Optional.ofNullable(inttraLegs.isEmpty() ? null : inttraLegs.get(noOfLegs - 1));

        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac(HMM_SCAC)
                .serviceName(firstInttraLinerLeg.map(InttraLeg::getServiceName).orElse(null))
                .vesselName(firstInttraLinerLeg.map(InttraLeg::getTransportName).orElse(null))
                .voyageNumber(firstInttraLinerLeg.map(InttraLeg::getConveyanceNumber).orElse(null))
                .imoNumber(firstInttraLinerLeg.map(InttraLeg::getTransportID).orElse(null))
                .originUnloc(firstInttraLeg.map(InttraLeg::getDepartureUnloc).orElse(null))
                .originDepartureDate(firstInttraLeg.map(InttraLeg::getDepartureDepartureDate).orElse(null))
                .destinationUnloc(lastInttraLeg.map(InttraLeg::getArrivalUnloc).orElse(null))
                .destinationArrivalDate(lastInttraLeg.map(InttraLeg::getArrivalArrivalDate).orElse(null))
                .terminalCutoff(Optional.ofNullable(resultData.getCargoCutOffTime()).map(this::formatDate).orElse(null))
                .siCutoff(Optional.ofNullable(resultData.getDocuCutOffTime()).map(this::formatDate).orElse(null))
                .legs(inttraLegs)
                .build();
        enrichmentService.enrichInttraSchedule(inttraSchedule);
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
                .departureDepartureDate(formatDate(hmmInland.getFromLocationDepatureDate()))
                .arrivalUnloc(hmmInland.getToUnLocationCode())
                .arrivalArrivalDate(formatDate(hmmInland.getToLocationArrivalDate()))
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
                .departureDepartureDate(formatDate(vessel.getVesselDepartureDate()))
                .arrivalUnloc(vessel.getDischargePortCode())
                .arrivalArrivalDate(formatDate(vessel.getVesselArrivalDate()))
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
