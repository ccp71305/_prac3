package com.inttra.mercury.oceanschedules.collector.client.external.maersk;


import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.collector.client.external.maersk.model.MaerskScheduleRoot;
import com.inttra.mercury.oceanschedules.collector.client.external.maersk.model.Transport;
import com.inttra.mercury.oceanschedules.collector.client.external.maersk.model.TransportLeg;
import com.inttra.mercury.oceanschedules.collector.client.external.maersk.model.TransportSchedule;
import com.inttra.mercury.oceanschedules.collector.client.external.maersk.model.TransportType;
import com.inttra.mercury.oceanschedules.collector.client.external.maersk.model.Vessel;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.country.CountryClient;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.country.model.Country;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.collector.client.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.collector.util.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.PortType;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Singleton
@Slf4j
public class MaerskClient extends ExternalClient<MaerskScheduleRoot> {
    public static final String SERVICE_CONFIG_NAME = "maersk";
    public static final String MAERSK_ORIGIN_PORT = "collectionOriginUNLocationCode";
    public static final String MAERSK_ORIGIN_CITY_NAME = "collectionOriginCityName";
    public static final String MAERSK_ORIGIN_COUNTRY_CODE = "collectionOriginCountryCode";
    public static final String MAERSK_DESTINATION_PORT = "deliveryDestinationUNLocationCode";
    public static final String MAERSK_DESTINATION_CITY_NAME = "deliveryDestinationCityName";
    public static final String MAERSK_DESTINATION_COUNTRY_CODE = "deliveryDestinationCountryCode";

    public static final String VESSEL_OPERATOR_CARRIER_CODE = "vesselOperatorCarrierCode";
    public static final String MAERSK_SEARCH_FROM_DATE = "startDate";
    public static final String MAERSK_SEARCH_DATE_TYPE = "startDateType";
    public static final String DATE_RANGE = "dateRange";
    public static final DateTimeFormatter MAERSK_REQUEST_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final List<String> MAERSK_DATE_TYPE_VALUES = List.of("D", "A");

    private static final DateTimeFormatter MAERSK_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final Comparator<TransportLeg> transportLegSequenceSort = Comparator.
            comparing((TransportLeg t) -> LocalDateTime.parse(t.getDepartureDateTime(), MAERSK_RESPONSE_DATE_FORMATTER))
            .thenComparing(t -> LocalDateTime.parse(t.getArrivalDateTime(), MAERSK_RESPONSE_DATE_FORMATTER));

    protected final GenericType<MaerskScheduleRoot> RESPONSE_TYPE = new GenericType<>(){};
    private final GeographyClient geographyClient;
    private final CountryClient countryClient;
    private final NetworkParticipantClient networkParticipantClient;
    @Inject
    public MaerskClient(@Named(SERVICE_CONFIG_NAME) ExternalServiceDefinition externalServiceDefinition,
                        APIClient client,
                        GeographyClient geographyClient,
                        CountryClient countryClient,
                        NetworkParticipantClient networkParticipantClient) {
        super(externalServiceDefinition, client);
        this.geographyClient = geographyClient;
        this.countryClient = countryClient;
        this.networkParticipantClient = networkParticipantClient;
    }

    @Override
    public List<String> getScacCodes() {
        return externalServiceDefinition.getScacs();
    }

    @Override
    public Set<InttraSchedule> getSchedules(PortPair portPair) {
        MultivaluedMap<String, Object> maerskRequest = createRequest(portPair);

        return MAERSK_DATE_TYPE_VALUES.stream()
                .flatMap(dateTypeValue -> {
                    maerskRequest.putSingle(MAERSK_SEARCH_DATE_TYPE, dateTypeValue);
                    Set<InttraSchedule> schedules = processRequest(maerskRequest);
                    return (schedules != null)
                            ? schedules.stream()
                            : Stream.empty();
                })
                .collect(Collectors.toSet());
    }

