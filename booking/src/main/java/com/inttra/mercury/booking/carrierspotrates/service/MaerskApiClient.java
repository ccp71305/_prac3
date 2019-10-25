package com.inttra.mercury.booking.carrierspotrates.service;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesDao;
import com.inttra.mercury.booking.carrierspotrates.mapping.MaerskResponseToCanonical;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.SpotRateConfig;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.util.IdGenerator;
import com.inttra.mercury.booking.util.Json;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.glassfish.jersey.client.ClientProperties;

import javax.inject.Inject;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
public class MaerskApiClient implements ApiClient {

    private static final String SPOT_RATES_URL = "spotRatesURL";
    private static final String AUTH_TOKEN = "authToken";
    private static final String AUTHORIZATION = "Authorization";
    private static final String TERMS_AND_CONDITIONS_URL = "termsAndConditionsUrl";
    private static final String CONTAINER_TYPES_URL = "containerTypesURL";
    private MaerskResponseToCanonical maerskResponseToCanonical;
    private SpotRatesDao spotRatesDao;
    private Client client;
    private IdGenerator idGenerator;
    private SpotRateConfig spotRateConfig;
    private String authToken;
    private String containerTypeUrl;

    @Inject
    public  MaerskApiClient(MaerskResponseToCanonical maerskResponseToCanonical,
                            SpotRatesDao spotRatesDao,
                            Client client,
                            IdGenerator idGenerator,
                            BookingConfig bookingConfig){
        this.maerskResponseToCanonical = maerskResponseToCanonical;
        this.spotRatesDao = spotRatesDao;
        this.client = client;
        this.idGenerator = idGenerator;
        this.spotRateConfig = bookingConfig.getSpotRatesConfig();
    }


    @Override
    public SpotRates getSpotRates(String inttraCompanyId,
                                  String carrierScac,
                                  String departureDate,
                                  List<Container> containers,
                                  String originUnloc,
                                  String destinationUnloc,
                                  Audit audit) {
        Map<String, String> carrierConfig = this.spotRateConfig.getCarrierConfig().get(Integer.valueOf(inttraCompanyId));
        String serviceUri = carrierConfig.get(SPOT_RATES_URL) + String.format("/brand/%s/departuredate/%s?", carrierScac, departureDate);
        this.authToken = carrierConfig.get(AUTH_TOKEN);
        String termsAndConditionsURL = carrierConfig.get(TERMS_AND_CONDITIONS_URL);
        this.containerTypeUrl = carrierConfig.get(CONTAINER_TYPES_URL);


        if(StringUtils.isBlank(serviceUri) || StringUtils.isBlank(authToken)){
            log.error("Maersk Spot ScheduleRate API Auth URl/Token is not Configured");
            return null;
        }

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
                String spotRateId = idGenerator.getUniqueId(Instant.now().toEpochMilli(), inttraCompanyId);
                spotRates = this.maerskResponseToCanonical.map(spotRateId, response.get());
                if (spotRates != null) {
                    try {
                        this.spotRatesDao.saveSpotRates(inttraCompanyId, audit, Json.toJsonString(response.get()), spotRates, spotRateId);
                        spotRates.setTermsAndConditionsUrl(termsAndConditionsURL);
                        return spotRates;
                    } catch (Exception ex) {
                        log.warn("Error in saving to Dynamo : " , ex);
                    }
                }
            } catch (Exception ex) {
                log.warn("Carrier Response to spot rates mapping error : " , ex);
            }
        }
        return  null;
    }

    public <T> Optional<T> get(final String url, final GenericType<T> response) {
        return getInternal(url, (request) -> request.get(response));
    }

    @Timed
    private <T> Optional<T> getInternal(final String path, final Function<Invocation.Builder, T> function)  {
        final WebTarget webTarget = prepareWebTarget(path);
        //retry
        int i = 0;
        while (i < 3) {
            try {
                final Invocation.Builder preparedRequest = webTarget
                        .request()
                        .header(AUTHORIZATION, this.authToken)
                        .accept(APPLICATION_JSON);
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

    private WebTarget prepareWebTarget(final String url) {
        // override default timeout value for all requests to config values
        this.client.property(ClientProperties.CONNECT_TIMEOUT, this.spotRateConfig.getConnectTimeout());
        this.client.property(ClientProperties.READ_TIMEOUT, this.spotRateConfig.getReadTimeout());
        return this.client.target(url);
    }

    private String getContainerNameFromIsoCode(String isoCode){

    }

    private List<com.inttra.mercury.booking.carrierspotrates.model.maersk.Container> callContainerTypeService(){
        try {
            Optional<List<com.inttra.mercury.booking.carrierspotrates.model.maersk.Container>> response = get(this.containerTypeUrl, new GenericType<List<com.inttra.mercury.booking.carrierspotrates.model.maersk.Container>>() {
            });


        }catch (Exception ex){

        }
    }
}
