package com.inttra.mercury.booking.carrierrule;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.when;

public class OptionalValidationServiceCacheTest {
        static ServiceCache<String, List<OptionalValidation>> companyIdToOVCache;

        @BeforeAll
        public static void setUp() {
            companyIdToOVCache = Mockito.mock(ServiceCache.class);
        }

        @Test
        public void getOptionalValidations_returnsEmptyListWhenCompanyIdIsBlank() {
            OptionalValidationServiceCacheImpl service = new OptionalValidationServiceCacheImpl(companyIdToOVCache);
            List<OptionalValidation> result = service.getOptionalValidations(" ");
            Assertions.assertTrue(result.isEmpty());
        }

        @Test
        public void getOptionalValidations_returnsEmptyListWhenCacheReturnsEmpty() {
            when(companyIdToOVCache.getValue("companyId")).thenReturn(Optional.empty());
            OptionalValidationServiceCacheImpl service = new OptionalValidationServiceCacheImpl(companyIdToOVCache);
            List<OptionalValidation> result = service.getOptionalValidations("companyId");
            Assertions.assertTrue(result.isEmpty());
        }

        @Test
        public void getOptionalValidations_returnsValidationsFromCache() {
            List<OptionalValidation> validations = List.of(new OptionalValidation(), new OptionalValidation());
            when(companyIdToOVCache.getValue("companyId")).thenReturn(Optional.of(validations));
            OptionalValidationServiceCacheImpl service = new OptionalValidationServiceCacheImpl(companyIdToOVCache);
            List<OptionalValidation> result = service.getOptionalValidations("companyId");
            Assertions.assertEquals(validations, result);
        }

        @Test
        public void listOptionalValidations_returnsEmptySetWhenNoValidationsExist() {
            when(companyIdToOVCache.getValue("carrierId")).thenReturn(Optional.empty());
            OptionalValidationServiceCacheImpl service = new OptionalValidationServiceCacheImpl(companyIdToOVCache);
            Set<String> result = service.listOptionalValidations("carrierId");
            Assertions.assertTrue(result.isEmpty());
        }
    }