    @Override
    protected MultivaluedMap<String, Object> createRequest(PortPair portPair) {
        MultivaluedMap<String, Object> requestPayload = new MultivaluedHashMap<>();
        Geography origin = getGeographyFromUnLocationCode(portPair.getLoadPortUnCode(), "Could not find Port Pair Origin Location: ");
        Country originCountry = countryClient.getCountryById(origin.getCountryId()).orElseThrow(() -> new IllegalArgumentException("Did not find Country for ID: " + origin.getCountryId()));

        Geography destination = getGeographyFromUnLocationCode(portPair.getDestinationPortUnCode(), "Could not find Port Pair Destination Location: ");
        Country destinationCountry = countryClient.getCountryById(destination.getCountryId()).orElseThrow(() -> new IllegalArgumentException("Did not find Country for ID: " + destination.getCountryId()));

        requestPayload.putSingle(MAERSK_ORIGIN_PORT, origin.getUnLocode());
        requestPayload.putSingle(MAERSK_ORIGIN_CITY_NAME, origin.getLocationName());
        requestPayload.putSingle(MAERSK_ORIGIN_COUNTRY_CODE, originCountry.getISOAlpha2());

        requestPayload.putSingle(MAERSK_DESTINATION_PORT, destination.getUnLocode());
        requestPayload.putSingle(MAERSK_DESTINATION_CITY_NAME, destination.getLocationName());
        requestPayload.putSingle(MAERSK_DESTINATION_COUNTRY_CODE, destinationCountry.getISOAlpha2());

        requestPayload.putSingle(MAERSK_SEARCH_FROM_DATE, LocalDateTime.now(Clock.systemUTC()).format(MAERSK_REQUEST_DATE_FORMAT));
        requestPayload.putSingle(VESSEL_OPERATOR_CARRIER_CODE, portPair.getScac());
        requestPayload.putSingle(DATE_RANGE, "P8W");

        return requestPayload;
    }

