package com.inttra.mercury.booking.carrierspotrates.client;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.carrierspotrates.mapping.CarrierResponseToCanonical;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;
import com.inttra.mercury.booking.config.BookingConfig;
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
    private CarrierResponseToCanonical carrierResponseToCanonical;

    @Inject
    public CarrierRatesClient(Client client,
                              @Named(SERVICE_KEY) ServiceDefinition definition,
                              BookingConfig bookingConfig,
                              CarrierResponseToCanonical carrierResponseToCanonical) {
        this.client = client;
        this.definition = definition;
        this.config = bookingConfig;
        this.spotRatesConfig = bookingConfig == null ? null : bookingConfig.getSpotRatesConfig();
        this.carrierResponseToCanonical = carrierResponseToCanonical;
    }

    public SpotRates getSpotRateOffersForInttraCompanyId(String inttraCompanyId,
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
                //TODO hit NW API to get scac from ID
                carrierScac = "maeu";
            }

            String serviceUri = String.format(definition.getUri() + "/brand/%s/departuredate/%s?", carrierScac, departureDate);

            StringBuilder params = new StringBuilder();
            if (containers != null && !containers.isEmpty()) {
                params.append("includeContainerInfo=").append("true");
                for (Container container : containers) {
                    params.append("&containers=").append(container.getCount()).append("x").append(container.getIsoCode());
                }
            }

            if (originUnloc != null) {
                params.append("&originUnLocCode=").append(originUnloc);
            }

            if (destinationUnloc != null) {
                params.append("&destinationUnLocCode=").append(destinationUnloc);
            }

            serviceUri = serviceUri + params;

            Optional<Offers> response = get(serviceUri, new GenericType<Offers>() {
            });

            SpotRates spotRates = null;
            if (response.isPresent()) {
                try {
                    spotRates = this.carrierResponseToCanonical.map(carrierScac, response.get());
                    /*Todo
                // save the new model to dynamo table
                //SpotRateOffersDao.save(SpotRatesDetail.builder.buiild());
                */
                    return spotRates;
                } catch (Exception ex) {
                    log.warn("Carrier Response to spot rates mapping error : " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        }
        // this carrier doesn't offer any spot rates.
        return null;
    }

    /*Optional<T>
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
                log.warn("Retrying GET call to following service: " + webTarget.getUri().toString() + " \n exception: \n" + e.getMessage());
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
}
