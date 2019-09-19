package com.inttra.mercury.booking.carrierspotrates.client;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRateOffersDao;
import com.inttra.mercury.booking.carrierspotrates.model.Offers;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

@Singleton
@Slf4j
public class CarrierRatesClient {
    private final String SERVICE_KEY = "spot-rates";

    private final ServiceDefinition definition;
    private final Client client;
    private BookingConfig config;
    private Map<String, List<String>> spotRatesConfig;

    @Inject
    public CarrierRatesClient(Client client, @Named(SERVICE_KEY) ServiceDefinition definition, BookingConfig config) {
        this.client = client;
        this.definition = definition;
        this.config = config;
        this.spotRatesConfig = config == null ? null : config.getSpotRatesConfig();
    }

    public Offers getSpotRateOffersForInttraCompanyId(String inttraCompanyId, String scac, String departuredate,
                                                      List<String> containers, String productCode, String numberOfWeeks,
                                                      String originUnLocCode, String originRkstCode, String originGeoId,
                                                      String destinationUnLocCode, String destinationRkstCode, String destinationGeoId) {

        // check if processing is enabled and required params are available
        boolean enabled = isSpotRatesProcessingEnabled() ;
        if (enabled
                && inttraCompanyId != null
                && spotRatesConfig.size() > 0
                && spotRatesConfig.get("carrierCompanyIds").contains(inttraCompanyId)) {
            scac = scac != null ? scac.toLowerCase() : null;
            String serviceUri = String.format(definition.getUri() + "/brand/%s/departuredate/%s?", scac, departuredate) ;

            StringBuilder params = new StringBuilder();
            if (!containers.isEmpty()) {
                params.append("includeContainerInfo=").append("true");
                for (String container : containers) {
                    params.append("&containers=").append(container);
                }
            }
            if (productCode != null) {
                params.append("&productCode=").append(productCode);
            }
            if (numberOfWeeks != null) {
                params.append("&numberOfWeeks=").append(numberOfWeeks);
            }
            if (originUnLocCode != null) {
                params.append("&originUnLocCode=").append(originUnLocCode);
            }
            if (originRkstCode != null) {
                params.append("&originRkstCode=").append(originRkstCode);
            }
            if (originGeoId != null) {
                params.append("&originGeoId=").append(originGeoId);
            }
            if (destinationUnLocCode != null) {
                params.append("&destinationUnLocCode=").append(destinationUnLocCode);
            }
            if (destinationRkstCode != null) {
                params.append("&destinationRkstCode=").append(destinationRkstCode);
            }
            if (destinationGeoId != null) {
                params.append("&destinationGeoId=").append(destinationGeoId);
            }
            serviceUri = serviceUri + params;

            Optional<Offers> offers = get(serviceUri, new GenericType<Offers>() {
            });
            // return null if no offers are available
            if (offers != null && offers.isPresent()) {
                /*Todo
                // save the new model to dynamo table
                //SpotRateOffersDao.save(OffersDetail.builder.buiild());
                */
                return offers.get();
            } else {
                return null;
            }
        } else {
            // this carrier doesn't offer any spot rates.
            return null;
        }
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
                log.warn("Retrying GET call to following service: " + webTarget.getUri().toString());
                i++;
                if (i == 3) {
                    log.error("Exception occurred while calling GET to following service: " + webTarget.getUri().toString(), e);
                    throw e;
                }
            }
        }
        //exhausted retries throw Runtime Exception.
        throw new RuntimeException("Could not connect to external api after 3 retries. API url: " + webTarget.getUri().toString());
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
                throw new RuntimeException("Please configure a valid token for Maersk Spot Rates API", e);
            }
        } else {
            throw new RuntimeException("Please configure a valid token for Maersk Spot Rates API");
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

}
