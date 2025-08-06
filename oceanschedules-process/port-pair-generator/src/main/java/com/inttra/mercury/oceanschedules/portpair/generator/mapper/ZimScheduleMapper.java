package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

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
import com.inttra.mercury.oceanschedules.process.common.model.external.msc.MSCScheduleRoot;
import com.inttra.mercury.oceanschedules.process.common.model.external.zim.Route;
import com.inttra.mercury.oceanschedules.process.common.model.external.zim.RouteLeg;
import com.inttra.mercury.oceanschedules.process.common.model.external.zim.ZimResponse;
import org.apache.commons.lang3.StringUtils;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ZimScheduleMapper implements InttraSchedulesMapper {

    public static final String ZIM_SCAC = "ZIMU";
    private static final String ORIGIN_DATE_TYPE = "Origin Departure Date";
    private static final String LEG_DEPARTURE_DATE_TYPE = "Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = "Leg Arrival Date";
    private static final String LAND_TRANS = "Land Trans";
    private static final String FEEDER = "Feeder";
    private static final DateTimeFormatter ZIM_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    private final CarrierConfig zimCarrierConfig;
    private final EnrichmentService enrichmentService;


    @Inject
    public ZimScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                             @Named("zim") CarrierConfig zimCarrierConfig, EnrichmentService enrichmentService) {

        this.zimCarrierConfig = zimCarrierConfig;
        this.enrichmentService = enrichmentService;
    }
    @Override
    public List<String> getScacCodes() {
        return zimCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {

        ZimResponse zimResponse = ObjectMapperUtil.fromJsonString(externalAPIResponse.getCarrierAPIResponse(), ZimResponse.class);
        List<Route> zimRoutes = zimResponse.getResponse().getRoutes();
        if (zimRoutes != null && !zimRoutes.isEmpty()) {
            return zimRoutes
                    .parallelStream()
                    .map(this::createInttraSchedule)
                    .collect(Collectors.toSet());
        }

        return  Collections.emptySet();
    }



    private InttraSchedule createInttraSchedule(Route route){

        List<RouteLeg> routeLegs = route.getRouteLegs();
        List<InttraLeg> inttraLegs = createlegs(route);
        int noOfLegs = inttraLegs.size();
        Optional<InttraLeg> firstNonLandTransInttraLeg = getFirstNonLandTransInttraLeg(inttraLegs);
        Optional<InttraLeg> firstNonLandTransAndNonFeederInttraLeg = getFirstNonLandTransAndNonFeederInttraLeg(inttraLegs);
        Optional<InttraLeg> firstInttraLeg = Optional.ofNullable(inttraLegs.get(0));
        Optional<RouteLeg> firstZimLeg = Optional.ofNullable(routeLegs.get(0));
        Optional<InttraLeg> lastInttraLeg = Optional.ofNullable(inttraLegs.get(noOfLegs - 1));
        Boolean isFirstInttraLegLandTrans = firstInttraLeg.isPresent() && firstInttraLeg.get().getTransportName() != null ? firstInttraLeg.get().getTransportName().equals(LAND_TRANS):Boolean.FALSE;
        Boolean isFirstInttraLegLandTransOrFedder = firstInttraLeg.isPresent() && firstInttraLeg.get().getTransportName() != null ? firstInttraLeg.get().getTransportName().equals(LAND_TRANS) || firstInttraLeg.get().getTransportName().equals(FEEDER):Boolean.FALSE;
        Optional<InttraLeg> vesselLeg = isFirstInttraLegLandTransOrFedder? firstNonLandTransAndNonFeederInttraLeg :firstInttraLeg;
        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac(ZIM_SCAC)
                .serviceName(vesselLeg.map(InttraLeg::getServiceName).orElse(null))
                .vesselName(isFirstInttraLegLandTrans?firstNonLandTransInttraLeg.map(InttraLeg::getTransportName).orElse(null):firstInttraLeg.map(InttraLeg::getTransportName).orElse(null))
                .voyageNumber(isFirstInttraLegLandTransOrFedder ? getFirstConveyenceNumber(inttraLegs) : firstInttraLeg.map(InttraLeg::getConveyanceNumber).orElse(null))
                .imoNumber(vesselLeg.map(InttraLeg::getTransportID).orElse(null))
                .originUnloc(firstInttraLeg.map(InttraLeg::getDepartureUnloc).orElse(null))
                .destinationUnloc(lastInttraLeg.map(InttraLeg::getArrivalUnloc).orElse(null))
                .originDepartureDate(firstInttraLeg.map(InttraLeg::getDepartureDepartureDate).orElse(null))
                .destinationArrivalDate(lastInttraLeg.map(InttraLeg::getArrivalArrivalDate).orElse(null))
                .terminalCutoff(SharedUtil.parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getContainerClosingDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .siCutoff(countryIsUSorNot(routeLegs.get(noOfLegs - 1).getArrivalPort()) ? SharedUtil.parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getUsDocClosingDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER) : SharedUtil.parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getDocClosingDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .hazBkCutoff(SharedUtil.parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getHazardousDocsCutOff).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .vgmCutoff(SharedUtil.parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getVgmClosingDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .reeferCutoff(SharedUtil.parseDate(ORIGIN_DATE_TYPE, formatDate(firstZimLeg.map(RouteLeg::getReeferEntryPortCutOffDate).orElse(null)), ZIM_RESPONSE_DATE_FORMATTER))
                .legs(inttraLegs)
                .build();

        enrichmentService.enrichInttraSchedule(inttraSchedule);
        return inttraSchedule;
    }

    private Optional<InttraLeg> getFirstNonLandTransAndNonFeederInttraLeg(List<InttraLeg> inttraLegs) {
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> !(LAND_TRANS.equals(inttraLeg.getTransportType()) || FEEDER.equals(inttraLeg.getTransportType()))).findFirst().orElse(null));
    }

    private String getFirstConveyenceNumber(List<InttraLeg> inttraLegs) {
        Optional<InttraLeg> firstConveyenceNumberLeg =  Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> inttraLeg.getConveyanceNumber()!=null).findFirst().orElse(null));
        if(firstConveyenceNumberLeg.isPresent()){
            return firstConveyenceNumberLeg.get().getConveyanceNumber();
        }
        return null;
    }

    private Optional<InttraLeg> getFirstLinerLeg(List<InttraLeg> inttraLegs){
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> SharedUtil.LINER.equals(inttraLeg.getTransportType())).findFirst().orElse(null));
    }

    private Optional<InttraLeg> getFirstNonLandTransInttraLeg(List<InttraLeg> inttraLegs){
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> !LAND_TRANS.equals(inttraLeg.getTransportType())).findFirst().orElse(null));
    }


    private List<InttraLeg> createlegs(Route zimRoutes) {
        List<RouteLeg> routeLegs = zimRoutes.getRouteLegs();
        if (routeLegs == null || routeLegs.isEmpty()) {
            return null;
        }
        AtomicInteger sequence = new AtomicInteger();
        return routeLegs
                .stream()
                .map(routeLeg -> {
                    sequence.getAndIncrement();
                    return InttraLeg.builder()
                            .sequence(sequence.get())
                            .transportID(routeLeg.getLloydsCode())
                            .serviceName(routeLeg.getLine())
                            .transportType(StringUtils.isNotEmpty(routeLeg.getLloydsCode()) ? SharedUtil.LINER : routeLeg.getVesselName())
                            .transportName(StringUtils.isNotEmpty(routeLeg.getVesselName())?routeLeg.getVesselName():null)
                            .conveyanceNumber(getConveyanceNumber(routeLeg))
                            .departureUnloc(routeLeg.getDeparturePort())
                            .departureDepartureDate(SharedUtil.parseDate(LEG_DEPARTURE_DATE_TYPE, formatDate(routeLeg.getDepartureDate()), ZIM_RESPONSE_DATE_FORMATTER))
                            .arrivalUnloc(routeLeg.getArrivalPort())
                            .arrivalArrivalDate(SharedUtil.parseDate(LEG_ARRIVAL_DATE_TYPE, formatDate(routeLeg.getArrivalDate()), ZIM_RESPONSE_DATE_FORMATTER))
                            .transshipmentIndicator(sequence.get() != 1)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private String getConveyanceNumber(RouteLeg routeLeg) {
        String conveyanceNumber = (StringUtils.isNotEmpty(routeLeg.getVoyage())?StringUtils.trim(routeLeg.getVoyage()):"") + (StringUtils.isNotEmpty(routeLeg.getLeg())?StringUtils.trim(routeLeg.getLeg()):"");
        return StringUtils.isNotBlank(conveyanceNumber)?conveyanceNumber:null;
    }

    private String formatDate(String date){
        if (StringUtils.isNotEmpty(date)) {
            OffsetDateTime odt = OffsetDateTime.parse(date);
            return ZIM_RESPONSE_DATE_FORMATTER.format(odt);
        }
        else {
            return null;
        }
    }
    private boolean countryIsUSorNot(String unLocCode){
        if (StringUtils.isNotEmpty(unLocCode) && unLocCode.length()>=2) {
            return unLocCode.substring(0, 2).equalsIgnoreCase("US");
        }
        else {
            return false;
        }
    }
}
