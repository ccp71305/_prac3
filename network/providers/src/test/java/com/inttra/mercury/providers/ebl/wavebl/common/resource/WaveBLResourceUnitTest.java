package com.inttra.mercury.providers.ebl.wavebl.common.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegrationResponse;
import com.inttra.mercury.providers.ebl.wavebl.common.model.IntegratedBusinessUnitDto;
import com.inttra.mercury.providers.ebl.wavebl.common.service.WaveBLService;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("WaveBLResource - Unit Tests")
class WaveBLResourceUnitTest {

    @Mock
    private WaveBLService waveBLService;

    @Mock
    private SecurityContext securityContext;

    private WaveBLResource waveBLResource;

    private InttraPrincipal inttraPrincipal;
    private IntegrationResponse integrationResponse;

    @BeforeEach
    void setUp() {
        waveBLResource = new WaveBLResource(waveBLService);
        
        // Setup InttraPrincipal
        inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setId("12345");
        inttraPrincipal.setCompanyId(100);
        
        // Setup IntegrationResponse
        IntegratedBusinessUnitDto registration = IntegratedBusinessUnitDto.builder()
                .businessUnitId("BU123")
                .thirdPartyId("TP123")
                .requestToken("TOKEN123")
                .organizationDomain("test.com")
                .build();
        
        integrationResponse = IntegrationResponse.builder()
                .registration(registration)
                .errorCode(0)
                .build();
        
        // Setup SecurityContext mock
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
    }

    // Constructor Tests

    @Test
    @DisplayName("constructor - initializes with WaveBLService")
    void constructor_initializesWithWaveBLService() {
        // When
        WaveBLResource resource = new WaveBLResource(waveBLService);

        // Then
        assertNotNull(resource);
    }

    // postWaveBLResponse Tests

    @Test
    @DisplayName("postWaveBLResponse - with valid integration response - should process successfully")
    void postWaveBLResponse_withValidIntegrationResponse_shouldProcessSuccessfully() {
        // Given
        doNothing().when(waveBLService).processWaveBLResponse(inttraPrincipal, integrationResponse);

        // When & Then
        assertDoesNotThrow(() -> 
            waveBLResource.postWaveBLResponse(securityContext, integrationResponse)
        );

        // Verify
        verify(securityContext, times(1)).getUserPrincipal();
        verify(waveBLService, times(1)).processWaveBLResponse(inttraPrincipal, integrationResponse);
    }

    @Test
    @DisplayName("postWaveBLResponse - with success error code - should process")
    void postWaveBLResponse_withSuccessErrorCode_shouldProcess() {
        // Given
        IntegrationResponse successResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("BU456")
                        .thirdPartyId("TP456")
                        .requestToken("TOKEN456")
                        .organizationDomain("another.com")
                        .build())
                .errorCode(0)
                .errorMessage(null)
                .build();
        
        doNothing().when(waveBLService).processWaveBLResponse(inttraPrincipal, successResponse);

        // When & Then
        assertDoesNotThrow(() -> 
            waveBLResource.postWaveBLResponse(securityContext, successResponse)
        );

