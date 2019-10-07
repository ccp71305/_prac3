package com.inttra.mercury.booking.carrierspotrates.client;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesDao;
import com.inttra.mercury.booking.carrierspotrates.mapping.CarrierResponseToCanonical;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.util.IdGenerator;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.glassfish.jersey.client.ClientProperties;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

@Singleton
@Slf4j
public class CarrierRatesClient {
    public static final int DAYS_TO_EXPIRE = 400;
    private final String SERVICE_KEY = "spot-rates";

    private final ServiceDefinition definition;
    private final Client client;
    private BookingConfig config;
    private Map<String, List<String>> spotRatesConfig;
    private CarrierResponseToCanonical carrierResponseToCanonical;
    private NetworkParticipantService networkParticipantService;
    private IdGenerator idGenerator;
    private SpotRatesDao spotRatesDao;

    @Inject
    public CarrierRatesClient(Client client,
                              @Named(SERVICE_KEY) ServiceDefinition definition,
                              BookingConfig bookingConfig,
                              CarrierResponseToCanonical carrierResponseToCanonical,
                              NetworkParticipantService networkParticipantService,
                              IdGenerator idGenerator,
                              SpotRatesDao spotRatesDao) {
        this.client = client;
        this.definition = definition;
        this.config = bookingConfig;
        this.spotRatesConfig = bookingConfig == null ? null : bookingConfig.getSpotRatesConfig();
        this.carrierResponseToCanonical = carrierResponseToCanonical;
        this.networkParticipantService = networkParticipantService;
        this.idGenerator = idGenerator;
        this.spotRatesDao = spotRatesDao;
    }

    public SpotRates getSpotRateOffersForInttraCompanyId(InttraPrincipal actor,
                                                         String inttraCompanyId,
                                                         String carrierScac,
                                                         String departureDate,
                                                         List<Container> containers,
                                                         String originUnloc,
                                                         String destinationUnloc) {

        // check if processing is enabled and required params are available
        boolean enabled = isSpotRatesProcessingEnabled();
        if (enabled
                && inttraCompanyId != null
                && spotRatesConfig.size() > 0
                && spotRatesConfig.get("carrierCompanyIds").contains(inttraCompanyId)) {

            if (StringUtils.isBlank(carrierScac)) {
                Optional<NetworkParticipant> networkParticipant = this.networkParticipantService.getByInttraCompanyId(inttraCompanyId);
                if (networkParticipant.isPresent()) {
                    carrierScac = networkParticipant.get().getScacCode();
                } else {
                    log.warn("No Scac found for Inttra Company Id : " + inttraCompanyId);
                    return null;
                }
            }

            String serviceUri = definition.getUri() + String.format("/brand/%s/departuredate/%s?", carrierScac, departureDate);

            StringBuilder params = new StringBuilder();
            if (containers != null && !containers.isEmpty()) {
                params.append("includeContainerInfo=").append("true");
                Map<String, Integer> consolidatedContainers = containers.stream().collect(
                        Collectors.groupingBy(Container::getIsoCode, Collectors.summingInt(Container::getCount)));
                //TODO - remove hard coding and uncomment below once we implement calling MAERSK API to get Container Names by ISO CODE
                //consolidatedContainers.forEach((type, count) -> params.append("&containers=").append(count).append("x").append(type));
                params.append("&containers=").append(10).append("x").append("20DRY");
            }

            params.append("&originUnLocCode=").append(originUnloc);
            params.append("&destinationUnLocCode=").append(destinationUnloc);
            serviceUri = serviceUri + params;

            Optional<Offers> response = get(serviceUri, new GenericType<Offers>() {
            });

            SpotRates spotRates;
            if (response.isPresent()) {
                try {
                    spotRates = this.carrierResponseToCanonical.map(carrierScac, response.get());
                    if (spotRates != null) {
                        try {
                            spotRates.setSpotRateId(saveSpotRates(inttraCompanyId, actor, Json.toJsonString(response.get()), spotRates));
                            return spotRates;
                        } catch (Exception ex) {
                            log.warn("Error in saving to Dynamo : " , ex);
                        }
                    }
                } catch (Exception ex) {
                    log.warn("Carrier Response to spot rates mapping error : " , ex);
                }
            }
        }
        // this carrier doesn't offer any spot rates.
        return null;
    }

    /*
        When carrier is:
         1. Maersk or its alliance partners - the response should map to: "Offers" object.
     */

    public <T> Optional<T> get(final String url, final GenericType<T> response) {
        return getInternal(url, (request) -> request.get(response));
    }

    @Timed
    private <T> Optional<T> getInternal(final String path, final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(path);
        //retry
        int i = 0;
        while (i < 3) {
            try {
                final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
                T response = function.apply(preparedRequest);
                return Optional.ofNullable(response);
            } catch (WebApplicationException | ProcessingException e) {
                log.warn("number of retries : " + i);
                log.warn("Retrying GET call to following service: " + webTarget.getUri().toString() + " \n exception: \n" , e);
                i++;
                if (i == 3) {
                    log.error("Exception occurred while calling GET to following service: " + webTarget.getUri().toString(), e);
                    return Optional.empty();
                }
            }
        }
        //exhausted retries throw Runtime Exception.
        log.warn("Could not connect to external api after 3 retries. API url: " + webTarget.getUri().toString());
        return Optional.empty();
    }

    private Invocation.Builder prepareAuthenticatedRequest(final WebTarget webTarget) {
        String token = getMaerskAPIToken();
        return webTarget
                .request()
                .header("Authorization", token)
                .accept(APPLICATION_JSON);
    }

    private WebTarget prepareWebTarget(final String url) {
        // override default timeout value for all requests to 5 secs
        client.property(ClientProperties.CONNECT_TIMEOUT, 15000);
        client.property(ClientProperties.READ_TIMEOUT, 15000);
        return client.target(url);
    }

    private String getMaerskAPIToken() {
        if (config != null) {
            try {
                return config.getMaerskAPIToken();
            } catch (Exception e) {
                throw new RuntimeException("Please configure a valid token for Maersk Spot ScheduleRate API", e);
            }
        } else {
            throw new RuntimeException("Please configure a valid token for Maersk Spot ScheduleRate API");
        }
    }

    private boolean isSpotRatesProcessingEnabled() {
        if (config != null) {
            return Boolean.valueOf(config.getSpotRatesEnabled());
        } else {
            log.error("Please configure a valid choice for carrier spot rates processing. Accepted values are true of false");
            return false;
        }
    }

    private String saveSpotRates(String inttraCompanyId, InttraPrincipal actor, String carrierResponse, SpotRates spotRates) {
        String uniqueId = idGenerator.getUniqueId(Instant.now().toEpochMilli(), inttraCompanyId);
        Audit audit = new Audit(actor);
        SpotRatesDetail spotRatesDetail = new SpotRatesDetail(
                calcRandomUUID(),
                uniqueId,
                calcExpiresOn(audit.getCreatedDateUtc())
        );
        spotRatesDetail.setAudit(audit);
        spotRatesDetail.setCarrierId(inttraCompanyId);
        spotRatesDetail.setSpotRates(spotRates);
        spotRatesDetail.setCarrierResponse(carrierResponse);
        this.spotRatesDao.save(spotRatesDetail);
        return uniqueId;
    }

    private String calcRandomUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    private Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(DAYS_TO_EXPIRE);
        return Date.from(expiresOn.toInstant());
    }
}
