package com.inttra.mercury.booking.carrierrule.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.validation.OptionalValidations;
import com.inttra.mercury.booking.validation.ValidationRuleInfo;
import com.inttra.mercury.config.ServiceDefinition;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class OptionalValidationsService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "optionalvalidations";

    private final String MODULE_TYPE = "booking";


    @Inject
    public OptionalValidationsService(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                 final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @ExternalCall
    public List<OptionalValidation> getOptionalValidations(String inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + (inttraCompanyId != null ? ("/" + inttraCompanyId) : "");
        final MultivaluedMap<String, Integer> params = new MultivaluedHashMap<>();

        Optional<List<OptionalValidation>> optionalValidations = client.get(serviceUri,params,new GenericType<List<OptionalValidation>>(){});
        return optionalValidations.orElse(Collections.emptyList());
    }

    public Set<String> getOptionalValidationRuleNames() {
        return Arrays.stream(OptionalValidations.class.getMethods())
                .flatMap(x -> Arrays.stream(x.getAnnotationsByType(ValidationRuleInfo.class)))
                .map(ValidationRuleInfo::ruleName).filter(val -> !Strings.isNullOrEmpty(val))
                .collect(Collectors.toSet());
    }

    public Set<String> listOptionalValidations(String carrierId) {
        return getOptionalValidations(carrierId).stream()
                .map(OptionalValidation::getRuleName).filter(Objects::nonNull).collect(Collectors.toSet());
    }

}
