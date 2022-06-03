package com.inttra.mercury.connections.paymentproviders.paycargo;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.client.ExternalServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

@Slf4j
public class PaycargoPaymentProvider extends PaymentProvider {

    private static final String PAYMENT_PROVIDER_NAME = "PAYCARGO";
    private static final String SERVICE_NAME = "paycargo";

    private ServiceDefinition serviceDefinition;
    private ExternalServiceClient serviceClient;
    private GeographyService geographyService;

    @Inject
    public PaycargoPaymentProvider(NetworkParticipantService networkParticipantService,
                                   @Named(SERVICE_NAME) ServiceDefinition serviceDefinition,
                                   GeographyService geographyService,
                                   ExternalServiceClient serviceClient) {
        super(networkParticipantService);
        this.geographyService = geographyService;
        this.serviceClient = serviceClient;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    public void register(NetworkParticipant networkParticipant) {

            Instant start = Instant.now();
            log.info(String.format("PayCargo User Signup for inttraCompanyId %s - StateTime - %s", networkParticipant.getInttraCompanyId(), DATE_FORMATTER.format(start)));
        try {
            MultivaluedMap<String, String> parameters = getUserSignUpParameters(networkParticipant);
            log.info(String.format("PayCargo User Signup for inttraCompanyId %s - Parameters - %s", networkParticipant.getInttraCompanyId(), JsonSupport.toJson(parameters)));
            MultivaluedMap<String, Object> headers =  getUserSignupHeaders();
            log.info(String.format("PayCargo User Signup for inttraCompanyId %s - Headers - %s", networkParticipant.getInttraCompanyId(), JsonSupport.toJson(headers)));
            Response response = serviceClient.post(serviceDefinition.getUri(), null, parameters, headers, Response.class);
            log.info(String.format("PayCargo User Signup for inttraCompanyId %s - ResponseCode - %s - Response - %s", networkParticipant.getInttraCompanyId()
                    , response.getStatus(), response.readEntity(String.class)));
        }
        catch (Exception ex) {
            log.error(String.format("PayCargo User Signup for inttraCompanyId %s - Errored: ", networkParticipant.getInttraCompanyId()), ex);
        }
            Instant end = Instant.now();
            log.info(String.format("PayCargo User Signup for inttraCompanyId %s - EndTime - %s & TimeTaken - %s",
                    networkParticipant.getInttraCompanyId(),
                    DATE_FORMATTER.format(end),
                    Duration.between(start, end).toMillis()));
    }

    @Override
    public String getProviderName() {
        return PAYMENT_PROVIDER_NAME;
    }

    private MultivaluedMap<String, String> getUserSignUpParameters(NetworkParticipant networkParticipant) {
        MultivaluedMap<String, String> parameters = new MultivaluedHashMap<>();

        // DEFAULT
        addToMap(parameters, PaycargoConstants.KEY_REGISTER, PaycargoConstants.VALUE_REGISTER);
        addToMap(parameters, PaycargoConstants.KEY_THIRD_PARTY_NAME, PaycargoConstants.VALUE_THIRD_PARTY_NAME);
        addToMap(parameters, PaycargoConstants.KEY_EXTERNAL_ID, networkParticipant.getInttraCompanyId().toString());

        Address npAddress = networkParticipant.getAddress().stream()
                .filter(Objects::nonNull)
                .findFirst().orElse(null);

        String name = !Strings.isNullOrEmpty(networkParticipant.getName()) ? networkParticipant.getName() :
                String.format("%s %s", Strings.nullToEmpty(networkParticipant.getName1()), Strings.nullToEmpty(networkParticipant.getName2()));
        addToMap(parameters, PaycargoConstants.KEY_NAME, name);

        String networkFunction = networkParticipant.getNetworkFunction().stream().map(nFunction -> nFunction.getFunctionCode().name())
                .filter(Objects::nonNull).findFirst().orElse(null);
        addToMap(parameters, PaycargoConstants.KEY_REGISTER_AS, networkFunction);


        // Address
        if(npAddress != null) {
            addToMap(parameters, PaycargoConstants.KEY_ADDRESS, npAddress.getStreet1());
            addToMap(parameters, PaycargoConstants.KEY_CITY, npAddress.getCity());
            addToMap(parameters, PaycargoConstants.KEY_ZIP, npAddress.getPostalCode());

            Country country = null;
            if(!Strings.isNullOrEmpty(npAddress.getCountry())) {
                country = geographyService.getCountry(Country.builder().standardName(npAddress.getCountry()).build());
            }

            if(country != null) {
                addToMap(parameters, PaycargoConstants.KEY_COUNTRY, country.getISOAlpha2Code());
            }

            Subdivision subdivision = null;
            if(!Strings.isNullOrEmpty(npAddress.getSubdivision())) {
                subdivision = geographyService.getSubdivision(Subdivision.builder().standardName(npAddress.getSubdivision()).build());
            }

            if(subdivision != null) {
                addToMap(parameters, PaycargoConstants.KEY_STATE, subdivision.getISOAlpha2Code());
            }
        }
        return parameters;
    }

    private MultivaluedMap<String, Object> getUserSignupHeaders() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        addToMap(headers, PaycargoConstants.KEY_HEADER_CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED);
        return headers;
    }

    private <P> void addToMap(MultivaluedMap<String, P> map, String key, P value) {
        if(value != null) {
            map.add(key, value);
        }
    }

}
