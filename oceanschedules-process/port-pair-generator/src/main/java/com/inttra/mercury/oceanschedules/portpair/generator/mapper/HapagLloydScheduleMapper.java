package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd.CutOffTime;
import com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd.HapagLloydResponse;
import com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd.Leg;
import com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd.ServicePartner;
import com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd.Transport;
import com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd.Vessel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class HapagLloydScheduleMapper implements InttraSchedulesMapper {
    public static final String HL_SCAC = "HLCU";
    public static final String VESSEL = "VESSEL";
    private static final Pattern ISO_UTC_DATE_TIME_PATTERN = Pattern
            .compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z$");
    private static final Pattern ISO_OFFSET_DATE_TIME_PATTERN = Pattern
            .compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\+|\\-)\\d{2}:\\d{2}$");
    private static final DateTimeFormatter ISO_OFFSET_DATE_TIME_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    private static final String TERMINALCUTOFFDATETIMECODE = "FCO";
    private static final String SICUTOFFDATETIMECODE = "DCO";
    private static final String HAZBKCUTOFFDATETIMECODE = "DGC";
    private static final String VGMCUTOFFDATETIMECODE = "VCO";
    private static final String REEFERCUTOFFDATETIMECODE = "RCO";
    private static final String DEFAULTVESSELIMO = "9999999";
    private static final String NON_VESSEL_TRANSPORT_ID = "N/A";
    private static final String TBD = "TBD";

    private final CarrierConfig hapagCarrierConfig;
    private final EnrichmentService enrichmentService;

    @Inject
    public HapagLloydScheduleMapper(PortPairGeneratorConfig config, APIClient client,
            @Named("hapaglloyd") CarrierConfig hapagCarrierConfig, EnrichmentService enrichmentService) {

        this.hapagCarrierConfig = hapagCarrierConfig;
        this.enrichmentService = enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return hapagCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {

        List<HapagLloydResponse> hlSchedules = ObjectMapperUtil.fromJsonArrayString(
                externalAPIResponse.getCarrierAPIResponse(), new TypeReference<List<HapagLloydResponse>>() {
                });
        if (hlSchedules != null && !hlSchedules.isEmpty()) {
            return hlSchedules
                    .parallelStream()
                    .map(this::createInttraSchedule)
                    .filter(inttraSchedule -> null != inttraSchedule)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();

    }

    private InttraSchedule createInttraSchedule(HapagLloydResponse hlSchedule) {
        try {
            List<Leg> HlLegs = hlSchedule.getLegs();
            if (isHlLegsValid(HlLegs)) {
                List<InttraLeg> inttraLegs = createlegs(HlLegs);
                Optional<InttraLeg> linerLeg = getFirstInttraLinerLeg(inttraLegs);

                String originUnloc = hlSchedule.getPlaceOfReceipt() != null
                        && hlSchedule.getPlaceOfReceipt().getLocation() != null
                                ? hlSchedule.getPlaceOfReceipt().getLocation().getUNLocationCode()
                                : null;

                String destinationUnloc = hlSchedule.getPlaceOfDelivery() != null
                        && hlSchedule.getPlaceOfDelivery().getLocation() != null
                                ? hlSchedule.getPlaceOfDelivery().getLocation().getUNLocationCode()
                                : null;

                InttraSchedule inttraSchedule = InttraSchedule.builder()
                        .scac(HL_SCAC)
                        .serviceName(linerLeg.map(InttraLeg::getServiceName).orElse(null))
                        .vesselName(linerLeg.map(InttraLeg::getTransportName).orElse(null))
                        .voyageNumber(linerLeg.map(InttraLeg::getConveyanceNumber).orElse(null))
                        .imoNumber(linerLeg.map(InttraLeg::getTransportID).orElse(null))
                        .originUnloc(originUnloc)
                        .destinationUnloc(destinationUnloc)
                        .originDepartureDate(getDateTime(originUnloc, hlSchedule.getPlaceOfReceipt().getDateTime()))
                        .destinationArrivalDate(getDateTime(destinationUnloc, hlSchedule.getPlaceOfDelivery().getDateTime()))
                        .legs(inttraLegs)
                        .build();

                setCutOffDates(hlSchedule.getCutOffTimes(), inttraSchedule);
                enrichmentService.enrichInttraSchedule(inttraSchedule);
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
        if (date == null || date.isEmpty()) {
            return null;
        }
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(date, ISO_OFFSET_DATE_TIME_FORMATTER);
            return localDateTime;
        } catch (Exception e) {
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
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> SharedUtil.LINER.equals(inttraLeg.getTransportType())).findFirst().orElse(null));
    }

    private List<InttraLeg> createlegs(List<Leg> hlLegs) {
        AtomicInteger sequence = new AtomicInteger();
        return hlLegs
                .stream()
                .map(hlLeg -> {
                    sequence.getAndIncrement();
                    try {
                        Transport transport = hlLeg.getTransport();
                        Vessel vessel = transport != null ? transport.getVessel() : null;
                        ServicePartner servicePartner = transport != null && transport.getServicePartners() != null
                                && !transport.getServicePartners().isEmpty() ? transport.getServicePartners().get(0)
                                        : null;

                        String modeOfTransport = transport != null ? transport.getModeOfTransport() : null;
                        String vesselIMONumber = vessel != null ? vessel.getVesselIMONumber() : null;
                        String vesselName = vessel != null ? vessel.getName() : null;
                        String carrierExportVoyageNumber = servicePartner != null
                                ? servicePartner.getCarrierExportVoyageNumber()
                                : null;

                        boolean isVesselMode = VESSEL.equalsIgnoreCase(modeOfTransport);
                        boolean vesselNameMissing = StringUtils.isBlank(vesselName);
                        boolean vesselIMOMissing = StringUtils.isBlank(vesselIMONumber);

                        String transportID;
                        if (isVesselMode) {
                            transportID = !vesselIMOMissing ? vesselIMONumber : DEFAULTVESSELIMO;
                        } else {
                            transportID = NON_VESSEL_TRANSPORT_ID;
                        }

                        boolean isVesselWithNoNameOrIMO = isVesselMode && vesselNameMissing && vesselIMOMissing;
                        String transportType = (!isVesselMode || isVesselWithNoNameOrIMO) ? modeOfTransport
                                : SharedUtil.LINER;

                        String transportName;
                        if (isVesselMode) {
                            transportName = vesselNameMissing ? TBD : vesselName;
                        } else {
                            transportName = modeOfTransport;
                        }

                        String conveyanceNumber = StringUtils.isNotBlank(carrierExportVoyageNumber)
                                ? carrierExportVoyageNumber
                                : TBD;

                        return InttraLeg.builder()
                                .sequence(sequence.get())
                                .transportID(transportID)
                                .serviceName(servicePartner != null ? servicePartner.getCarrierServiceCode() : null)
                                .transportType(transportType)
                                .transportName(transportName)
                                .conveyanceNumber(conveyanceNumber)
                                .departureUnloc(hlLeg.getDeparture().getLocation().getUNLocationCode())
                                .departureDepartureDate(
                                        getDateTime(hlLeg.getDeparture().getLocation().getUNLocationCode(),
                                                hlLeg.getDeparture().getDateTime()))
                                .arrivalUnloc(hlLeg.getArrival().getLocation().getUNLocationCode())
                                .arrivalArrivalDate(getDateTime(hlLeg.getArrival().getLocation().getUNLocationCode(),
                                        hlLeg.getArrival().getDateTime()))
                                .transshipmentIndicator(sequence.get() != 1)
                                .build();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .collect(Collectors.toList());

    }

    public LocalDateTime getDateTime(String unLocationCode, String hlResponseDataTime) throws Exception {
        if (StringUtils.isBlank(hlResponseDataTime)) {
            return null;
        }
        LocalDateTime localDateTime = null;
        try {
            if (ISO_OFFSET_DATE_TIME_PATTERN.matcher(hlResponseDataTime).matches()) {
                localDateTime = LocalDateTime.parse(hlResponseDataTime, ISO_OFFSET_DATE_TIME_FORMATTER);
            } else if (ISO_UTC_DATE_TIME_PATTERN.matcher(hlResponseDataTime).matches()) {
                log.warn("Hapag Lloyd response datetime is without timezone info. Assuming the time is in UTC for unlocode: {}", unLocationCode);
                localDateTime = OffsetDateTime.parse(hlResponseDataTime).toLocalDateTime();
            } else {
                throw new Exception("Invalid dateTime format");
            }
            return localDateTime;
        } catch (Exception e) {
            log.error("Failed to set time {} for unlocode {} due to exception {}", hlResponseDataTime, unLocationCode, e.getMessage());
            throw new Exception("Failed to set time with error" + e.getMessage());
        }
    }
}
