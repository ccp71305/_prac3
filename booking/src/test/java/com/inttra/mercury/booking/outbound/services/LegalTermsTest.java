package com.inttra.mercury.booking.outbound.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnService;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class LegalTermsTest {

    @Mock
    private ParticipantAddOnService participantAddOnService;

    private ServiceHelper serviceHelper;

    @BeforeEach
    void setUp() {
        serviceHelper = new ServiceHelper(null, participantAddOnService);
    }

    @Test
    void isValuePackActive_whenBookerIdIsNull_shouldReturnFalse() {
        // Arrange
        String bookerId = null;
        String addOnType = "VALUE_PACK";

        // Act
        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        // Assert
        assertFalse(result);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    void isValuePackActive_whenBookerIdIsEmpty_shouldReturnFalse() {
        // Arrange
        String bookerId = "";
        String addOnType = "VALUE_PACK";

        // Act
        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        // Assert
        assertFalse(result);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    void isValuePackActive_whenBookerIdIsBlank_shouldReturnFalse() {
        // Arrange
        String bookerId = "   ";
        String addOnType = "VALUE_PACK";

        // Act
        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        // Assert
        assertFalse(result);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    void isValuePackActive_whenParticipantAddOnsIsNull_shouldReturnFalse() {
        // Arrange
        String bookerId = "12345";
        String addOnType = "VALUE_PACK";
        when(participantAddOnService.getParticipantAddOn(12345, addOnType)).thenReturn(null);

        // Act
        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        // Assert
        assertFalse(result);
        verify(participantAddOnService, times(1)).getParticipantAddOn(12345, addOnType);
    }

    @Test
    void isValuePackActive_whenParticipantAddOnsIsEmpty_shouldReturnFalse() {
        // Arrange
        String bookerId = "12345";
        String addOnType = "VALUE_PACK";
        List<ParticipantAddOn> emptyList = Collections.emptyList();
        when(participantAddOnService.getParticipantAddOn(12345, addOnType)).thenReturn(emptyList);

        // Act
        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        // Assert
        assertFalse(result);
        verify(participantAddOnService, times(1)).getParticipantAddOn(12345, addOnType);
    }

    @Test
    @DisplayName("isValuePackActive - when participantAddOn has effectiveStatus true - should return true")
    void isValuePackActive_whenEffectiveStatusIsTrue_shouldReturnTrue() {
        // Arrange
        String bookerId = "12345";
        String addOnType = "VALUE_PACK";
        
        ParticipantAddOn participantAddOn = ParticipantAddOn.builder()
                .id(1)
                .addOnType(addOnType)
                .networkParticipantId(12345)
                .effectiveStatus(true)
                .build();
        
        List<ParticipantAddOn> addOns = new ArrayList<>();
        addOns.add(participantAddOn);
        
        when(participantAddOnService.getParticipantAddOn(12345, addOnType)).thenReturn(addOns);

        // Act
        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        // Assert
        assertTrue(result);
        verify(participantAddOnService, times(1)).getParticipantAddOn(12345, addOnType);
    }

    @Test
    @DisplayName("isValuePackActive - when participantAddOn has effectiveStatus false - should return false")
    void isValuePackActive_whenEffectiveStatusIsFalse_shouldReturnFalse() {
        // Arrange
        String bookerId = "12345";
        String addOnType = "VALUE_PACK";
        
        ParticipantAddOn participantAddOn = ParticipantAddOn.builder()
                .id(1)
                .addOnType(addOnType)
                .networkParticipantId(12345)
                .effectiveStatus(false)
                .build();
        
        List<ParticipantAddOn> addOns = new ArrayList<>();
        addOns.add(participantAddOn);
        
        when(participantAddOnService.getParticipantAddOn(12345, addOnType)).thenReturn(addOns);

        // Act
        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        // Assert
        assertFalse(result);
        verify(participantAddOnService, times(1)).getParticipantAddOn(12345, addOnType);
    }

    @Test
    @DisplayName("isValuePackActive - when list has multiple addOns - should use first element")
    void isValuePackActive_whenListHasMultipleAddOns_shouldUseFirstElement() {
        // Arrange
        String bookerId = "12345";
        String addOnType = "VALUE_PACK";
        
        ParticipantAddOn firstAddOn = ParticipantAddOn.builder()
                .id(1)
                .effectiveStatus(true)
                .build();
        
        ParticipantAddOn secondAddOn = ParticipantAddOn.builder()
                .id(2)
                .effectiveStatus(false)
                .build();
        
        List<ParticipantAddOn> addOns = new ArrayList<>();
        addOns.add(firstAddOn);
        addOns.add(secondAddOn);
        
        when(participantAddOnService.getParticipantAddOn(12345, addOnType)).thenReturn(addOns);

        // Act
        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        // Assert
        assertTrue(result); // Should return true based on first element
        verify(participantAddOnService, times(1)).getParticipantAddOn(12345, addOnType);
    }

    @Test
    @DisplayName("isValuePackActive - with valid numeric bookerId and addOnType - should parse and call service")
    void isValuePackActive_withValidInputs_shouldParseAndCallService() {
        // Arrange
        String bookerId = "99999";
        String addOnType = "PREMIUM_SERVICE";
        
        ParticipantAddOn participantAddOn = ParticipantAddOn.builder()
                .id(10)
                .addOnType(addOnType)
                .networkParticipantId(99999)
                .effectiveStatus(true)
                .build();
        
        List<ParticipantAddOn> addOns = Collections.singletonList(participantAddOn);
        
        when(participantAddOnService.getParticipantAddOn(99999, addOnType)).thenReturn(addOns);

        // Act
        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        // Assert
        assertTrue(result);
        verify(participantAddOnService, times(1)).getParticipantAddOn(99999, addOnType);
    }

    @Test
    @DisplayName("isValuePackActive - with invalid non-numeric bookerId - should throw NumberFormatException")
    void isValuePackActive_withInvalidBookerId_shouldThrowNumberFormatException() {
        // Arrange
        String bookerId = "invalid123abc";
        String addOnType = "VALUE_PACK";

        // Act & Assert
        try {
            serviceHelper.isValuePackActive(bookerId, addOnType);
            // If we reach here, the test should fail as exception was expected
            assertFalse(true, "Expected NumberFormatException to be thrown");
        } catch (NumberFormatException e) {
            // Expected exception
            assertTrue(true);
        }
        
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    // ==================== Test Cases for isSendLegalTerms ====================

    @Test
    @DisplayName("isSendLegalTerms - when all conditions are true - should return true")
    void isSendLegalTerms_whenAllConditionsTrue_shouldReturnTrue() {
        // Arrange
        String bookerId = "12345";
        Integer inttraCompanyId = 12345;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when vpActive is false - should return false")
    void isSendLegalTerms_whenVpActiveIsFalse_shouldReturnFalse() {
        // Arrange
        String bookerId = "12345";
        Integer inttraCompanyId = 12345;
        boolean vpActive = false;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when bookerId is null - should return false")
    void isSendLegalTerms_whenBookerIdIsNull_shouldReturnFalse() {
        // Arrange
        String bookerId = null;
        Integer inttraCompanyId = 12345;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when bookerId is empty - should return false")
    void isSendLegalTerms_whenBookerIdIsEmpty_shouldReturnFalse() {
        // Arrange
        String bookerId = "";
        Integer inttraCompanyId = 12345;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when bookerId is blank (spaces) - should return false")
    void isSendLegalTerms_whenBookerIdIsBlank_shouldReturnFalse() {
        // Arrange
        String bookerId = "   ";
        Integer inttraCompanyId = 12345;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when bookerId is not numeric - should return false")
    void isSendLegalTerms_whenBookerIdIsNotNumeric_shouldReturnFalse() {
        // Arrange
        String bookerId = "abc123";
        Integer inttraCompanyId = 12345;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when bookerId contains alphanumeric - should return false")
    void isSendLegalTerms_whenBookerIdIsAlphanumeric_shouldReturnFalse() {
        // Arrange
        String bookerId = "123abc456";
        Integer inttraCompanyId = 12345;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when inttraCompanyId does not match bookerId - should return false")
    void isSendLegalTerms_whenInttraCompanyIdDoesNotMatch_shouldReturnFalse() {
        // Arrange
        String bookerId = "12345";
        Integer inttraCompanyId = 67890;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when inttraCompanyId is null - should return false")
    void isSendLegalTerms_whenInttraCompanyIdIsNull_shouldReturnFalse() {
        // Arrange
        String bookerId = "12345";
        Integer inttraCompanyId = null;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when vpActive false and bookerId null - should return false")
    void isSendLegalTerms_whenVpActiveFalseAndBookerIdNull_shouldReturnFalse() {
        // Arrange
        String bookerId = null;
        Integer inttraCompanyId = 12345;
        boolean vpActive = false;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when vpActive false and inttraCompanyId matches - should return false")
    void isSendLegalTerms_whenVpActiveFalseAndIdsMatch_shouldReturnFalse() {
        // Arrange
        String bookerId = "12345";
        Integer inttraCompanyId = 12345;
        boolean vpActive = false;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - with large numeric bookerId - should handle correctly")
    void isSendLegalTerms_withLargeNumericBookerId_shouldHandleCorrectly() {
        // Arrange
        String bookerId = "999999999";
        Integer inttraCompanyId = 999999999;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when bookerId has leading zeros - should match inttraCompanyId")
    void isSendLegalTerms_whenBookerIdHasLeadingZeros_shouldMatchInttraCompanyId() {
        // Arrange
        String bookerId = "00123";
        Integer inttraCompanyId = 123;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("isSendLegalTerms - when all conditions true except inttraCompanyId mismatch - should return false")
    void isSendLegalTerms_whenOnlyInttraCompanyIdMismatch_shouldReturnFalse() {
        // Arrange
        String bookerId = "12345";
        Integer inttraCompanyId = 54321;
        boolean vpActive = true;

        // Act
        boolean result = serviceHelper.isSendLegalTerms(bookerId, inttraCompanyId, vpActive);

        // Assert
        assertFalse(result);
    }
}
