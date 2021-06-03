package com.inttra.mercury.booking.carrierrule.service;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class OptionalValidationServiceCacheImpl implements OptionalValidationsService{
    
    private final ServiceCache<String, List<OptionalValidation>> companyIdToSubscriptionCache;
    
    @Inject
    public OptionalValidationServiceCacheImpl(
        @Named(LocalCacheModule.OV_CACHE) ServiceCache<String, List<OptionalValidation>> companyIdToOVCache) {
        this.companyIdToSubscriptionCache = companyIdToOVCache;
    }
    
    public List<OptionalValidation> getOptionalValidations(String companyId) {
        if (StringUtils.isBlank(companyId)) {
            return Collections.emptyList();
        }        
        return companyIdToSubscriptionCache.getValue(companyId).orElse(Collections.emptyList());
    }
    
    public Set<String> listOptionalValidations(String carrierId) {
        return getOptionalValidations(carrierId).stream()
            .filter(Objects::nonNull)
            .map(OptionalValidation::getRuleName)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    }
}
