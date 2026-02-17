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

}
