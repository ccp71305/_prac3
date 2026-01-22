package com.inttra.mercury.externalservice.eori.resource;

import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.service.EORIValidationService;
import jakarta.ws.rs.BadRequestException;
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
public class EORIServiceResourceUnitTest {

    @Mock
    private EORIValidationService eoriValidationService;

    private EORIServiceResource uut;

    @BeforeEach
    void setUp() {
        uut = new EORIServiceResource(eoriValidationService);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void validateEORIList_withNullSet_throwsBadRequestException() {
        assertThrows(BadRequestException.class, () -> {
            uut.validateEORIList(null);
        });
    }

    @Test
    void validateEORIList_withEmptySet_throwsBadRequestException() {
        Set<String> eoriSet = new HashSet<>();
        assertThrows(BadRequestException.class, () -> {
            uut.validateEORIList(eoriSet);
        });
    }

    @Test
    void validateEORIList_withOversizedSet_throwsBadRequestException() {
        Set<String> eoriSet = new HashSet<>();
        for (int i = 0; i < 96; i++) {
            eoriSet.add("GB" + String.format("%012d", i) + "000");
        }
        assertThrows(BadRequestException.class, () -> {
            uut.validateEORIList(eoriSet);
        });
    }

    @Test
    void validateEORIList_withValidSet_returnsResults() {
        Set<String> eoriSet = new HashSet<>();
        eoriSet.add("GB123456789000");
        
        Set<EORIDetails> expectedResults = new HashSet<>();
        EORIDetails detail = EORIDetails.builder()
                .eoriNumber("GB123456789000")
                .valid(true)
                .message("Valid")
                .build();
        expectedResults.add(detail);
        
        when(eoriValidationService.validateEORIList(eoriSet)).thenReturn(expectedResults);
        
        assertDoesNotThrow(() -> {
            var result = uut.validateEORIList(eoriSet);
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    void validateEORIList_withMaximumAllowedSize_doesNotThrow() {
        Set<String> eoriSet = new HashSet<>();
        for (int i = 0; i < 95; i++) {
            eoriSet.add("GB" + String.format("%012d", i) + "000");
        }
        
        when(eoriValidationService.validateEORIList(any())).thenReturn(Collections.emptySet());
        
        assertDoesNotThrow(() -> {
            var result = uut.validateEORIList(eoriSet);
            assertNotNull(result);
        });
    }

    @Test
    void constructor_withNullService_doesNotThrow() {
        assertDoesNotThrow(() -> {
            new EORIServiceResource(null);
        });
    }

    @Test
    void validateEORIList_withSingleEori_returnsResults() {
        Set<String> eoriSet = new HashSet<>();
        eoriSet.add("GB123456789000");
        
        when(eoriValidationService.validateEORIList(eoriSet)).thenReturn(Collections.emptySet());
        
        assertDoesNotThrow(() -> {
            var result = uut.validateEORIList(eoriSet);
            assertNotNull(result);
        });
    }
}
