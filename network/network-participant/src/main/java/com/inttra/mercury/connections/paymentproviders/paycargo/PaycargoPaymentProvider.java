package com.inttra.mercury.connections.paymentproviders.paycargo;

import com.google.common.base.Charsets;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.client.ExternalServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.connections.paymentproviders.paycargo.model.PaycargoUserSignUpResponse;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CurrencyCode;
import com.inttra.mercury.geography.model.Region;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.validator.BeanValidator;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.net.URLEncoder;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class PaycargoPaymentProvider extends PaymentProvider {

    private static final String PAYMENT_PROVIDER_NAME = "PAYCARGO";
    private static final String SERVICE_NAME = "paycargo-signup";

    private ServiceDefinition serviceDefinition;
    private ExternalServiceClient serviceClient;
    private GeographyService geographyService;

    @Inject
    public PaycargoPaymentProvider(NetworkParticipantService networkParticipantService,
                                   @Named(SERVICE_NAME) ServiceDefinition serviceDefinition,
                                   GeographyService geographyService,
                                   ExternalServiceClient serviceClient,
                                   UserService userService) {
        super(networkParticipantService, userService);
        this.geographyService = geographyService;
        this.serviceClient = serviceClient;
        this.serviceDefinition = serviceDefinition;

        if (serviceDefinition.getRetryCount() != null && serviceDefinition.getRetryCount() > 0) {
            this.serviceClient.setRetryCount(serviceDefinition.getRetryCount());
        }
    }

    @Override
    public boolean register(PaymentRegistrationRequest request) {
        Instant start = Instant.now();
        boolean isRegistered = false;
        log.info(String.format("PayCargo User Signup for request %s - StateTime - %s", JsonSupport.toJson(request), DATE_FORMAT.format(Date.from(start))));
        try {

            NetworkParticipant nParticipant = getNetworkParticipant(request.getParticipantIdentifier());
            User companyUser = getUser(request.getUserId());
            Map<String, String> signUpParameters = getSignUpParameters(nParticipant, companyUser);

            // Region/Country mapping is used to roll-out paycargo integration by region
            if (signUpParameters != null && signUpParameters.containsKey(PaycargoConstants.KEY_REGION)) {

                // Service invocation
                isRegistered = paycargoSignUpService(signUpParameters, getUserSignupHeaders());

            }
            else {
                log.info(String.format("Paycargo registration skipped as region-country mapping is not configured. Request: %s", JsonSupport.toJson(request)));
            }
        }
        catch (Exception ex) {
            log.error(String.format("PayCargo User Signup for request %s - Errored.", JsonSupport.toJson(request)), ex);
            isRegistered = false;
        }
        Instant end = Instant.now();
        log.info(String.format("PayCargo User Signup for request %s - EndTime - %s & TimeTaken - %s (ms)",
                    JsonSupport.toJson(request),
                    DATE_FORMAT.format(Date.from(end)),
                    Duration.between(start, end).toMillis()));
        return isRegistered;
    }

    private boolean paycargoSignUpService(Map<String, String> signUpParameters, MultivaluedMap<String, Object> headers) {
        String inttraCompanyId = signUpParameters.getOrDefault(PaycargoConstants.KEY_EXTERNAL_ID, "");
        try {
            Entity payload = getPayloadEntity(signUpParameters);
            Response response = serviceClient.post(serviceDefinition.getUri(), payload, null, headers, Response.class);

            // Response Handling
            if (Response.Status.OK.getStatusCode() != response.getStatus()) {
                String error = String.format("Error: During Paycargo user signup invocation. ResponseCode %s , Message : %s", response.getStatusInfo().getStatusCode(), response.getStatusInfo().getReasonPhrase());
                throw new ProcessingException(error);
            } else {
                PaycargoUserSignUpResponse userSignUpResponse = response.readEntity(PaycargoUserSignUpResponse.class);
                BeanValidator.validateAndThrow(userSignUpResponse);
                if (!userSignUpResponse.getResult().getCode().equals(Response.Status.OK.getStatusCode())) {
                    String error = String.format("Error: Error response received during Paycargo user signup invocation. ResponseCode %s , Message : %s", userSignUpResponse.getResult().getCode(), userSignUpResponse.getResult().getMsg());
                    throw new ProcessingException(error);
                }
                log.info(String.format("Paycargo Request: companyId %s and Response: %s", inttraCompanyId, JsonSupport.toJson(userSignUpResponse)));
                return true;
            }
        }
        catch (Exception ex) {
            log.error(String.format("Error during paycargo user sign up invocation for companyId: %s", inttraCompanyId), ex);
        }
        return false;
    }

    private Entity getPayloadEntity(Map<String, String> signUpParameters) {
        if (signUpParameters == null && signUpParameters.isEmpty()) {
            throw new IllegalArgumentException("SignUp parameters cannot be empty");
        }
        String payloadStr = signUpParameters.entrySet().stream().map(entry ->
                String.format("%s=%s", entry.getKey(), URLEncoder.encode(Strings.nullToEmpty(entry.getValue()), Charsets.UTF_8)))
                .collect(Collectors.joining("&"));
        return Entity.entity(payloadStr, MediaType.APPLICATION_FORM_URLENCODED_TYPE);
    }

    @Override
    public String getProviderName() {
        return PAYMENT_PROVIDER_NAME;
    }

    private Map<String, String> getSignUpParameters(NetworkParticipant networkParticipant, User user) {
        Map<String, String> parameters = new HashMap<>();

        // DEFAULT
        parameters.put(PaycargoConstants.KEY_THIRD_PARTY_NAME, PaycargoConstants.VALUE_THIRD_PARTY_NAME);
        parameters.put(PaycargoConstants.KEY_EXTERNAL_ID, networkParticipant.getInttraCompanyId().toString());
        parameters.put(PaycargoConstants.KEY_BRANCH_CODE, PaycargoConstants.VALUE_BRANCH_CODE);
        parameters.put(PaycargoConstants.KEY_ACCOUNT, PaycargoConstants.VALUE_ACCOUNT);
        parameters.put(PaycargoConstants.KEY_ACCOUNT_NUMBER, PaycargoConstants.VALUE_ACCOUNT_NUMBER);
        parameters.put(PaycargoConstants.KEY_ROUTING_NUMBER, PaycargoConstants.VALUE_ROUTING_NUMBER);
        parameters.put(PaycargoConstants.KEY_EIN, PaycargoConstants.VALUE_EIN);
        parameters.put(PaycargoConstants.KEY_REGISTER_AS, PaycargoConstants.VALUE_REGISTER_AS_SHIPPER);

        Address npAddress = networkParticipant.getAddress().stream()
                .filter(Objects::nonNull)
                .findFirst().orElse(null);

        // Address
        if (npAddress != null) {
            String streetAdd = String.format("%s %s", Strings.nullToEmpty(npAddress.getStreet1()), Strings.nullToEmpty(npAddress.getStreet2()));
            streetAdd = streetAdd.length() > 50 ? streetAdd.substring(0, 50) : streetAdd;
            parameters.put(PaycargoConstants.KEY_ADDRESS, streetAdd);
            parameters.put(PaycargoConstants.KEY_CITY, npAddress.getCity());
            parameters.put(PaycargoConstants.KEY_ZIP, npAddress.getPostalCode());

            if (!Strings.isNullOrEmpty(npAddress.getCountry())) {
                Country country = geographyService.getCountry(Country.builder().standardName(npAddress.getCountry()).build());
                if(country != null) {
                    parameters.put(PaycargoConstants.KEY_COUNTRY, country.getISOAlpha2Code());

                    Optional<CurrencyCode> currencyCode = geographyService.getCurrencyCodeForCountry(country.getId(), PAYMENT_PROVIDER_NAME);
                    if(currencyCode.isPresent()) {
                        parameters.put(PaycargoConstants.KEY_CURRENCY, currencyCode.get().getAlphaCode());
                    }

                    Optional<Region> region = geographyService.getRegionForCountry(country.getId(), PAYMENT_PROVIDER_NAME);
                    if(region.isPresent()) {
                        parameters.put(PaycargoConstants.KEY_REGION, region.get().getName());
                    }
                }
            }

            if (!Strings.isNullOrEmpty(npAddress.getSubdivision())) {
                Subdivision subdivision = geographyService.getSubdivision(Subdivision.builder().standardName(npAddress.getSubdivision()).build());
                if(subdivision != null) {
                    parameters.put(PaycargoConstants.KEY_STATE, subdivision.getISOAlpha2Code());
                }
            }
        }

        if (user != null) {
            String name = Arrays.asList(user.getFirstName(), user.getMiddleName(), user.getSurName()).stream()
                    .filter(namePart -> !Strings.isNullOrEmpty(namePart)).collect(Collectors.joining(" "));
            parameters.put(PaycargoConstants.KEY_NAME, name);
            parameters.put(PaycargoConstants.KEY_FIRST_NAME, user.getFirstName());
            parameters.put(PaycargoConstants.KEY_LAST_NAME, user.getSurName());
            parameters.put(PaycargoConstants.KEY_PHONE, Strings.isNullOrEmpty(user.getPrimaryPhone()) ? PaycargoConstants.VALUE_PHONE_DEFAULT : user.getPrimaryPhone());
            parameters.put(PaycargoConstants.KEY_USER_EMAIL, user.getEmailAddress());
            parameters.put(PaycargoConstants.KEY_LOGIN, user.getLoginName());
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
