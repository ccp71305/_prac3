package com.inttra.mercury.rates.spot.service;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rates.networkservices.geography.GeographyClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.spot.clients.SpotRatesClient;
import com.inttra.mercury.rates.spot.clients.SpotRatesClientFactory;
import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.math.NumberUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class SpotRatesService {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final NetworkParticipantClient networkParticipantClient;
    private final GeographyClient geographyClient;
    private final SpotRatesClientFactory spotRatesClientFactory;


    @Inject
    public SpotRatesService(NetworkParticipantClient networkParticipantClient,
                            GeographyClient geographyClient,
                            SpotRatesClientFactory spotRatesClientFactory) {
        this.spotRatesClientFactory = spotRatesClientFactory;
        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
    }

    public List<SpotRates> getSpotRateOffersByScac(InttraPrincipal actor,
                                                   String scacs,
                                                   String originUnLoc,
                                                   String destinationUnloc,
                                                   String departureDateValue,
                                                   String containers) {

        Set<String> scacCodes = splitScacs(scacs);
        return getSpotRateOffers(actor, scacCodes, originUnLoc, destinationUnloc, departureDateValue, containers);
    }

    public List<SpotRates> getSpotRateOffersByInttraCompanyId(InttraPrincipal actor,
                                                              String inttraCompanyId,
                                                              String originUnLoc,
                                                              String destinationUnloc,
                                                              String departureDateValue,
                                                              String containers) {

        Set<String> scacCodes = getScacByInttraCompanyId(inttraCompanyId);
        return getSpotRateOffers(actor, scacCodes, originUnLoc, destinationUnloc, departureDateValue, containers);
    }

    private List<SpotRates> getSpotRateOffers(InttraPrincipal actor,
                                             Set<String> scacCodes,
                                             String originUnLoc,
                                             String destinationUnloc,
                                             String departureDateValue,
                                             String containers) {

        Geography origin = validateLocation(originUnLoc, "Origin");
        Geography destination = validateLocation(destinationUnloc, "Destination");
        String departureDate = validateDate(departureDateValue);
        Set<Container> containerSet = splitContainers(containers);
        return scacCodes
                .stream()
                .map(scac -> {
                    return collectRates(scac,
                            departureDate,
                            containerSet,
                            origin.getUnLocode(),
                            destination.getUnLocode());
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private SpotRates collectRates(String scac, String departureDate, Set<Container> containers, String originUnloc, String destinationUnloc) {
        SpotRatesClient spotRatesClient = spotRatesClientFactory.getSpotRatesClientFromScac(scac);
        if (spotRatesClient == null) {
            return null;
        }
        return spotRatesClient.getSpotRates(scac, departureDate, containers, originUnloc, destinationUnloc);
    }

    private Set<Container> splitContainers(String containers) {
        if (Strings.isNullOrEmpty(containers)) {
            throw new WebApplicationException("At least one Container quantity 'x' ISO Type must be provided.", Response.Status.BAD_REQUEST);
        }
        StringBuilder errorMessage = new StringBuilder();
        Set<Container> containerSet = new HashSet<>();
        List<String> containerTypeQtyList = Lists.newArrayList(containers.split(",")) ;
        for (String containerQtyType : containerTypeQtyList) {
            String[] parts = containerQtyType.trim().split("x");
            if (parts.length != 2 || !NumberUtils.isDigits(parts[0])) {
                errorMessage.append(String.format("Could not parse '%s' into quantity and container type.\n", containerQtyType));
                continue;
            }
            int containerQuantity = Integer.parseInt(parts[0]);
            if (containerQuantity == 0) {
                errorMessage.append(String.format("Must have a container quantity greater than 0 in requested value %s\n", containerQtyType));
            } else {
                containerSet.add(new Container(containerQuantity, parts[1].trim()));
            }
        }
        if (errorMessage.length() > 0) {
            throw new WebApplicationException(errorMessage.toString(), Response.Status.BAD_REQUEST);
        }
        return containerSet;
    }

    private Set<String> splitScacs(String scacs) {
        if (Strings.isNullOrEmpty(scacs)) {
            return networkParticipantClient.getAllScacCodes();
        }
        Set<String> scacSet = new HashSet<>();
        for (String scac : scacs.toUpperCase().split(",")) {
            String trimmedScac = scac.trim();
            if (networkParticipantClient.isScacCodeValid(trimmedScac)) {
                scacSet.add(trimmedScac);
            } else {
                log.error("Could not find SCAC Code {}. Skipping", scac);
            }
        }
        return scacSet;
    }

    private Geography validateLocation(String unloc, String location) {
        Geography geography = geographyClient.getLocationByUncode(unloc);
        if (geography == null) {
            log.warn("Invalid unloc code {} for {}", unloc, location);
            throw new WebApplicationException(String.format("Invalid %s location code %s", location, unloc), Response.Status.BAD_REQUEST);
        }
        return geography;
    }

    private String validateDate(String dateValue) {
        try {
            LocalDate date = LocalDate.parse(dateValue, DATE_FORMATTER);
            if (date.isBefore(LocalDate.now())) {
                throw new WebApplicationException(String.format("Date %s cannot be a date in the past", dateValue), Response.Status.BAD_REQUEST);
            }
            return dateValue;
        } catch (DateTimeParseException e) {
            throw new WebApplicationException(String.format("Invalid date %s. Should be a valid date in yyyy-MM-dd format", dateValue), Response.Status.BAD_REQUEST);
        }
    }

    private Set<String> getScacByInttraCompanyId(String inttraCompanyId) {
        Set<String> scacSet = new HashSet<>();
        if (NumberUtils.isDigits(inttraCompanyId)) {
            NetworkParticipant networkParticipant = networkParticipantClient.getByInttraCompanyId(Integer.valueOf(inttraCompanyId));
            if (networkParticipant != null) {
                scacSet.add(networkParticipant.getScacCode());
            } else {
                log.error("Could not find SCAC Code for INNTRA Company Id {}. Skipping", inttraCompanyId);
            }
        }
        return scacSet;
    }
}
