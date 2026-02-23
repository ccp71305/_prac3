package com.inttra.mercury.booking.outbound.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.*;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnService;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;
import org.testng.Assert;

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
    @DisplayName("isValuePackActive - when first participantAddOn is null - should return false and ignore later entries")
    void isValuePackActive_whenFirstParticipantAddOnIsNull_shouldReturnFalse() {
        String bookerId = "12345";
        String addOnType = "VALUE_PACK";

        ParticipantAddOn secondAddOn = ParticipantAddOn.builder()
                .id(2)
                .effectiveStatus(true)
                .build();

        List<ParticipantAddOn> addOns = new ArrayList<>();
        addOns.add(null);
        addOns.add(secondAddOn);

        when(participantAddOnService.getParticipantAddOn(12345, addOnType)).thenReturn(addOns);

        boolean result = serviceHelper.isValuePackActive(bookerId, addOnType);

        assertFalse(result);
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


    @Test
    public void testIsVpActive_ReturnsFalse_WhenNoBookerPartyPresent() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty carrier = Mockito.mock(TransactionParty.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Carrier", Collections.singletonList(carrier)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        Assert.assertFalse(vpActive);
        verify(participantAddOnService, times(0)).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    public void testIsVpActive_ReturnsFalse_WhenInttraCompanyIdIsNull() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("12345");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);


        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, null);

        Assert.assertFalse(vpActive);
        verify(participantAddOnService, times(0)).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    public void testIsVpActive_ReturnsFalse_WhenBookerIdIsNull() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn(null);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);


        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        Assert.assertFalse(vpActive);
        verify(participantAddOnService, times(0)).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    public void testIsVpActive_ReturnsFalse_WhenBookerIdDoesNotMatchCompanyId() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("12345");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 67890);

        Assert.assertFalse(vpActive);
        verify(participantAddOnService, times(0)).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    public void testIsVpActive_ReturnsTrue_WhenBookerMatchesCompanyIdAndAddonEffective() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("12345");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        ParticipantAddOn participantAddOn = new ParticipantAddOn();
        participantAddOn.setEffectiveStatus(true);
        when(participantAddOnService.getParticipantAddOn(eq(12345), eq("IONVB")))
                .thenReturn(Collections.singletonList(participantAddOn));

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        Assert.assertTrue(vpActive);
        verify(participantAddOnService, times(1)).getParticipantAddOn(eq(12345), eq("IONVB"));
    }

    @Test
    public void testIsVpActive_ReturnsFalse_WhenBookerMatchesCompanyIdButAddonNotEffective() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("12345");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        ParticipantAddOn participantAddOn = new ParticipantAddOn();
        participantAddOn.setEffectiveStatus(false);
        when(participantAddOnService.getParticipantAddOn(eq(12345), eq("IONVB")))
                .thenReturn(Collections.singletonList(participantAddOn));

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        Assert.assertFalse(vpActive);
        verify(participantAddOnService, times(1)).getParticipantAddOn(eq(12345), eq("IONVB"));
    }

    @Test
    @DisplayName("isVpActive - when bookerParties list is empty - should return false")
    public void testIsVpActive_ReturnsFalse_WhenBookerPartiesListIsEmpty() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.emptyList()));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        assertFalse(vpActive);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    @DisplayName("isVpActive - when first booker in list is null - should return false")
    public void testIsVpActive_ReturnsFalse_WhenFirstBookerIsNull() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        List<TransactionParty> bookerList = new ArrayList<>();
        bookerList.add(null);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", bookerList));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        assertFalse(vpActive);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    @DisplayName("isVpActive - when booker partyId is empty string - should return false")
    public void testIsVpActive_ReturnsFalse_WhenBookerPartyIdIsEmpty() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        assertFalse(vpActive);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    @DisplayName("isVpActive - when booker partyId is blank (spaces) - should return false")
    public void testIsVpActive_ReturnsFalse_WhenBookerPartyIdIsBlank() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("   ");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        assertFalse(vpActive);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    @DisplayName("isVpActive - when booker partyId is non-numeric - should return false")
    public void testIsVpActive_ReturnsFalse_WhenBookerPartyIdIsNonNumeric() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("abc123");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        assertFalse(vpActive);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    @DisplayName("isVpActive - when booker partyId contains special characters - should return false")
    public void testIsVpActive_ReturnsFalse_WhenBookerPartyIdHasSpecialChars() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("12-345");
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        assertFalse(vpActive);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    @Test
    @DisplayName("isVpActive - when partyMap is null - should return false")
    public void testIsVpActive_ReturnsFalse_WhenPartyMapIsNull() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(null);
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        boolean vpActive = serviceHelper.isVpActive(enrichedAttributes, 12345);

        assertFalse(vpActive);
        verify(participantAddOnService, never()).getParticipantAddOn(anyInt(), anyString());
    }

    // ==================== Test Cases for getMultiversionPartyByPartyRole ====================

    @Test
    @DisplayName("getMultiversionPartyByPartyRole - when partyMap is null - should return null")
    public void testGetMultiversionPartyByPartyRole_ReturnsNull_WhenPartyMapIsNull() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(null);
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        List<TransactionParty> result = ServiceHelper.getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Booker);

        Assert.assertNull(result);
    }

    @Test
    @DisplayName("getMultiversionPartyByPartyRole - when partyMap does not contain role - should return null")
    public void testGetMultiversionPartyByPartyRole_ReturnsNull_WhenRoleNotInMap() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        TransactionParty carrier = Mockito.mock(TransactionParty.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Carrier", Collections.singletonList(carrier)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        List<TransactionParty> result = ServiceHelper.getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Booker);

        Assert.assertNull(result);
    }

    @Test
    @DisplayName("getMultiversionPartyByPartyRole - when partyMap contains role with empty list - should return empty list")
    public void testGetMultiversionPartyByPartyRole_ReturnsEmptyList_WhenListIsEmpty() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.emptyList()));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        List<TransactionParty> result = ServiceHelper.getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Booker);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getMultiversionPartyByPartyRole - when partyMap contains role with single party - should return list with one party")
    public void testGetMultiversionPartyByPartyRole_ReturnsSingleParty_WhenOnePartyExists() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("12345");
        when(booker.getPartyName()).thenReturn("Test Booker");
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", Collections.singletonList(booker)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        List<TransactionParty> result = ServiceHelper.getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Booker);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals("12345", result.get(0).getPartyId());
        Assert.assertEquals("Test Booker", result.get(0).getPartyName());
    }

    @Test
    @DisplayName("getMultiversionPartyByPartyRole - when partyMap contains role with multiple parties - should return all parties")
    public void testGetMultiversionPartyByPartyRole_ReturnsMultipleParties_WhenMultiplePartiesExist() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);

        TransactionParty booker1 = Mockito.mock(TransactionParty.class);
        when(booker1.getPartyId()).thenReturn("12345");
        TransactionParty booker2 = Mockito.mock(TransactionParty.class);
        when(booker2.getPartyId()).thenReturn("67890");

        List<TransactionParty> bookerList = new ArrayList<>();
        bookerList.add(booker1);
        bookerList.add(booker2);

        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", bookerList));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        List<TransactionParty> result = ServiceHelper.getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Booker);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertEquals("12345", result.get(0).getPartyId());
        Assert.assertEquals("67890", result.get(1).getPartyId());
    }

    @Test
    @DisplayName("getMultiversionPartyByPartyRole - with different PartyRole (Carrier) - should return carrier parties")
    public void testGetMultiversionPartyByPartyRole_ReturnsCarrier_WhenCarrierRoleRequested() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        TransactionParty carrier = Mockito.mock(TransactionParty.class);
        when(carrier.getPartyId()).thenReturn("99999");
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Carrier", Collections.singletonList(carrier)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        List<TransactionParty> result = ServiceHelper.getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Carrier);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals("99999", result.get(0).getPartyId());
    }

    @Test
    @DisplayName("getMultiversionPartyByPartyRole - with different PartyRole (Shipper) - should return shipper parties")
    public void testGetMultiversionPartyByPartyRole_ReturnsShipper_WhenShipperRoleRequested() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);
        TransactionParty shipper = Mockito.mock(TransactionParty.class);
        when(shipper.getPartyId()).thenReturn("11111");
        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Shipper", Collections.singletonList(shipper)));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        List<TransactionParty> result = ServiceHelper.getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Shipper);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals("11111", result.get(0).getPartyId());
    }

    @Test
    @DisplayName("getMultiversionPartyByPartyRole - when partyMap has multiple roles - should return only requested role")
    public void testGetMultiversionPartyByPartyRole_ReturnsOnlyRequestedRole_WhenMultipleRolesExist() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);

        TransactionParty booker = Mockito.mock(TransactionParty.class);
        when(booker.getPartyId()).thenReturn("12345");
        TransactionParty carrier = Mockito.mock(TransactionParty.class);
        when(carrier.getPartyId()).thenReturn("99999");
        TransactionParty shipper = Mockito.mock(TransactionParty.class);
        when(shipper.getPartyId()).thenReturn("11111");

        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("Booker", Collections.singletonList(booker));
        partyMap.put("Carrier", Collections.singletonList(carrier));
        partyMap.put("Shipper", Collections.singletonList(shipper));

        when(multiVersionAttributes.getPartyMap()).thenReturn(partyMap);
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        List<TransactionParty> result = ServiceHelper.getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Booker);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals("12345", result.get(0).getPartyId());
    }

    @Test
    @DisplayName("getMultiversionPartyByPartyRole - when party in list is null - should return list with null element")
    public void testGetMultiversionPartyByPartyRole_ReturnsListWithNull_WhenPartyIsNull() {
        EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
        MultiVersionAttributes multiVersionAttributes = Mockito.mock(MultiVersionAttributes.class);

        List<TransactionParty> bookerList = new ArrayList<>();
        bookerList.add(null);

        when(multiVersionAttributes.getPartyMap()).thenReturn(Map.of("Booker", bookerList));
        when(enrichedAttributes.getMultiVersionAttributes()).thenReturn(multiVersionAttributes);

        List<TransactionParty> result = ServiceHelper.getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Booker);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertNull(result.get(0));
    }
}
