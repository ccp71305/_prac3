package com.inttra.mercury.booking.carrierspotrates.service;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesDao;
import com.inttra.mercury.booking.carrierspotrates.mapping.MaerskResponseToCanonical;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Container;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.SpotRateCarrierConfig;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.util.IdGenerator;
import com.inttra.mercury.booking.util.Json;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;
import java.util.stream.Collectors;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
public class MaerskApiClient implements ApiClient {

    private static final String AUTHORIZATION = "Authorization";
    private static final int EXPIRES_WITH_IN_DAYS = 7;
    private static final String BRAND_S_DEPARTURE_DATE_S = "/brand/%s/departuredate/%s?";
    private static final String ORIGIN_UN_LOC_CODE = "&originUnLocCode=";
    private static final String DESTINATION_UN_LOC_CODE = "&destinationUnLocCode=";
    private static final String INCLUDE_CONTAINER_INFO = "includeContainerInfo=";
    private static final String CONTAINERS = "&containers=";
    private static final String X = "x";
    private static final String SPOT_RATES_CONTAINER_TYPES_JSON = "spotrates/containertypes.json";
    private final MaerskResponseToCanonical maerskResponseToCanonical;
    private final SpotRatesDao spotRatesDao;
    private final Client client;
    private final IdGenerator idGenerator;
    private final ReferenceDataService referenceDataService;
    private String authToken;
    private String containerTypeUrl;
    private final List<Container> containerTypes;
    private ContainerCache containerCache;
    private final Map<String, String> languageTermsAndConditions;

    @Inject
    public MaerskApiClient(MaerskResponseToCanonical maerskResponseToCanonical,
                           SpotRatesDao spotRatesDao,
                           @Named("spotRateClient") Client client,
                           IdGenerator idGenerator,
                           BookingConfig bookingConfig,
                           ReferenceDataService referenceDataService) throws IOException {
        this.maerskResponseToCanonical = maerskResponseToCanonical;
        this.spotRatesDao = spotRatesDao;
        this.client = client;
        this.idGenerator = idGenerator;
        this.referenceDataService = referenceDataService;
        this.containerTypes = Json.fromJsonArrayString(getResourceAsString(SPOT_RATES_CONTAINER_TYPES_JSON), new TypeReference<List<Container>>() {
        });

        this.languageTermsAndConditions = new HashMap<>();
        languageTermsAndConditions.put("", "https://terms.maersk.com/terms-spot-booking");
        languageTermsAndConditions.put("en", "https://terms.maersk.com/terms-spot-booking");
        languageTermsAndConditions.put("es", "https://terms.maersk.com/terms-spot-booking-spanish");
        languageTermsAndConditions.put("pt", "https://terms.maersk.com/terms-spot-booking-portuguese");
        languageTermsAndConditions.put("zh-cn", "https://terms.maersk.com/terms-spot-booking-chinese");
        languageTermsAndConditions.put("zh-hk", "https://terms.maersk.com/terms-spot-booking-chinese");
        languageTermsAndConditions.put("zh-tw", "https://terms.maersk.com/terms-spot-booking-chinese");

        //Added these to account for non-standard strings used menu & other places. 
        languageTermsAndConditions.put("zh_cn", "https://terms.maersk.com/terms-spot-booking-chinese");
        languageTermsAndConditions.put("zh_hk", "https://terms.maersk.com/terms-spot-booking-chinese");
        languageTermsAndConditions.put("zh_tw", "https://terms.maersk.com/terms-spot-booking-chinese");
    }

    @Override
    public SpotRates getSpotRates(String inttraCompanyId,
                                  String carrierScac,
                                  SpotRateCarrierConfig carrierConfig,
                                  String departureDate,
                                  List<com.inttra.mercury.booking.carrierspotrates.model.canonical.Container> containers,
                                  String originUnloc,
                                  String destinationUnloc,
                                  String preferredLanguage,
                                  Audit audit) {
        String serviceUri = carrierConfig.getSpotRatesURL() + String.format(BRAND_S_DEPARTURE_DATE_S, carrierScac, departureDate);

        this.authToken = carrierConfig.getAuthToken();
        this.containerTypeUrl = carrierConfig.getContainerTypesURL();

        if (StringUtils.isBlank(serviceUri) || StringUtils.isBlank(authToken)) {
            log.error("Maersk Spot ScheduleRate API Auth URl/Token is not Configured");
            return null;
        }

        try {
            serviceUri = serviceUri.concat(getQueryParams(containers, originUnloc, destinationUnloc));
        } catch (IllegalArgumentException ex) {
            log.error(ex.getMessage(), ex);
            return null;
        }

        Optional<Offers> response = get(serviceUri, new GenericType<Offers>() {
        });

        SpotRates spotRates;
        if (response.isPresent() && !response.get().getOffers().isEmpty()) {
            try {
                String spotRateId = idGenerator.getUniqueId(Instant.now().toEpochMilli(), inttraCompanyId);

                String termsAndConditionsURL = languageTermsAndConditions.getOrDefault(
                        StringUtils.lowerCase(preferredLanguage),
                        languageTermsAndConditions.get(StringUtils.EMPTY)); //Default English.

                spotRates = this.maerskResponseToCanonical.map(spotRateId, response.get(), termsAndConditionsURL);
                if (spotRates != null) {
                    SpotRates spotRates1 = saveSpotRates(inttraCompanyId, carrierScac, departureDate, originUnloc, destinationUnloc, audit, response, spotRates, spotRateId);
                    if (spotRates1 != null) return spotRates1;
                }
            } catch (Exception ex) {
                log.warn("Carrier Response to spot rates mapping error : ", ex);
            }
        }
        return null;
    }

