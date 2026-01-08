package com.inttra.mercury.compliance.resources;

import com.inttra.mercury.compliance.model.Request.NPComplianceRequest;
import com.inttra.mercury.compliance.model.Response.NPComplianceResponse;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;
import com.inttra.mercury.rps.model.RpsStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ComplianceScreeningResourceUnitTest {

    @Mock
    private ComplianceScreeningService complianceScreeningService;

    private ComplianceScreeningResource uut;

    @BeforeEach
    void setUp() {
        uut = new ComplianceScreeningResource(complianceScreeningService);
    }

    @Test
    void constructor_initializesService() {
        assertNotNull(uut);
    }

    @Test
    void doCompliance_validRequest_returnsResponse() {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .build();

        NPComplianceResponse expectedResponse = NPComplianceResponse.builder()
                .inttraCompanyId("12345")
                .rpsStatus(RpsStatus.PASS)
                .build();

        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class)))
                .thenReturn(expectedResponse);

        // Act
        NPComplianceResponse actualResponse = uut.doCompliance(request);

        // Assert
        assertNotNull(actualResponse);
        assertEquals("12345", actualResponse.getInttraCompanyId());
        assertEquals(RpsStatus.PASS, actualResponse.getRpsStatus());
        verify(complianceScreeningService, times(1)).doCompliance(request);
    }

    @Test
    void doCompliance_withNullRequest_passesToService() {
        // Arrange
        NPComplianceRequest request = null;

        // Act & Assert
        assertDoesNotThrow(() -> uut.doCompliance(request));
        verify(complianceScreeningService, times(1)).doCompliance(request);
    }

    @Test
    void doCompliance_serviceReturnsNull_returnsNull() {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .build();

        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class)))
                .thenReturn(null);

        // Act
        NPComplianceResponse actualResponse = uut.doCompliance(request);

        // Assert
        assertNull(actualResponse);
        verify(complianceScreeningService, times(1)).doCompliance(request);
    }

    @Test
    void doCompliance_serviceThrowsException_propagatesException() {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .build();

        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class)))
                .thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> uut.doCompliance(request));
        verify(complianceScreeningService, times(1)).doCompliance(request);
    }

    @Test
    void doCompliance_withRpsStatusHit_returnsHitStatus() {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("99999")
                .companyName("Blocked Company")
                .build();

        NPComplianceResponse expectedResponse = NPComplianceResponse.builder()
                .inttraCompanyId("99999")
                .rpsStatus(RpsStatus.HOLD)
                .build();

        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class)))
                .thenReturn(expectedResponse);

        // Act
        NPComplianceResponse actualResponse = uut.doCompliance(request);

        // Assert
        assertNotNull(actualResponse);
        assertEquals(RpsStatus.HOLD, actualResponse.getRpsStatus());
        verify(complianceScreeningService, times(1)).doCompliance(request);
    }

    @Test
    void doCompliance_withError_returnsResponseWithError() {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .build();

        NPComplianceResponse expectedResponse = NPComplianceResponse.builder()
                .inttraCompanyId("12345")
                .error("Validation error occurred")
                .build();

        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class)))
                .thenReturn(expectedResponse);

        // Act
        NPComplianceResponse actualResponse = uut.doCompliance(request);

        // Assert
        assertNotNull(actualResponse);
        assertEquals("Validation error occurred", actualResponse.getError());
        verify(complianceScreeningService, times(1)).doCompliance(request);
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "456789", "ABC123", "company-001"})
    void doCompliance_variousCompanyIds_delegatesToService(String companyId) {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId(companyId)
                .companyName("Test Company")
                .build();

        NPComplianceResponse expectedResponse = NPComplianceResponse.builder()
                .inttraCompanyId(companyId)
                .rpsStatus(RpsStatus.PASS)
                .build();

        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class)))
                .thenReturn(expectedResponse);

        // Act
        NPComplianceResponse actualResponse = uut.doCompliance(request);

        // Assert
        assertNotNull(actualResponse);
        assertEquals(companyId, actualResponse.getInttraCompanyId());
        verify(complianceScreeningService, times(1)).doCompliance(request);
    }

    @Test
    void doCompliance_multipleCallsSameRequest_eachCallInvokesService() {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .build();

        NPComplianceResponse expectedResponse = NPComplianceResponse.builder()
                .inttraCompanyId("12345")
                .rpsStatus(RpsStatus.PASS)
                .build();

        when(complianceScreeningService.doCompliance(any(NPComplianceRequest.class)))
                .thenReturn(expectedResponse);

        // Act
        uut.doCompliance(request);
        uut.doCompliance(request);
        uut.doCompliance(request);

        // Assert
        verify(complianceScreeningService, times(3)).doCompliance(request);
    }
}
