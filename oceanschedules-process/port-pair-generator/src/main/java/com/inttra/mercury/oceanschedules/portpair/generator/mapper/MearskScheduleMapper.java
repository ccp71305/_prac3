package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.google.common.base.Charsets;
import com.google.common.base.Strings;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.country.CountryClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.model.*;
import com.inttra.mercury.oceanschedules.process.common.model.external.maersk.MaerskScheduleRoot;
import com.inttra.mercury.oceanschedules.process.common.model.external.maersk.Transport;
import com.inttra.mercury.oceanschedules.process.common.model.external.maersk.TransportLeg;
import com.inttra.mercury.oceanschedules.process.common.model.external.maersk.TransportSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.external.maersk.TransportType;
import com.inttra.mercury.oceanschedules.process.common.model.external.maersk.Vessel;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;

@Singleton
@Slf4j
public class MearskScheduleMapper implements InttraSchedulesMapper{

    private static final DateTimeFormatter MAERSK_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final Comparator<TransportLeg> transportLegSequenceSort = Comparator.
            comparing((TransportLeg t) -> LocalDateTime.parse(t.getDepartureDateTime(), MAERSK_RESPONSE_DATE_FORMATTER))
            .thenComparing(t -> LocalDateTime.parse(t.getArrivalDateTime(), MAERSK_RESPONSE_DATE_FORMATTER));


    private PortPairGeneratorConfig config;
    private final NetworkParticipantClient networkParticipantClient;
    private final GeographyClient geographyClient;
    private final CountryClient countryClient;
    private final CarrierConfig maerskCarrierConfig;
    private static final Map<String, String> unLocReplacementMap = Map.of("COSPC", "COCTG","COCNR", "COCTG");
    private final EnrichmentService enrichmentService;


