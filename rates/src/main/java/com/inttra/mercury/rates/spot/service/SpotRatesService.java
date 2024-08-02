package com.inttra.mercury.rates.spot.service;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.rates.networkservices.geography.GeographyClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.spot.clients.SpotRatesClient;
import com.inttra.mercury.rates.spot.clients.SpotRatesClientFactory;
import com.inttra.mercury.rates.spot.dynamodb.SpotRatesDao;
import com.inttra.mercury.rates.spot.model.Audit;
import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.model.canonical.SpotRatesDetail;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.WebApplicationException;;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class SpotRatesService {
    private static final String ORIGIN = "Origin";
    private static final String DESTINATION = "Destination";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final GeographyClient geographyClient;
    private final SpotRatesClientFactory spotRatesClientFactory;
    private final SpotRatesDao spotRatesDao;

    @Inject
    public SpotRatesService(GeographyClient geographyClient,
                            SpotRatesClientFactory spotRatesClientFactory,
                            SpotRatesDao spotRatesDao) {
        this.spotRatesClientFactory = spotRatesClientFactory;
        this.geographyClient = geographyClient;
        this.spotRatesDao = spotRatesDao;
    }

    public List<SpotRates> getSpotRateOffersByScac(InttraPrincipal actor,
                                                   String scacs,
                                                   String originUnLoc,
                                                   String destinationUnloc,
                                                   String departureDateValue,
                                                   String containers) {

        Set<NetworkParticipant> networkParticipants = getValidatedNetworkParticipantsFromScacCodes(scacs);
        return getSpotRateOffers(actor, networkParticipants, originUnLoc, destinationUnloc, departureDateValue, containers);
    }

    public List<SpotRates> getSpotRateOffersByInttraCompanyId(InttraPrincipal actor,
                                                              String inttraCompanyId,
                                                              String originUnLoc,
                                                              String destinationUnloc,
                                                              String departureDateValue,
                                                              String containers) {

        Set<NetworkParticipant> networkParticipants = getValidatedNetworkParticipantsFromInttraCompanyId(inttraCompanyId);
        return getSpotRateOffers(actor, networkParticipants, originUnLoc, destinationUnloc, departureDateValue, containers);
    }

    private List<SpotRates> getSpotRateOffers(InttraPrincipal actor,
                                             Set<NetworkParticipant> networkParticipants,
                                             String originUnLoc,
                                             String destinationUnloc,
                                             String departureDateValue,
                                             String containers) {

        Geography origin = validateLocation(originUnLoc, ORIGIN);
        Geography destination = validateLocation(destinationUnloc, DESTINATION);
        String departureDate = validateDate(departureDateValue);
        Set<Container> containerSet = splitContainers(containers);
        Audit audit = new Audit(actor);
        String preferredLanguage = (actor instanceof User) ?
                StringUtils.defaultIfBlank(((User) actor).getPreferredLanguage(), "") :
                "";
        return networkParticipants
                .stream()
                .map(networkParticipant -> {
                    return collectRates(networkParticipant,
                            audit,
                            departureDate,
                            containerSet,
                            origin.getUnLocode(),
                            destination.getUnLocode(),
                            preferredLanguage
                    );
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private SpotRates collectRates(NetworkParticipant networkParticipant,
                                   Audit audit,
                                   String departureDate,
                                   Set<Container> containers,
                                   String originUnloc,
                                   String destinationUnloc,
                                   String preferredLanguage) {
        SpotRatesClient spotRatesClient = spotRatesClientFactory.getSpotRatesClientFromScac(networkParticipant.getScacCode());
        if (spotRatesClient == null) {
            return null;
        }
        return spotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, preferredLanguage);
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

    private Set<NetworkParticipant> getValidatedNetworkParticipantsFromScacCodes(String scacs) {
        if (Strings.isNullOrEmpty(scacs)) {
            return spotRatesClientFactory.getNetworkParticipantsWithSpotRates();
        }
        Set<NetworkParticipant> networkParticipants = new HashSet<>();
        for (String scac : scacs.toUpperCase().split(",")) {
            NetworkParticipant networkParticipant = spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(scac.trim());
            if (networkParticipant != null) {
                networkParticipants.add(networkParticipant);
            } else {
                log.error("SCAC Code {} is not a valid carrier who offers Spot Rates. Skipping", scac);
            }
        }
        return networkParticipants;
    }

    private Set<NetworkParticipant> getValidatedNetworkParticipantsFromInttraCompanyId(String inttraCompanyId) {
        if (NumberUtils.isDigits(inttraCompanyId)) {
            NetworkParticipant networkParticipant = spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByInttraCompanyId(Integer.valueOf(inttraCompanyId));
            if (networkParticipant != null) {
                return Sets.newHashSet(networkParticipant);
            }
        }
        log.error("INTTRA Company Id {} is not a valid carrier who offers Spot Rates. Skipping", inttraCompanyId);
        return Collections.emptySet();
    }

    public List<SpotRates> getSpotRateById(String hashKey) {
        List<SpotRatesDetail> spotRatesDetails = spotRatesDao.findBySpotRateId(hashKey);
        if (spotRatesDetails == null || spotRatesDetails.isEmpty()) {
            return Collections.emptyList();
        }
        return spotRatesDetails
                .stream()
                .map(SpotRatesDetail::getSpotRates)
                .collect(Collectors.toList());
    }
}