        // Verify
        verify(waveBLService, times(1)).processWaveBLResponse(inttraPrincipal, successResponse);
    }

    @Test
    @DisplayName("postWaveBLResponse - with error code - should still process")
    void postWaveBLResponse_withErrorCode_shouldStillProcess() {
        // Given
        IntegrationResponse errorResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("BU789")
                        .thirdPartyId("TP789")
                        .requestToken("TOKEN789")
                        .organizationDomain("error.com")
                        .build())
                .errorCode(500)
                .errorMessage("Internal Server Error")
                .build();
        
        doNothing().when(waveBLService).processWaveBLResponse(inttraPrincipal, errorResponse);

        // When & Then
        assertDoesNotThrow(() -> 
            waveBLResource.postWaveBLResponse(securityContext, errorResponse)
        );

        // Verify
        verify(waveBLService, times(1)).processWaveBLResponse(inttraPrincipal, errorResponse);
    }

    @Test
    @DisplayName("postWaveBLResponse - with error message - should process")
    void postWaveBLResponse_withErrorMessage_shouldProcess() {
        // Given
        IntegrationResponse responseWithMessage = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("BU999")
                        .thirdPartyId("TP999")
                        .requestToken("TOKEN999")
                        .organizationDomain("message.com")
                        .build())
                .errorCode(400)
                .errorMessage("Validation failed")
                .build();
        
        doNothing().when(waveBLService).processWaveBLResponse(inttraPrincipal, responseWithMessage);

        // When & Then
        assertDoesNotThrow(() -> 
            waveBLResource.postWaveBLResponse(securityContext, responseWithMessage)
        );

        // Verify
        verify(waveBLService, times(1)).processWaveBLResponse(inttraPrincipal, responseWithMessage);
    }

    @Test
    @DisplayName("postWaveBLResponse - extracts InttraPrincipal from SecurityContext correctly")
    void postWaveBLResponse_extractsInttraPrincipalFromSecurityContextCorrectly() {
        // Given
        InttraPrincipal customPrincipal = new InttraPrincipal();
        customPrincipal.setId("99999");
        customPrincipal.setCompanyId(888);
        
        SecurityContext customSecurityContext = mock(SecurityContext.class);
        when(customSecurityContext.getUserPrincipal()).thenReturn(customPrincipal);
        
        doNothing().when(waveBLService).processWaveBLResponse(customPrincipal, integrationResponse);

        // When
        waveBLResource.postWaveBLResponse(customSecurityContext, integrationResponse);

        // Then
        verify(customSecurityContext, times(1)).getUserPrincipal();
        verify(waveBLService, times(1)).processWaveBLResponse(customPrincipal, integrationResponse);
    }

    @Test
    @DisplayName("postWaveBLResponse - with minimal valid response - should process")
    void postWaveBLResponse_withMinimalValidResponse_shouldProcess() {
        // Given
        IntegrationResponse minimalResponse = IntegrationResponse.builder()
                .registration(IntegratedBusinessUnitDto.builder()
                        .businessUnitId("MIN123")
                        .build())
                .errorCode(0)
                .build();
        
        doNothing().when(waveBLService).processWaveBLResponse(inttraPrincipal, minimalResponse);

        // When & Then
        assertDoesNotThrow(() -> 
            waveBLResource.postWaveBLResponse(securityContext, minimalResponse)
        );

        // Verify
        verify(waveBLService, times(1)).processWaveBLResponse(inttraPrincipal, minimalResponse);
    }

    @Test
    @DisplayName("postWaveBLResponse - with complex registration data - should process")
    void postWaveBLResponse_withComplexRegistrationData_shouldProcess() {
        // Given
        IntegratedBusinessUnitDto complexRegistration = IntegratedBusinessUnitDto.builder()
                .businessUnitId("COMPLEX123")
                .thirdPartyId("TPCOMPLEX")
                .requestToken("TOKENCOMPLEX")
                .organizationDomain("complex.com")
                .build();
        
        IntegrationResponse complexResponse = IntegrationResponse.builder()
                .registration(complexRegistration)
                .errorCode(0)
                .errorMessage(null)
                .build();
        
        doNothing().when(waveBLService).processWaveBLResponse(inttraPrincipal, complexResponse);

        // When & Then
        assertDoesNotThrow(() -> 
            waveBLResource.postWaveBLResponse(securityContext, complexResponse)
        );

        // Verify
        verify(waveBLService, times(1)).processWaveBLResponse(inttraPrincipal, complexResponse);
    }

    // getWaveBLConfiguration Tests

    @Test
    @DisplayName("getWaveBLConfiguration - with valid customer ID - should return configuration")
    void getWaveBLConfiguration_withValidCustomerId_shouldReturnConfiguration() {
        // Given
        int customerNetworkParticipantId = 100;
        Map<String, Object> expectedConfiguration = new HashMap<>();
        expectedConfiguration.put("integrationType", "DIRECT");
        expectedConfiguration.put("status", "ACTIVE");
        
        when(waveBLService.getWaveBLConfigurationsByCustomer(customerNetworkParticipantId))
                .thenReturn(expectedConfiguration);

        // When
        Map<String, Object> result = waveBLResource.getWaveBLConfiguration(customerNetworkParticipantId);

        // Then
        assertNotNull(result);
        assertEquals(expectedConfiguration, result);
        assertEquals("DIRECT", result.get("integrationType"));
        assertEquals("ACTIVE", result.get("status"));
        
        // Verify
        verify(waveBLService, times(1)).getWaveBLConfigurationsByCustomer(customerNetworkParticipantId);
    }

    @Test
    @DisplayName("getWaveBLConfiguration - with different customer ID - should return correct configuration")
    void getWaveBLConfiguration_withDifferentCustomerId_shouldReturnCorrectConfiguration() {
        // Given
        int customerNetworkParticipantId = 200;
        Map<String, Object> expectedConfiguration = new HashMap<>();
        expectedConfiguration.put("integrationType", "INDIRECT");
        
        when(waveBLService.getWaveBLConfigurationsByCustomer(customerNetworkParticipantId))
                .thenReturn(expectedConfiguration);

        // When
        Map<String, Object> result = waveBLResource.getWaveBLConfiguration(customerNetworkParticipantId);

        // Then
        assertNotNull(result);
        assertEquals(expectedConfiguration, result);
        assertEquals("INDIRECT", result.get("integrationType"));
        
        // Verify
        verify(waveBLService, times(1)).getWaveBLConfigurationsByCustomer(customerNetworkParticipantId);
    }

    @Test
    @DisplayName("getWaveBLConfiguration - with empty configuration - should return empty map")
    void getWaveBLConfiguration_withEmptyConfiguration_shouldReturnEmptyMap() {
        // Given
        int customerNetworkParticipantId = 300;
        Map<String, Object> emptyConfiguration = new HashMap<>();
        
        when(waveBLService.getWaveBLConfigurationsByCustomer(customerNetworkParticipantId))
                .thenReturn(emptyConfiguration);

        // When
        Map<String, Object> result = waveBLResource.getWaveBLConfiguration(customerNetworkParticipantId);

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
        
        // Verify
        verify(waveBLService, times(1)).getWaveBLConfigurationsByCustomer(customerNetworkParticipantId);
    }

    @Test
    @DisplayName("getWaveBLConfiguration - with positive customer ID 1 - should return configuration")
    void getWaveBLConfiguration_withPositiveCustomerId1_shouldReturnConfiguration() {
        // Given
        int customerNetworkParticipantId = 1;
        Map<String, Object> configuration = new HashMap<>();
        configuration.put("integrationType", "API");
        
        when(waveBLService.getWaveBLConfigurationsByCustomer(customerNetworkParticipantId))
                .thenReturn(configuration);

        // When
        Map<String, Object> result = waveBLResource.getWaveBLConfiguration(customerNetworkParticipantId);

        // Then
        assertNotNull(result);
        assertSame(configuration, result);
        
        // Verify
        verify(waveBLService, times(1)).getWaveBLConfigurationsByCustomer(customerNetworkParticipantId);
    }

    @Test
    @DisplayName("getWaveBLConfiguration - with large customer ID - should return configuration")
    void getWaveBLConfiguration_withLargeCustomerId_shouldReturnConfiguration() {
        // Given
        int customerNetworkParticipantId = Integer.MAX_VALUE;
        Map<String, Object> configuration = new HashMap<>();
        configuration.put("integrationType", "LEGACY");
        configuration.put("maxConnections", 100);
        
        when(waveBLService.getWaveBLConfigurationsByCustomer(customerNetworkParticipantId))
                .thenReturn(configuration);

        // When
        Map<String, Object> result = waveBLResource.getWaveBLConfiguration(customerNetworkParticipantId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("LEGACY", result.get("integrationType"));
        assertEquals(100, result.get("maxConnections"));
        
        // Verify
        verify(waveBLService, times(1)).getWaveBLConfigurationsByCustomer(customerNetworkParticipantId);
    }

    @Test
    @DisplayName("getWaveBLConfiguration - with complex configuration - should return all fields")
    void getWaveBLConfiguration_withComplexConfiguration_shouldReturnAllFields() {
        // Given
        int customerNetworkParticipantId = 500;
        Map<String, Object> complexConfiguration = new HashMap<>();
        complexConfiguration.put("integrationType", "HYBRID");
        complexConfiguration.put("status", "PENDING");
        complexConfiguration.put("timeout", 30000);
        complexConfiguration.put("retryEnabled", true);
        complexConfiguration.put("version", "2.0");
        
        when(waveBLService.getWaveBLConfigurationsByCustomer(customerNetworkParticipantId))
                .thenReturn(complexConfiguration);

        // When
        Map<String, Object> result = waveBLResource.getWaveBLConfiguration(customerNetworkParticipantId);

        // Then
        assertNotNull(result);
        assertEquals(5, result.size());
        assertEquals("HYBRID", result.get("integrationType"));
        assertEquals("PENDING", result.get("status"));
        assertEquals(30000, result.get("timeout"));
        assertEquals(true, result.get("retryEnabled"));
        assertEquals("2.0", result.get("version"));
        
        // Verify
        verify(waveBLService, times(1)).getWaveBLConfigurationsByCustomer(customerNetworkParticipantId);
    }

    @Test
    @DisplayName("getWaveBLConfiguration - service method called with correct parameter")
    void getWaveBLConfiguration_serviceMethodCalledWithCorrectParameter() {
        // Given
        int customerNetworkParticipantId = 777;
        Map<String, Object> configuration = new HashMap<>();
        
        when(waveBLService.getWaveBLConfigurationsByCustomer(customerNetworkParticipantId))
                .thenReturn(configuration);

        // When
        waveBLResource.getWaveBLConfiguration(customerNetworkParticipantId);

        // Then - verify exact parameter
        verify(waveBLService, times(1)).getWaveBLConfigurationsByCustomer(777);
    }

    // Integration Tests - Method Interaction

    @Test
    @DisplayName("postWaveBLResponse - complete flow with all components")
    void postWaveBLResponse_completeFlowWithAllComponents() {
        // Given
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("11111");
        principal.setCompanyId(22222);
        
        SecurityContext context = mock(SecurityContext.class);
        when(context.getUserPrincipal()).thenReturn(principal);
        
        IntegratedBusinessUnitDto registration = IntegratedBusinessUnitDto.builder()
                .businessUnitId("FLOW123")
                .thirdPartyId("TPFLOW")
                .requestToken("TOKENFLOW")
                .organizationDomain("flow.com")
                .build();
        
        IntegrationResponse response = IntegrationResponse.builder()
                .registration(registration)
                .errorCode(0)
                .errorMessage(null)
                .build();
        
        doNothing().when(waveBLService).processWaveBLResponse(principal, response);

        // When
        waveBLResource.postWaveBLResponse(context, response);

        // Then
        verify(context, times(1)).getUserPrincipal();
        verify(waveBLService, times(1)).processWaveBLResponse(principal, response);
    }

    @Test
    @DisplayName("constructor and methods - verify service is properly injected and used")
    void constructorAndMethods_verifyServiceIsProperlyInjectedAndUsed() {
        // Given
        WaveBLService service = mock(WaveBLService.class);
        WaveBLResource resource = new WaveBLResource(service);
        
        int customerId = 999;
        Map<String, Object> config = new HashMap<>();
        config.put("test", "value");
        
        when(service.getWaveBLConfigurationsByCustomer(customerId)).thenReturn(config);

        // When
        Map<String, Object> result = resource.getWaveBLConfiguration(customerId);

        // Then
        assertNotNull(result);
        assertEquals("value", result.get("test"));
        verify(service, times(1)).getWaveBLConfigurationsByCustomer(customerId);
    }
}
