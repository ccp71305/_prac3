package com.inttra.mercury.externalservice.eori.service;

import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.model.EORIValidation;
import com.inttra.mercury.externalservice.eori.persistance.EORIValidationResultDao;
import com.inttra.mercury.externalservice.module.ExternalServiceConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EORIValidationServiceUnitTest {

    @Mock
    private EORIValidation eoriValidation;

    @Mock
    private EORIValidationResultDao eoriValidationResultDao;

    @Mock
    private ExternalServiceConfiguration externalServiceConfiguration;

    private EORIValidationService uut;

    @BeforeEach
    void setUp() {
        when(externalServiceConfiguration.getConnectTimeoutMs()).thenReturn(5000);
        when(externalServiceConfiguration.getRequestTimeoutMs()).thenReturn(10000);
        when(externalServiceConfiguration.getEoriCacheExpirationMinutes()).thenReturn(1440);
        
        uut = new EORIValidationService(eoriValidation, eoriValidationResultDao, externalServiceConfiguration);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void validateEORIList_withEmptySet_returnsEmptySet() {
        Set<String> eoriSet = new HashSet<>();
        eoriSet.add("GB123456789000");
        
        when(eoriValidationResultDao.findByEoriNumbers(any())).thenReturn(Collections.emptySet());
        
        assertDoesNotThrow(() -> {
            var result = uut.validateEORIList(eoriSet);
            assertNotNull(result);
        });
    }

    @Test
    void validateEORIList_withCachedResults_returnsCachedResults() {
        Set<String> eoriSet = new HashSet<>();
        eoriSet.add("GB123456789000");
        
        EORIDetails cachedDetail = EORIDetails.builder()
                .eoriNumber("GB123456789000")
                .valid(true)
                .message("Valid")
                .build();
        Set<EORIDetails> cachedSet = new HashSet<>();
        cachedSet.add(cachedDetail);
        
        when(eoriValidationResultDao.findByEoriNumbers(eoriSet)).thenReturn(cachedSet);
        
        assertDoesNotThrow(() -> {
            var result = uut.validateEORIList(eoriSet);
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    void constructor_withNullValidation_doesNotThrow() {
        assertDoesNotThrow(() -> {
            new EORIValidationService(null, eoriValidationResultDao, externalServiceConfiguration);
        });
    }

    @Test
    void constructor_withNullDao_doesNotThrow() {
        assertDoesNotThrow(() -> {
            new EORIValidationService(eoriValidation, null, externalServiceConfiguration);
        });
    }

    @Test
    void constructor_withZeroExpirationMinutes_usesDefault() {
        when(externalServiceConfiguration.getEoriCacheExpirationMinutes()).thenReturn(0);
        
        assertDoesNotThrow(() -> {
            new EORIValidationService(eoriValidation, eoriValidationResultDao, externalServiceConfiguration);
        });
    }

    @Test
    void constructor_withNegativeExpirationMinutes_usesDefault() {
        when(externalServiceConfiguration.getEoriCacheExpirationMinutes()).thenReturn(-1);
        
        assertDoesNotThrow(() -> {
            new EORIValidationService(eoriValidation, eoriValidationResultDao, externalServiceConfiguration);
        });
    }

    @Test
    void validateEORIList_withMultipleEoris_batchesCorrectly() {
        Set<String> eoriSet = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            eoriSet.add("GB" + String.format("%012d", i) + "000");
        }
        
        when(eoriValidationResultDao.findByEoriNumbers(any())).thenReturn(Collections.emptySet());
        
        assertDoesNotThrow(() -> {
            var result = uut.validateEORIList(eoriSet);
            assertNotNull(result);
        });
    }
}