    private SpotRates saveSpotRates(String inttraCompanyId, String carrierScac, String departureDate, String originUnloc, String destinationUnloc, Audit audit, Optional<Offers> response, SpotRates spotRates, String spotRateId) {
        try {
            this.spotRatesDao.saveSpotRates(inttraCompanyId, audit, Json.toJsonString(response.get()), spotRates, spotRateId);
            log.info(" Booker :" + audit.getCreatedById()
                    + " searched for spot rates from SCAC:" + carrierScac
                    + " Carrier Id: " + inttraCompanyId
                    + " Origin UNLOC: " + originUnloc
                    + " Destination UNLOC: " + destinationUnloc
                    + " Departure Date: " + departureDate
                    + " and saved as SPOT RATE ID: " + spotRateId);
            return spotRates;
        } catch (Exception ex) {
            log.warn("Error in saving to Dynamo : ", ex);
        }
        return null;
    }

    public <T> Optional<T> get(final String url, final GenericType<T> response) {
        log.info("Spot rate external service URL called = {}", url);
        return getInternal(url, (request) -> request.get(response));
    }

    @Timed
    private <T> Optional<T> getInternal(final String path, final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(path);
        final Invocation.Builder preparedRequest = webTarget
                .request()
                .header(AUTHORIZATION, this.authToken)
                .accept(APPLICATION_JSON);
        //retry
        int i = 0;
        while (i < 3) {
            try {
                T response = function.apply(preparedRequest);
                return Optional.ofNullable(response);
            } catch (WebApplicationException | ProcessingException e) {
                log.warn("Retrying GET call to following service: " + webTarget.getUri().toString() + " \n exception: \n", e);
                if (i == 2) {
                    log.error(e.getClass().getName() + " occurred while calling GET to following service: " + webTarget.getUri().toString(), e);
                    return Optional.empty();
                }
            } catch (Exception ex) {
                log.error("Exception occurred while calling GET to following service: " + webTarget.getUri().toString(), ex);
                return Optional.empty();
            }
            i++;
        }
        log.warn("Could not connect to external api after 3 retries. API url: " + webTarget.getUri().toString());
        return Optional.empty();
    }

    private WebTarget prepareWebTarget(final String url) {
        return this.client.target(url);
    }

    private String getContainerNameFromIsoCode(String isoCode) {
        getContainerCache();
        Optional<Container> container = this.containerCache.containers.stream().filter(c -> c.getIso().equalsIgnoreCase(isoCode)).findFirst();
        if (container.isPresent()) {
            return container.get().getName();
        } else {
            Optional<ContainerType> containerType = this.referenceDataService.getContainerGroupType(isoCode);
            if (containerType.isPresent()) {
                Optional<Container> containerWithGroupCode = this.containerCache.containers.stream()
                        .filter(Objects::nonNull)
                        .filter(c -> c.getGroupCode() != null)
                        .filter(c -> c.getGroupCode().equalsIgnoreCase(containerType.get().getGroupCode()))
                        .findFirst();
                if (containerWithGroupCode.isPresent()) {
                    return containerWithGroupCode.get().getName();
                }
            }
            throw new IllegalArgumentException("Container with Iso code : " + isoCode + " is not supported by MAERSK Spot Rates");
        }
    }

    private List<Container> callContainerTypeService() {
        Optional<List<Container>> response = get(this.containerTypeUrl, new GenericType<List<Container>>() {
        });
        return response.orElse(this.containerTypes);
    }

    private boolean isWithinExpiresConfig(Instant createdOn) {
        Instant now = Instant.now();
        Instant twentyFourHoursEarlier = now.minus(EXPIRES_WITH_IN_DAYS, ChronoUnit.DAYS);
        return createdOn.isBefore(twentyFourHoursEarlier) && createdOn.isBefore(now);
    }

    private String getResourceAsString(String resource) throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    private void getContainerCache() {
        if (containerCache == null || isWithinExpiresConfig(this.containerCache.createdOn)) {
            this.containerCache = new ContainerCache();
            this.containerCache.createdOn = LocalDateTime.now().toInstant(ZoneOffset.UTC);
            this.containerCache.containers = getContainerTypes();
        }
    }

    private List<Container> getContainerTypes() {
        List<Container> containers = callContainerTypeService();
        containers.forEach(container -> this.referenceDataService.getContainerGroupType(container.getIso())
                .ifPresent(type -> container.setGroupCode(type.getGroupCode())));
        return containers;
    }

    private String getQueryParams(List<com.inttra.mercury.booking.carrierspotrates.model.canonical.Container> containers,
                                  String originUnloc,
                                  String destinationUnloc) {
        StringBuilder params = new StringBuilder();
        if (containers != null && !containers.isEmpty()) {
            params.append(INCLUDE_CONTAINER_INFO).append(true);
            Map<String, Integer> consolidatedContainers = containers
                    .stream()
                    .filter(c -> StringUtils.isNotBlank(c.getIsoCode()))
                    .collect(
                            Collectors.groupingBy(com.inttra.mercury.booking.carrierspotrates.model.canonical.Container::getIsoCode,
                                    Collectors.summingInt(com.inttra.mercury.booking.carrierspotrates.model.canonical.Container::getCount)));

            consolidatedContainers.forEach((type, count) -> params.append(CONTAINERS).append(count).append(X).append(getContainerNameFromIsoCode(type)));
        }
        params.append(ORIGIN_UN_LOC_CODE).append(originUnloc);
        params.append(DESTINATION_UN_LOC_CODE).append(destinationUnloc);
        return params.toString();
    }

    private class ContainerCache {
        Instant createdOn;
        List<Container> containers;
    }
}
