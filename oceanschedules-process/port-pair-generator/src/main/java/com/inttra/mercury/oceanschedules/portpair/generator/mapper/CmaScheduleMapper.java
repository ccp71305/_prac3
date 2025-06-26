package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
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
import com.inttra.mercury.oceanschedules.process.common.model.external.cma.*;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
@Slf4j
public class CmaScheduleMapper implements  InttraSchedulesMapper{

    private static final DateTimeFormatter CMA_RESPONSE_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
    public static final String CMA_TERMINAL_FACILITY = "Shipping Terminal";

    private final CarrierConfig hapagCarrierConfig;
    private final EnrichmentService enrichmentService;

    private static final ImmutableMap<String, String> shippingCompanyToScac =
            ImmutableMap.of(
                    "0001", "CMDU",
                    "0002", "ANNU",
                    "0011", "CHNL",
                    "0015", "APLU");

    @Inject
    public CmaScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                             @Named("cma") CarrierConfig hapagCarrierConfig, EnrichmentService enrichmentService) {

        this.hapagCarrierConfig = hapagCarrierConfig;
        this.enrichmentService = enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return hapagCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {

        List<CmaResult> carrierResponse = ObjectMapperUtil.fromJsonArrayString(externalAPIResponse.getCarrierAPIResponse(), new TypeReference<List<CmaResult>>() {});
        if (carrierResponse != null && !carrierResponse.isEmpty()) {
            return carrierResponse
                    .parallelStream()
                    .filter(Objects::nonNull)
                    .map(this::createInttraSchedule)
                    .collect(Collectors.toSet());
        }


        return Set.of();
    }

    private InttraSchedule createInttraSchedule(CmaResult cmaSchedule) {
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
        enrichmentService.enrichInttraSchedule(schedule);
        return schedule;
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
            inttraLeg.setDepartureDepartureDate(parseDate("departureDate", origin.getDepartureDateLocal()));
        }
    }

    private void setDestination(InttraLeg inttraLeg, PortDetails destination) {
        if (destination != null) {
            inttraLeg.setArrivalUnloc(getUnlocFromLocation(destination.getLocation()));
            inttraLeg.setArrivalTerminal(getTerminalNameFromLocation(destination.getLocation()));
            inttraLeg.setArrivalArrivalDate(parseDate("arrivalDate", destination.getArrivalDateLocal()));
        }
    }

    private void setTransportation(InttraLeg inttraLeg, Transportation transportation) {
        if (transportation != null) {

            if (transportation.isVessel()) {
                inttraLeg.setTransportType(SharedUtil.LINER);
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
            schedule.setOriginDepartureDate(inttraLeg.getDepartureDepartureDate());

        }
    }

    private void setScheduleArrivalPortAndLegs(InttraSchedule schedule, List<InttraLeg> scheduleLegs) {
        //Set Vessel of schedule to the first Liner
        for (InttraLeg leg: scheduleLegs) {
            if (SharedUtil.LINER.equalsIgnoreCase(leg.getTransportType())) {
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
        schedule.setDestinationArrivalDate(scheduleLegs.get(lastLeg).getArrivalArrivalDate());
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
}
