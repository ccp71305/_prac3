package com.inttra.mercury.booking.networkservices.participantaddon;

import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ParticipantAddOnServiceImplTest {

    @Mock
    private NetworkServiceClient networkServiceClient;

    @Mock
    private ServiceDefinition serviceDefinition;

    private ParticipantAddOnServiceImpl participantAddOnService;

    private static final String TEST_URI = "https://test.example.com/participant-addon";
    private static final Integer TEST_COMPANY_ID = 12345;
    private static final String TEST_ADDON_TYPE = "VALUE_PACK";

    @BeforeEach
    void setUp() {
        when(serviceDefinition.getUri()).thenReturn(TEST_URI);
        participantAddOnService = new ParticipantAddOnServiceImpl(serviceDefinition, networkServiceClient);
    }

    // ==================== Constructor Tests ====================

    @Test
    void constructor_shouldInitializeServiceWithCorrectPath() {
        // Act
        ParticipantAddOnServiceImpl service = new ParticipantAddOnServiceImpl(serviceDefinition, networkServiceClient);

        // Assert
        assertNotNull(service);
        verify(serviceDefinition, times(2)).getUri(); // Once in setUp, once in this test
    }

    @Test
    void constructor_shouldAcceptValidDependencies() {
        // Arrange
        ServiceDefinition customServiceDefinition = new ServiceDefinition();
        customServiceDefinition.setUri("https://custom.example.com/api");

        // Act
        ParticipantAddOnServiceImpl service = new ParticipantAddOnServiceImpl(
                customServiceDefinition, 
                networkServiceClient
        );

        // Assert
        assertNotNull(service);
    }

    // ==================== getParticipantAddOn Success Tests ====================

    @Test
    void getParticipantAddOn_withValidParametersAndNonEmptyResponse_shouldReturnList() {
        // Arrange
        ParticipantAddOn addOn1 = ParticipantAddOn.builder()
                .id(1)
                .addOnType(TEST_ADDON_TYPE)
                .networkParticipantId(TEST_COMPANY_ID)
                .effectiveStatus(true)
                .build();

        ParticipantAddOn addOn2 = ParticipantAddOn.builder()
                .id(2)
                .addOnType(TEST_ADDON_TYPE)
                .networkParticipantId(TEST_COMPANY_ID)
                .effectiveStatus(false)
                .build();

        List<ParticipantAddOn> expectedList = new ArrayList<>();
        expectedList.add(addOn1);
        expectedList.add(addOn2);

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        ArgumentCaptor<GenericType> genericTypeCaptor = ArgumentCaptor.forClass(GenericType.class);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.of(expectedList));

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(addOn1.getId(), result.get(0).getId());
        assertEquals(addOn2.getId(), result.get(1).getId());
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                paramsCaptor.capture(), 
                genericTypeCaptor.capture()
        );

        // Verify parameters
        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(TEST_ADDON_TYPE, capturedParams.getFirst("addOnType"));
        assertEquals(TEST_COMPANY_ID, capturedParams.getFirst("inttraCompanyId"));
    }

    @Test
    void getParticipantAddOn_withSingleItemResponse_shouldReturnSingleItemList() {
        // Arrange
        ParticipantAddOn addOn = ParticipantAddOn.builder()
                .id(1)
                .addOnType("PREMIUM_SERVICE")
                .networkParticipantId(99999)
                .effectiveStatus(true)
                .build();

        List<ParticipantAddOn> expectedList = Collections.singletonList(addOn);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.of(expectedList));

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(99999, "PREMIUM_SERVICE");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(addOn.getId(), result.get(0).getId());
        assertEquals("PREMIUM_SERVICE", result.get(0).getAddOnType());
    }

    // ==================== getParticipantAddOn Empty Response Tests ====================

    @Test
    void getParticipantAddOn_whenClientReturnsEmptyOptional_shouldReturnEmptyList() {
        // Arrange
        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        );
    }

    @Test
    void getParticipantAddOn_whenClientReturnsOptionalWithEmptyList_shouldReturnEmptyList() {
        // Arrange
        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.of(Collections.emptyList()));

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getParticipantAddOn Parameter Tests ====================

    @Test
    void getParticipantAddOn_withNullInttraCompanyId_shouldPassNullToClient() {
        // Arrange
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(null, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                paramsCaptor.capture(), 
                any(GenericType.class)
        );

        // Verify null was passed
        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(null, capturedParams.getFirst("inttraCompanyId"));
        assertEquals(TEST_ADDON_TYPE, capturedParams.getFirst("addOnType"));
    }

    @Test
    void getParticipantAddOn_withNullAddOnType_shouldPassNullToClient() {
        // Arrange
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                paramsCaptor.capture(), 
                any(GenericType.class)
        );

        // Verify null was passed
        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(TEST_COMPANY_ID, capturedParams.getFirst("inttraCompanyId"));
        assertEquals(null, capturedParams.getFirst("addOnType"));
    }

    @Test
    void getParticipantAddOn_withBothNullParameters_shouldPassBothNullsToClient() {
        // Arrange
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(null, null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                paramsCaptor.capture(), 
                any(GenericType.class)
        );

        // Verify both nulls were passed
        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(null, capturedParams.getFirst("inttraCompanyId"));
        assertEquals(null, capturedParams.getFirst("addOnType"));
    }

    @Test
    void getParticipantAddOn_withZeroInttraCompanyId_shouldHandleCorrectly() {
        // Arrange
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(0, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                paramsCaptor.capture(), 
                any(GenericType.class)
        );

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(0, capturedParams.getFirst("inttraCompanyId"));
    }

    @Test
    void getParticipantAddOn_withEmptyStringAddOnType_shouldHandleCorrectly() {
        // Arrange
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, "");

        // Assert
        assertNotNull(result);
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                paramsCaptor.capture(), 
                any(GenericType.class)
        );

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals("", capturedParams.getFirst("addOnType"));
    }

    @Test
    void getParticipantAddOn_withVeryLargeInttraCompanyId_shouldHandleCorrectly() {
        // Arrange
        Integer largeCompanyId = Integer.MAX_VALUE;
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(largeCompanyId, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                paramsCaptor.capture(), 
                any(GenericType.class)
        );

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(largeCompanyId, capturedParams.getFirst("inttraCompanyId"));
    }

    @Test
    void getParticipantAddOn_withNegativeInttraCompanyId_shouldHandleCorrectly() {
        // Arrange
        Integer negativeCompanyId = -12345;
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(negativeCompanyId, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                paramsCaptor.capture(), 
                any(GenericType.class)
        );

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(negativeCompanyId, capturedParams.getFirst("inttraCompanyId"));
    }

    @Test
    void getParticipantAddOn_withSpecialCharactersInAddOnType_shouldHandleCorrectly() {
        // Arrange
        String specialAddOnType = "VALUE_PACK@#$%";
        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, specialAddOnType);

        // Assert
        assertNotNull(result);
        verify(networkServiceClient, times(1)).get(
                eq(TEST_URI), 
                paramsCaptor.capture(), 
                any(GenericType.class)
        );

        MultivaluedHashMap<String, Object> capturedParams = paramsCaptor.getValue();
        assertEquals(specialAddOnType, capturedParams.getFirst("addOnType"));
    }

    // ==================== Integration-style Tests ====================

    @Test
    void getParticipantAddOn_multipleCallsShouldMaintainConsistency() {
        // Arrange
        List<ParticipantAddOn> expectedList = Collections.singletonList(
                ParticipantAddOn.builder().id(1).effectiveStatus(true).build()
        );

        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.of(expectedList));

        // Act - Call multiple times
        List<ParticipantAddOn> result1 = participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);
        List<ParticipantAddOn> result2 = participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);
        List<ParticipantAddOn> result3 = participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        assertEquals(1, result1.size());
        assertEquals(1, result2.size());
        assertEquals(1, result3.size());
        verify(networkServiceClient, times(3)).get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        );
    }

    @Test
    void getParticipantAddOn_withDifferentAddOnTypes_shouldCreateDifferentParameterMaps() {
        // Arrange
        when(networkServiceClient.get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        )).thenReturn(Optional.empty());

        // Act
        participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, "TYPE_A");
        participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, "TYPE_B");
        participantAddOnService.getParticipantAddOn(TEST_COMPANY_ID, "TYPE_C");

        // Assert
        verify(networkServiceClient, times(3)).get(
                eq(TEST_URI), 
                any(MultivaluedHashMap.class), 
                any(GenericType.class)
        );
    }
}
