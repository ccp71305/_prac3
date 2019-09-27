package com.inttra.mercury.booking.carrierspotrates.client;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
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

    public SpotRates getSpotRateOffersForInttraCompanyId(String inttraCompanyId,
                                                         String carrierScac,
                                                         String departureDate,
                                                         List<Container> containers,
                                                         String originUnloc,
                                                         String destinationUnloc) {

        // check if processing is enabled and required params are available
        boolean enabled = isSpotRatesProcessingEnabled() ;
        if (enabled
                && inttraCompanyId != null
                && spotRatesConfig.size() > 0
                && spotRatesConfig.get("carrierCompanyIds").contains(inttraCompanyId)) {

            String serviceUri = String.format(definition.getUri() + "/brand/%s/departuredate/%s?", carrierScac, departureDate) ;

            StringBuilder params = new StringBuilder();
            if (containers != null && !containers.isEmpty()) {
                params.append("includeContainerInfo=").append("true");
                for (Container container : containers) {
                    params.append("&containers=").append(container.getCount()).append("x").append(container.getTypeCode());
                }
            }

            if (originUnloc != null) {
                params.append("&originUnLocCode=").append(originUnloc);
            }

            if (destinationUnloc != null) {
                params.append("&destinationUnLocCode=").append(destinationUnloc);
            }

            serviceUri = serviceUri + params;

            SpotRates spotRates = get(serviceUri, new GenericType<SpotRates>() {
            });
            // return null if no offers are available
            if (spotRates != null ) {
                /*Todo
                // save the new model to dynamo table
                //SpotRateOffersDao.save(SpotRatesDetail.builder.buiild());
                */
                return spotRates;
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

    public <T> SpotRates get(final String url, final GenericType<T> response) {
        return getInternal(url, (request) -> request.get(response));
    }

    @Timed
    private <T> SpotRates getInternal(final String path, final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = prepareWebTarget(path);
        //retry
        int i = 0;
        while (i < 3) {
            try {
                final Invocation.Builder preparedRequest = prepareAuthenticatedRequest(webTarget);
                T response = function.apply(preparedRequest);
                return mapCarrierResponseToCanonical(Optional.ofNullable(response));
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

    private <T> SpotRates mapCarrierResponseToCanonical(Optional<T> carrierResponse){
        //TODO - carrier response to canonical object mapping
        return new SpotRates();
    }

}
