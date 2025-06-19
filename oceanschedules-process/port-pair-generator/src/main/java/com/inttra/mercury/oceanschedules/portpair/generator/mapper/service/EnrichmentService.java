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

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

public class EnrichmentService {
    public static final String LINER = "Liner";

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



    public  void enrichInttraSchedule(InttraSchedule inttraSchedule) {



        NetworkParticipant carrier = networkParticipantClient.getByScacCode(inttraSchedule.getScac())
                .orElseThrow(() -> new IllegalArgumentException("Invalid scac code " + inttraSchedule.getScac()));

        inttraSchedule.setScheduleSource(ScheduleSourceType.API.getScheduleSource());
        inttraSchedule.setCreatedDate(LocalDateTime.now(ZoneOffset.UTC));
        inttraSchedule.setActionType(ActionType.ORIGINAL);

        inttraSchedule.setCarrierName(carrier.getName());
        inttraSchedule.setNetworkParticipantId(carrier.getId());
        inttraSchedule.setCarrierId(carrier.getCarrierId());

        Geography originLocationGeography = getGeographyFromUnLocationCode(inttraSchedule.getOriginUnloc(), "Could not find Origin Location From MSC Response");
        inttraSchedule.setOriginCityName(originLocationGeography.getLocationName());
        inttraSchedule.setOriginSubdivision(originLocationGeography.getSubdivisionName());
        inttraSchedule.setOriginCountry(originLocationGeography.getCountryName());
        Geography destinationLocationGeography = getGeographyFromUnLocationCode(inttraSchedule.getDestinationUnloc(), "Could not find Destination Location From MSC response");
        inttraSchedule.setDestinationCityName(destinationLocationGeography.getLocationName());
        inttraSchedule.setDestinationSubdivision(destinationLocationGeography.getSubdivisionName());
        inttraSchedule.setDestinationCountry(destinationLocationGeography.getCountryName());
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
            InttraLeg firstLeg = legs.get(0);
            InttraLeg lastLeg = legs.get(legs.size() - 1);
            if (firstLeg.getTransportType().equalsIgnoreCase(LINER)) {
                inttraSchedule.setOriginPortType(PortType.PORT_OF_LOAD);
            } else {
                inttraSchedule.setOriginPortType(PortType.PLACE_OF_RECEIPT);

            }

            if (lastLeg.getTransportType().equalsIgnoreCase(LINER)) {
                inttraSchedule.setDestinationPortType(PortType.PORT_OF_DISCHARGE);
            } else {
                inttraSchedule.setDestinationPortType(PortType.PLACE_OF_DELIVERY);
            }
        }
        setScheduleIdInttraSchedule(inttraSchedule);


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