    @Inject
    public  MearskScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                                 GeographyClient geographyClient,
                                 CountryClient countryClient,
                                 NetworkParticipantClient networkParticipantClient,
                                 @Named("maersk")  CarrierConfig maerskCarrierConfig,EnrichmentService enrichmentService){
        this.networkParticipantClient=networkParticipantClient;
        this.config=config;
        this.geographyClient=geographyClient;
        this.countryClient=countryClient;
        this.maerskCarrierConfig=maerskCarrierConfig;
        this.enrichmentService=enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return maerskCarrierConfig.getScacs();
    }
    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {
        log.info("Mapping Mearsk Schedule");

        MaerskScheduleRoot maerskResponse= ObjectMapperUtil.fromJsonString(externalAPIResponse.getCarrierAPIResponse(),MaerskScheduleRoot.class);
        if(maerskResponse!=null && maerskResponse.getOceanProducts() !=null && maerskResponse.getOceanProducts().size()>0){
            return maerskResponse.getOceanProducts()
                    .stream()
                    .flatMap(oceanProduct -> {
                        try {
                            return createInttraSchedules(oceanProduct.getTransportSchedules(), oceanProduct.getVesselOperatorCarrierCode());
                        } catch (Exception e) {
                            log.error("Could not process carrier response {}", oceanProduct, e);
                            return Stream.empty();
                        }
                    })
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }



    private Stream<InttraSchedule> createInttraSchedules(List<TransportSchedule> transportSchedules, String scacCode) {
        NetworkParticipant carrier = networkParticipantClient.getByScacCode(scacCode)
                .orElseThrow(() -> new IllegalArgumentException("Invalid scac code " + scacCode));
        return transportSchedules.stream().map(transportSchedule ->{
                    InttraSchedule inttraSchedule = null;
                    try {
                        List<InttraLeg> inttraLegs = mapMaerskLegsToInttraLegs(transportSchedule.getTransportLegs());
                        if (inttraLegs.isEmpty()) {
                            throw new IllegalArgumentException("No legs provided by carrier");
                        }
                        inttraSchedule = new InttraSchedule();
                        inttraSchedule.setScheduleSource(ScheduleSourceType.API.getScheduleSource());
                        inttraSchedule.setActionType(ActionType.REISSUE);
                        inttraSchedule.setCreatedDate(LocalDateTime.now(ZoneOffset.UTC));
                        inttraSchedule.setScac(carrier.getScacCode());
                        inttraSchedule.setCarrierName(carrier.getName());
                        inttraSchedule.setNetworkParticipantId(carrier.getId());
                        inttraSchedule.setCarrierId(carrier.getCarrierId());
                        
                        Vessel firstDepartureVessel = transportSchedule.getFirstDepartureVessel();
                        inttraSchedule.setVesselName((firstDepartureVessel != null && !Strings.isNullOrEmpty(firstDepartureVessel.getVesselName())) 
                            ? firstDepartureVessel.getVesselName() 
                            : "TBD");
                        inttraSchedule.setImoNumber((firstDepartureVessel != null && !Strings.isNullOrEmpty(firstDepartureVessel.getVesselImoNumber())) 
                            ? firstDepartureVessel.getVesselImoNumber() 
                            : "9999999");
                        
                        InttraLeg matchedLeg = null;
                        if (firstDepartureVessel != null && !Strings.isNullOrEmpty(firstDepartureVessel.getVesselName())) {
                            String vesselNameToMatch = firstDepartureVessel.getVesselName();
                            matchedLeg = inttraLegs.stream()
                                .filter(leg -> leg != null && leg.getTransportName() != null && 
                                        vesselNameToMatch.equalsIgnoreCase(leg.getTransportName()))
                                .findFirst()
                                .orElse(null);
                        }
                        
                        if (matchedLeg == null) {
                            matchedLeg = inttraLegs.stream()
                                .filter(leg -> leg != null && SharedUtil.LINER.equalsIgnoreCase(leg.getTransportType()))
                                .findFirst()
                                .orElse(null);
                        }
                        if (matchedLeg != null) {
                            inttraSchedule.setServiceName(matchedLeg.getServiceName());
                            inttraSchedule.setVoyageNumber(matchedLeg.getConveyanceNumber());
                        }
                        String summaryOriginUnloc = transportSchedule.getFacilities().getCollectionOrigin().getCityUNLocationCode();
                        Geography summaryOriginGeo = getGeographyFromUnLocationCode(summaryOriginUnloc, "Could not find Origin Location From Maersk cityUNLocationCode");
                        InttraLeg firstLeg = inttraLegs.get(0);
                        inttraSchedule.setOriginUnloc(summaryOriginUnloc);
                        inttraSchedule.setOriginCityName(summaryOriginGeo.getLocationName());
                        inttraSchedule.setOriginSubdivision(summaryOriginGeo.getSubdivisionName());
                        inttraSchedule.setOriginCountry(summaryOriginGeo.getCountryName());
                        inttraSchedule.setOriginTerminal(firstLeg.getDepartureTerminal());
                        inttraSchedule.setOriginLocationId(summaryOriginGeo.getLocationId());
                        inttraSchedule.setOriginPortType(firstLeg.getDeparturePortType());
                        inttraSchedule.setOriginDepartureDate(firstLeg.getDepartureDepartureDate());
                        inttraSchedule.setOriginDepartureDateActual(firstLeg.getDepartureDepartureDateActual());
                        inttraSchedule.setOriginArrivalDate(firstLeg.getDepartureArrivalDate());
                        inttraSchedule.setOriginArrivalDateActual(firstLeg.getDepartureArrivalDateActual());

                        String summaryDestinationUnloc = transportSchedule.getFacilities().getDeliveryDestination().getCityUNLocationCode();
                        Geography summaryDestinationGeo = getGeographyFromUnLocationCode(summaryDestinationUnloc, "Could not find Destination Location From Maersk cityUNLocationCode");
                        InttraLeg lastLeg = inttraLegs.get(inttraLegs.size()-1);
                        inttraSchedule.setDestinationUnloc(summaryDestinationUnloc);
                        inttraSchedule.setDestinationCityName(summaryDestinationGeo.getLocationName());
                        inttraSchedule.setDestinationSubdivision(summaryDestinationGeo.getSubdivisionName());
                        inttraSchedule.setDestinationCountry(summaryDestinationGeo.getCountryName());
                        inttraSchedule.setDestinationTerminal(lastLeg.getArrivalTerminal());
                        inttraSchedule.setDestinationLocationId(summaryDestinationGeo.getLocationId());
                        inttraSchedule.setDestinationPortType(lastLeg.getArrivalPortType());
                        inttraSchedule.setDestinationArrivalDate(lastLeg.getArrivalArrivalDate());
                        inttraSchedule.setDestinationArrivalDateActual(lastLeg.getArrivalArrivalDateActual());
                        inttraSchedule.setDestinationDepartureDate(lastLeg.getArrivalDepartureDate());
                        inttraSchedule.setDestinationDepartureDateActual(lastLeg.getArrivalDepartureDateActual());

                        inttraSchedule.setTotalDuration(SharedUtil.durationInDays(inttraSchedule.getOriginDepartureDate(), inttraSchedule.getDestinationArrivalDate()));
                        if (inttraLegs.size() <= 1) {
                            inttraSchedule.setLegs(null);
                            inttraSchedule.setScheduleType("direct");
                        } else {
                            inttraSchedule.setLegs(inttraLegs);
                            inttraSchedule.setScheduleType("transshipment");
                        }
                        setScheduleIdInttraSchedule(inttraSchedule);
                        enrichmentService.trimSpaces(inttraSchedule);
                    } catch (Exception e) {
                        log.error("Did not create INTTRA Schedule from Maersk Schedule: {}", transportSchedule, e);
                    }
                    if (validInttraSchedule(inttraSchedule)) {
                        return inttraSchedule;
                    } else {
                        log.info("Ignoring InttraSchedule {} due to validation failure", inttraSchedule);
                        return null;
                    }
                })
                .filter(Objects::nonNull);
    }

    private boolean validInttraSchedule(InttraSchedule inttraSchedule) {
        boolean valid = true;
        if (inttraSchedule != null) {
            if (inttraSchedule.getOriginUnloc() == null || inttraSchedule.getDestinationUnloc() == null) {
                valid = false;
            }
            if (inttraSchedule.getOriginDepartureDate() == null || inttraSchedule.getDestinationArrivalDate() == null) {
                valid = false;
            }
            if (inttraSchedule.getLegs() != null && inttraSchedule.getLegs().size() > 0) {
                for (InttraLeg inttraLeg : inttraSchedule.getLegs()) {
                    if (inttraLeg != null) {
                        if (inttraLeg.getArrivalUnloc() == null || inttraLeg.getDepartureUnloc() == null) {
                            valid = false;
                        }
                        if (inttraLeg.getDepartureDepartureDate() == null || inttraLeg.getArrivalArrivalDate() == null) {
                            valid = false;
                        }
                    } else {
                        valid = false;
                    }
                }
            }
        } else {
            valid = false;
        }
        return valid;
    }

    private List<InttraLeg> mapMaerskLegsToInttraLegs(List<TransportLeg> transportLegs) {
        if (transportLegs == null || transportLegs.isEmpty()) {
            return Collections.emptyList();
        }

        AtomicInteger counter = new AtomicInteger();
        return transportLegs
                .stream()
                .sorted(transportLegSequenceSort)
                .map(maerskLeg -> {
                    int sequence = counter.incrementAndGet();
                    InttraLeg inttraLeg = createInttraLeg(maerskLeg);
                    inttraLeg.setSequence(sequence);
                    if (sequence==1){
                        inttraLeg.setDeparturePortType(SharedUtil.LINER.equalsIgnoreCase(inttraLeg.getTransportType())?PortType.PORT_OF_LOAD:PortType.PLACE_OF_RECEIPT);
                    }
                    if (sequence==transportLegs.size()){
                        inttraLeg.setArrivalPortType(SharedUtil.LINER.equalsIgnoreCase(inttraLeg.getTransportType())?PortType.PORT_OF_DISCHARGE:PortType.PLACE_OF_DELIVERY);
                    }
                    inttraLeg.setTransshipmentIndicator(sequence > 1);
                    return inttraLeg;
                })
                .collect(Collectors.toList());
    }

    private InttraLeg createInttraLeg(TransportLeg transportLeg) {
        InttraLeg inttraLeg = new InttraLeg();

        Transport transport = transportLeg.getTransport();
        inttraLeg.setServiceName(transport.getCarrierServiceName());
        
        String transportMode = transport.getTransportMode();
        String transportType = getInttraTransportType(transportMode);
        inttraLeg.setTransportType(transportType);
        
        String conveyanceNumber = transport.getCarrierDepartureVoyageNumber();
        if (Strings.isNullOrEmpty(conveyanceNumber) && SharedUtil.LINER.equalsIgnoreCase(transportType)) {
            conveyanceNumber = "TBD";
        }
        inttraLeg.setConveyanceNumber(conveyanceNumber);

        Vessel vessel = transport.getVessel();
        if (vessel != null) {
            String vesselImoNumber = vessel.getVesselImoNumber();
            inttraLeg.setTransportID(!Strings.isNullOrEmpty(vesselImoNumber) ? vesselImoNumber : "9999999");
            
            String vesselName = vessel.getVesselName();
            inttraLeg.setTransportName(!Strings.isNullOrEmpty(vesselName) ? vesselName : "TBD");
        } else {
            inttraLeg.setTransportID(null);
            if(StringUtils.isNotEmpty(transportType) && SharedUtil.LINER.equalsIgnoreCase(transportType)){
                inttraLeg.setTransportName("TBD");
            }else {
                 inttraLeg.setTransportName(StringUtils.isNotEmpty(transportType) ? transportType : "UNKNOWN");
            }
        }

        String departureUnloc = unLocReplacementMap.containsKey(transportLeg.getFacilities().getStartLocation().getUnLocationCode())?unLocReplacementMap.get(transportLeg.getFacilities().getStartLocation().getUnLocationCode()):transportLeg.getFacilities().getStartLocation().getUnLocationCode();
        Geography legOrigin = getGeographyFromUnLocationCode(departureUnloc, "Could not find Departure Location From Maersk Leg: ");
        inttraLeg.setDepartureUnloc(legOrigin.getUnLocode());
        inttraLeg.setDepartureLocationId(legOrigin.getLocationId());
        inttraLeg.setDeparturePortType(PortType.PORT_OF_LOAD);
        inttraLeg.setDepartureCityName(legOrigin.getLocationName());
        inttraLeg.setDepartureSubdivision(legOrigin.getSubdivisionName());
        inttraLeg.setDepartureCountry(legOrigin.getCountryName());
        inttraLeg.setDepartureTerminal(transportLeg.getFacilities().getStartLocation().getLocationName());

        String arrivalUnloc = unLocReplacementMap.containsKey(transportLeg.getFacilities().getEndLocation().getUnLocationCode())?unLocReplacementMap.get(transportLeg.getFacilities().getEndLocation().getUnLocationCode()):transportLeg.getFacilities().getEndLocation().getUnLocationCode();
        Geography legDestination = getGeographyFromUnLocationCode(arrivalUnloc, "Could not find Arrival Location From Maersk Leg: ");
        inttraLeg.setArrivalUnloc(legDestination.getUnLocode());
        inttraLeg.setArrivalLocationId(legDestination.getLocationId());
        inttraLeg.setArrivalPortType(PortType.PORT_OF_DISCHARGE);
        inttraLeg.setArrivalCityName(legDestination.getLocationName());
        inttraLeg.setArrivalSubdivision(legDestination.getSubdivisionName());
        inttraLeg.setArrivalCountry(legDestination.getCountryName());
        inttraLeg.setArrivalTerminal(transportLeg.getFacilities().getEndLocation().getLocationName());

        inttraLeg.setDepartureDepartureDate(parseDate(transportLeg.getDepartureDateTime()));
        LocalDateTime currentDate = LocalDateTime. now();
        inttraLeg.setDepartureDepartureDateActual(currentDate.isAfter(parseDate(transportLeg.getDepartureDateTime())) ? true:false);

        inttraLeg.setArrivalArrivalDate(parseDate(transportLeg.getArrivalDateTime()));
        inttraLeg.setArrivalArrivalDateActual(currentDate.isAfter(parseDate(transportLeg.getArrivalDateTime())) ? true:false);

        inttraLeg.setTransitDuration(SharedUtil.durationInDays(inttraLeg.getDepartureDepartureDate(), inttraLeg.getArrivalArrivalDate()));
        return inttraLeg;
    }


    private LocalDateTime parseDate(String maerskDateValue) {
        try {
            if (Strings.isNullOrEmpty(maerskDateValue)) {
                return null;
            }
            return LocalDateTime.parse(maerskDateValue, MAERSK_RESPONSE_DATE_FORMATTER);
        } catch (Exception e) {
            log.warn("Could not parse date value {}, using ISO_OFFSET_DATE_TIME (\"yyyy-MM-dd'T'HH:mm:ssxxx\") format", maerskDateValue);
            return null;
        }
    }

    private String getInttraTransportType(String maerskTransportType) {
        try {
            return TransportType.valueOf(maerskTransportType).getInttraDescription();
        } catch (Exception e) {
            log.warn("Unknown Maersk Transport Type: {}", maerskTransportType);
            return null;
        }
    }

    private Geography getGeographyFromUnLocationCode(String unLocationCode, String message) {
        return geographyClient.getByLocationCode(unLocationCode)
                .orElseThrow(() -> new IllegalArgumentException(message + unLocationCode));
    }


    private void setScheduleIdInttraSchedule(InttraSchedule inttraSchedule) {
        String hashString = inttraSchedule.getCarrierId() + inttraSchedule.getVesselName() +
                inttraSchedule.getVoyageNumber() + inttraSchedule.getOriginLocationId() +
                inttraSchedule.getDestinationLocationId();

        HashCode md5HashCode = Hashing.md5().hashString(hashString, Charsets.UTF_8);
        long shortenedScheduleId = md5HashCode.asLong() >>> 1;
        inttraSchedule.setShortenedScheduleId(shortenedScheduleId/100);
        inttraSchedule.setHashString(md5HashCode.toString());
    }
}