    @Override
    protected Set<InttraSchedule> processRequest(MultivaluedMap<String, Object> maerskRequestParameters) {
        log.debug("Sending request to carrier");
        try {
            MaerskScheduleRoot response = externalRequest.apply(
                    externalServiceDefinition.getUri(),
                    headers,
                    maerskRequestParameters,
                    RESPONSE_TYPE)
                    .orElse(null);

            if (response == null || response.getOceanProducts() == null || response.getOceanProducts().isEmpty()) {
                log.warn("No results returned for request {}", maerskRequestParameters);
                return Collections.emptySet();
            }

            return response.getOceanProducts()
                    .parallelStream()
                    .flatMap(oceanProduct -> {
                        try {
                            return createInttraSchedules(oceanProduct.getTransportSchedules(), oceanProduct.getVesselOperatorCarrierCode());
                        } catch (Exception e) {
                            log.error("Could not process carrier response {}", oceanProduct, e);
                            return Stream.empty();
                        }
                    })
                    .collect(Collectors.toSet());
        } catch (Exception e) {
          log.error("Failed to retrieve get schedules from Maersk OS API for request {} due to {} ", maerskRequestParameters, e.getMessage());
          return Collections.emptySet();
        }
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
                        inttraSchedule.setScac(carrier.getScacCode());
                        inttraSchedule.setCarrierName(carrier.getName());
                        inttraSchedule.setNetworkParticipantId(carrier.getId());
                        inttraSchedule.setCarrierId(carrier.getCarrierId());
                        InttraLeg firstLiner = inttraLegs.stream().filter(leg -> SharedUtil.LINER.equalsIgnoreCase(leg.getTransportType())).findFirst().orElse(null);
                        if (firstLiner != null) {
                            inttraSchedule.setImoNumber(firstLiner.getTransportID());
                            inttraSchedule.setVesselName(firstLiner.getTransportName());
                            inttraSchedule.setServiceName(firstLiner.getServiceName());
                            inttraSchedule.setVoyageNumber(firstLiner.getConveyanceNumber());
                        }
                        InttraLeg firstLeg = inttraLegs.get(0);
                        inttraSchedule.setOriginUnloc(firstLeg.getDepartureUnloc());
                        inttraSchedule.setOriginCityName(firstLeg.getDepartureCityName());
                        inttraSchedule.setOriginSubdivision(firstLeg.getDepartureSubdivision());
                        inttraSchedule.setOriginCountry(firstLeg.getDepartureCountry());
                        inttraSchedule.setOriginTerminal(firstLeg.getDepartureTerminal());
                        inttraSchedule.setOriginLocationId(firstLeg.getDepartureLocationId());
                        inttraSchedule.setOriginPortType(firstLeg.getDeparturePortType());

                        InttraLeg lastLeg = inttraLegs.get(inttraLegs.size()-1);
                        inttraSchedule.setDestinationUnloc(lastLeg.getArrivalUnloc());
                        inttraSchedule.setDestinationCityName(lastLeg.getArrivalCityName());
                        inttraSchedule.setDestinationSubdivision(lastLeg.getArrivalSubdivision());
                        inttraSchedule.setDestinationCountry(lastLeg.getArrivalCountry());
                        inttraSchedule.setDestinationTerminal(lastLeg.getArrivalTerminal());
                        inttraSchedule.setDestinationLocationId(lastLeg.getArrivalLocationId());
                        inttraSchedule.setDestinationPortType(firstLeg.getArrivalPortType());

                        inttraSchedule.setOriginDepartureDate(parseDate(transportSchedule.getDepartureDateTime()));
                        inttraSchedule.setOriginDepartureDateActual(false);

                        inttraSchedule.setDestinationArrivalDate(parseDate(transportSchedule.getArrivalDateTime()));
                        inttraSchedule.setDestinationArrivalDateActual(false);

                        inttraSchedule.setTotalDuration(SharedUtil.durationInDays(inttraSchedule.getOriginDepartureDate(), inttraSchedule.getDestinationArrivalDate()));
                        if (inttraLegs.size() <= 1) {
                            inttraSchedule.setLegs(null);
                            inttraSchedule.setScheduleType("direct");
                        } else {
                            inttraSchedule.setLegs(inttraLegs);
                            inttraSchedule.setScheduleType("transshipment");
                        }
                    } catch (Exception e) {
                        try {
                            log.error("Did not create INTTRA Schedule from Maersk Schedule: {}", transportSchedule, e);
                        } catch (Exception e2) {
                            log.error("Failed to write json", e2);
                        }
                    }
                    return inttraSchedule;
                })
                .filter(Objects::nonNull);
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
                    inttraLeg.setTransshipmentIndicator(sequence > 1);
                    return inttraLeg;
                })
                .collect(Collectors.toList());
    }

    private InttraLeg createInttraLeg(TransportLeg transportLeg) {
        InttraLeg inttraLeg = new InttraLeg();

        Transport transport = transportLeg.getTransport();
        inttraLeg.setServiceName(transport.getCarrierServiceName());
        inttraLeg.setTransportType(getInttraTransportType(transport.getTransportMode()));
        inttraLeg.setConveyanceNumber(transport.getCarrierDepartureVoyageNumber());

        Vessel vessel = transport.getVessel();
        if (vessel != null) {
            inttraLeg.setTransportID(vessel.getVesselImoNumber());
            inttraLeg.setTransportName(vessel.getVesselName());
        }

        String departureUnloc = transportLeg.getFacilities().getStartLocation().getUnLocationCode();
        Geography legOrigin = getGeographyFromUnLocationCode(departureUnloc, "Could not find Departure Location From Maersk Leg: ");
        inttraLeg.setDepartureUnloc(legOrigin.getUnLocode());
        inttraLeg.setDepartureLocationId(legOrigin.getLocationId());
        inttraLeg.setDeparturePortType(PortType.PORT_OF_LOAD);
        inttraLeg.setDepartureCityName(legOrigin.getLocationName());
        inttraLeg.setDepartureSubdivision(legOrigin.getSubdivisionName());
        inttraLeg.setDepartureCountry(legOrigin.getCountryName());
        inttraLeg.setDepartureTerminal(transportLeg.getFacilities().getStartLocation().getLocationName());

        String arrivalUnloc = transportLeg.getFacilities().getEndLocation().getUnLocationCode();
        Geography legDestination = getGeographyFromUnLocationCode(arrivalUnloc, "Could not find Arrival Location From Maersk Leg: ");
        inttraLeg.setArrivalUnloc(legDestination.getUnLocode());
        inttraLeg.setArrivalLocationId(legDestination.getLocationId());
        inttraLeg.setArrivalPortType(PortType.PORT_OF_DISCHARGE);
        inttraLeg.setArrivalCityName(legDestination.getLocationName());
        inttraLeg.setArrivalSubdivision(legDestination.getSubdivisionName());
        inttraLeg.setArrivalCountry(legDestination.getCountryName());
        inttraLeg.setArrivalTerminal(transportLeg.getFacilities().getEndLocation().getLocationName());

        inttraLeg.setDepartureDepartureDate(parseDate(transportLeg.getDepartureDateTime()));
        inttraLeg.setDepartureArrivalDateActual(false);

        inttraLeg.setArrivalArrivalDate(parseDate(transportLeg.getArrivalDateTime()));
        inttraLeg.setArrivalArrivalDateActual(false);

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
}
