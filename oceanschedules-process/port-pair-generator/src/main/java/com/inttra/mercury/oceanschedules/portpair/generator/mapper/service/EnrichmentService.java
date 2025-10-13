package com.inttra.mercury.oceanschedules.portpair.generator.mapper.service;

import com.google.common.base.Charsets;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.country.CountryClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.model.*;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

public class EnrichmentService {
    public static final String LINER = "Liner";
    private static final String ORIGIN = "ORIGIN";
    private static final String DESTINATION = "DESTINATION";

    private final NetworkParticipantClient networkParticipantClient;
    private final GeographyClient geographyClient;
    private final CountryClient countryClient;

    @Inject
    public EnrichmentService(NetworkParticipantClient networkParticipantClient,
                             GeographyClient geographyClient,
                             CountryClient countryClient) {
        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
        this.countryClient = countryClient;
    }

    /**
     * Maps location details (city name, subdivision, country) based on UN location code
     *
     * @param schedule      The InttraSchedule to update
     * @param unLocationCode The UN location code to look up
     * @param errorMessage  Error message if location can't be found
     * @param locationType  Location type (ORIGIN or DESTINATION)
     */
    private void mapLocationDetails(InttraSchedule schedule, String unLocationCode, String errorMessage, String locationType) {
        Geography locationGeography = getGeographyFromUnLocationCode(unLocationCode, errorMessage);

        if (ORIGIN.equals(locationType)) {
            schedule.setOriginCityName(locationGeography.getLocationName());
            schedule.setOriginSubdivision(locationGeography.getSubdivisionName());
            schedule.setOriginCountry(locationGeography.getCountryName());
            schedule.setOriginLocationId(locationGeography.getLocationId());
        } else if (DESTINATION.equals(locationType)) {
            schedule.setDestinationCityName(locationGeography.getLocationName());
            schedule.setDestinationSubdivision(locationGeography.getSubdivisionName());
            schedule.setDestinationCountry(locationGeography.getCountryName());
            schedule.setDestinationLocationId(locationGeography.getLocationId());
        }
    }

    /**
     * Maps location details for an InttraLeg
     *
     * @param leg            The InttraLeg to update
     * @param unLocationCode The UN location code to look up
     * @param errorMessage   Error message if location can't be found
     * @param locationType   Location type (ORIGIN or DESTINATION)
     */
    private void mapLegLocationDetails(InttraLeg leg, String unLocationCode, String errorMessage, String locationType) {
        Geography locationGeography = getGeographyFromUnLocationCode(unLocationCode, errorMessage);

        if (ORIGIN.equals(locationType)) {
            leg.setDepartureCityName(locationGeography.getLocationName());
            leg.setDepartureSubdivision(locationGeography.getSubdivisionName());
            leg.setDepartureCountry(locationGeography.getCountryName());
        } else if (DESTINATION.equals(locationType)) {
            leg.setArrivalCityName(locationGeography.getLocationName());
            leg.setArrivalSubdivision(locationGeography.getSubdivisionName());
            leg.setArrivalCountry(locationGeography.getCountryName());
        }
    }

    public void enrichInttraSchedule(InttraSchedule inttraSchedule) {



        NetworkParticipant carrier = networkParticipantClient.getByScacCode(inttraSchedule.getScac())
                .orElseThrow(() -> new IllegalArgumentException("Invalid scac code " + inttraSchedule.getScac()));

        inttraSchedule.setScheduleSource(ScheduleSourceType.API.getScheduleSource());
        inttraSchedule.setCreatedDate(LocalDateTime.now(ZoneOffset.UTC));
        inttraSchedule.setActionType(ActionType.ORIGINAL);

        inttraSchedule.setCarrierName(carrier.getName());
        inttraSchedule.setNetworkParticipantId(carrier.getId());
        inttraSchedule.setCarrierId(carrier.getCarrierId());

        // Map origin location details
        mapLocationDetails(inttraSchedule, inttraSchedule.getOriginUnloc(),
                "Could not find Origin Location From Carrier Response", ORIGIN);

        // Map destination location details
        mapLocationDetails(inttraSchedule, inttraSchedule.getDestinationUnloc(),
                "Could not find Destination Location From Carrier response", DESTINATION);

        inttraSchedule.setTotalDuration(SharedUtil.durationInDays(inttraSchedule.getOriginDepartureDate(), inttraSchedule.getDestinationArrivalDate()));


        if (inttraSchedule.getLegs() != null) {
            if (inttraSchedule.getLegs().size() <= 1) {
                inttraSchedule.setLegs(null);
                inttraSchedule.setScheduleType(SharedUtil.DIRECT);
            } else {
                inttraSchedule.setScheduleType(SharedUtil.TRANSSHIPMENT);
            }
        }
        //PortType Mapping

        List<InttraLeg> legs = inttraSchedule.getLegs();
        if (legs != null && !legs.isEmpty()) {
            String summaryOriginUnloc = inttraSchedule.getOriginUnloc();
            String summaryDestinationUnloc = inttraSchedule.getDestinationUnloc();

            InttraLeg firstLinerLeg = legs.stream()
                    .filter(leg -> LINER.equalsIgnoreCase(leg.getTransportType()))
                    .findFirst()
                    .orElse(null);

            InttraLeg lastLinerLeg = legs.stream()
                    .filter(leg -> LINER.equalsIgnoreCase(leg.getTransportType()))
                    .reduce((first, second) -> second)
                    .orElse(null);

            if (firstLinerLeg != null && summaryOriginUnloc.equalsIgnoreCase(firstLinerLeg.getDepartureUnloc())) {
                inttraSchedule.setOriginPortType(PortType.PORT_OF_LOAD);
            } else {
                inttraSchedule.setOriginPortType(PortType.PLACE_OF_RECEIPT);
            }
            if (lastLinerLeg != null && summaryDestinationUnloc.equalsIgnoreCase(lastLinerLeg.getArrivalUnloc())) {
                inttraSchedule.setDestinationPortType(PortType.PORT_OF_DISCHARGE);
            } else {
                inttraSchedule.setDestinationPortType(PortType.PLACE_OF_DELIVERY);
            }

            legs.forEach(leg -> {
                mapLegLocationDetails(leg, leg.getDepartureUnloc(),
                        "Could not find Departure Location From Carrier Response for leg " + leg.getSequence(), ORIGIN);
                mapLegLocationDetails(leg, leg.getArrivalUnloc(),
                        "Could not find Arrival Location From Carrier Response for leg " + leg.getSequence(), DESTINATION);
                leg.setTransitDuration(SharedUtil.durationInDays(leg.getDepartureDepartureDate(), leg.getArrivalArrivalDate()));
            });
        } else {
            inttraSchedule.setOriginPortType(PortType.PLACE_OF_RECEIPT);
            inttraSchedule.setDestinationPortType(PortType.PLACE_OF_DELIVERY);
        }
        setScheduleIdInttraSchedule(inttraSchedule);
        trimSpaces(inttraSchedule);


    }


    public void trimSpaces(InttraSchedule inttraSchedule) {
        if (inttraSchedule != null) {
            if (inttraSchedule.getVesselName() != null) {
                inttraSchedule.setVesselName(StringUtils.trim(inttraSchedule.getVesselName()));
            }
            if (inttraSchedule.getVoyageNumber() != null) {
                inttraSchedule.setVoyageNumber(StringUtils.trim(inttraSchedule.getVoyageNumber()));
            }
            if (inttraSchedule.getServiceName() != null) {
                inttraSchedule.setServiceName(StringUtils.trim(inttraSchedule.getServiceName()));
            }
            if (inttraSchedule.getOriginUnloc() != null) {
                inttraSchedule.setOriginUnloc(StringUtils.trim(inttraSchedule.getOriginUnloc()));
            }
            if (inttraSchedule.getDestinationUnloc() != null) {
                inttraSchedule.setDestinationUnloc(StringUtils.trim(inttraSchedule.getDestinationUnloc()));
            }
            if (inttraSchedule.getOriginTerminal() != null) {
                inttraSchedule.setOriginTerminal(StringUtils.trim(inttraSchedule.getOriginTerminal()));
            }
            if (inttraSchedule.getDestinationTerminal() != null) {
                inttraSchedule.setDestinationTerminal(StringUtils.trim(inttraSchedule.getDestinationTerminal()));
            }

            if(inttraSchedule.getLegs() !=null && !inttraSchedule.getLegs().isEmpty()){
                inttraSchedule.getLegs().forEach(leg -> {
                    if (leg.getTransportName() != null) {
                        leg.setTransportName(StringUtils.trim(leg.getTransportName()));
                    }
                    if (leg.getConveyanceNumber() != null) {
                        leg.setConveyanceNumber(StringUtils.trim(leg.getConveyanceNumber()));
                    }
                    if (leg.getServiceName() != null) {
                        leg.setServiceName(StringUtils.trim(leg.getServiceName()));
                    }
                    if (leg.getDepartureUnloc() != null) {
                        leg.setDepartureUnloc(StringUtils.trim(leg.getDepartureUnloc()));
                    }
                    if (leg.getArrivalUnloc() != null) {
                        leg.setArrivalUnloc(StringUtils.trim(leg.getArrivalUnloc()));
                    }
                    if (leg.getDepartureTerminal() != null) {
                        leg.setDepartureTerminal(StringUtils.trim(leg.getDepartureTerminal()));
                    }
                    if (leg.getArrivalTerminal() != null) {
                        leg.setArrivalTerminal(StringUtils.trim(leg.getArrivalTerminal()));
                    }
                });

            }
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