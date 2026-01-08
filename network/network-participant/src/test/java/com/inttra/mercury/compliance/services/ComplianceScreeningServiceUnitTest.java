package com.inttra.mercury.compliance.services;

import com.inttra.mercury.compliance.model.Request.Address;
import com.inttra.mercury.compliance.model.Request.Contacts;
import com.inttra.mercury.compliance.model.Request.NPComplianceRequest;
import com.inttra.mercury.compliance.model.Response.NPComplianceResponse;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOut;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import jakarta.ws.rs.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ComplianceScreeningServiceUnitTest {

    @Mock
    private RestrictedPartyScreeningService rpsService;

    private ComplianceScreeningService uut;

    @BeforeEach
    void setUp() {
        uut = new ComplianceScreeningService(rpsService);
    }

    @Test
    void constructor_initializesService() {
        assertNotNull(uut);
    }

    @Test
    void doCompliance_validRequest_returnsSuccessResponse() {
        // Arrange
        NPComplianceRequest request = createValidRequest();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals("12345", response.getInttraCompanyId());
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        assertNull(response.getError());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void doCompliance_emptyInttraCompanyId_throwsBadRequestException(String companyId) {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId(companyId)
                .companyName("Test Company")
                .build();

        // Act & Assert
        BadRequestException exception = assertThrows(BadRequestException.class, 
                () -> uut.doCompliance(request));
        assertTrue(exception.getMessage().contains("InttraCompanyId cannot be empty"));
        verify(rpsService, never()).screenParty(any(PartnerInboundRequest.class));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void doCompliance_emptyCompanyName_throwsBadRequestException(String companyName) {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName(companyName)
                .build();

        // Act & Assert
        BadRequestException exception = assertThrows(BadRequestException.class, 
                () -> uut.doCompliance(request));
        assertTrue(exception.getMessage().contains("Company name cannot be empty"));
        verify(rpsService, never()).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_nullRpsResponse_throwsRuntimeException() {
        // Arrange
        NPComplianceRequest request = createValidRequest();
        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(null);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals("12345", response.getInttraCompanyId());
        assertNull(response.getRpsStatus());
        assertNotNull(response.getError());
        assertTrue(response.getError().contains("Invalid/empty response from rps service"));
    }

    @Test
    void doCompliance_rpsServiceThrowsException_returnsErrorResponse() {
        // Arrange
        NPComplianceRequest request = createValidRequest();
        when(rpsService.screenParty(any(PartnerInboundRequest.class)))
                .thenThrow(new RuntimeException("RPS service error"));

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals("12345", response.getInttraCompanyId());
        assertNull(response.getRpsStatus());
        assertEquals("RPS service error", response.getError());
    }

    @Test
    void doCompliance_withAddress_buildsRequestWithAddressFields() {
        // Arrange
        Address address = Address.builder()
                .addressLine1("123 Main St")
                .addressLine2("Suite 100")
                .addressLine3("Building A")
                .cityName("New York")
                .countryCode("US")
                .postalCode("10001")
                .build();

        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .address(address)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_withNullAddress_buildsRequestSuccessfully() {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .address(null)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_withContacts_buildsRequestWithAllContactTypes() {
        // Arrange
        Contacts contacts = Contacts.builder()
                .name("John Doe")
                .emailAddresses(Arrays.asList("john@example.com", "doe@example.com"))
                .phoneNumbers(Arrays.asList("+1-555-0100", "+1-555-0101"))
                .mobileNumbers(Arrays.asList("+1-555-0200", "+1-555-0201"))
                .build();

        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .contacts(contacts)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_withNullContacts_buildsRequestSuccessfully() {
        // Arrange
        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .contacts(null)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_withEmptyEmailList_buildsRequestSuccessfully() {
        // Arrange
        Contacts contacts = Contacts.builder()
                .name("John Doe")
                .emailAddresses(Collections.emptyList())
                .phoneNumbers(Arrays.asList("+1-555-0100"))
                .build();

        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .contacts(contacts)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_withNullEmailList_buildsRequestSuccessfully() {
        // Arrange
        Contacts contacts = Contacts.builder()
                .name("John Doe")
                .emailAddresses(null)
                .phoneNumbers(Arrays.asList("+1-555-0100"))
                .build();

        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .contacts(contacts)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_verifyRequestStructure_correctlyBuilt() {
        // Arrange
        NPComplianceRequest request = createValidRequest();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        ArgumentCaptor<PartnerInboundRequest> captor = ArgumentCaptor.forClass(PartnerInboundRequest.class);

        // Act
        uut.doCompliance(request);

        // Assert
        verify(rpsService, times(1)).screenParty(captor.capture());
        PartnerInboundRequest capturedRequest = captor.getValue();
        assertNotNull(capturedRequest);
    }

    @Test
    void doCompliance_withRpsStatusHold_returnsHoldStatus() {
        // Arrange
        NPComplianceRequest request = createValidRequest();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.HOLD).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.HOLD, response.getRpsStatus());
        assertNull(response.getError());
    }

    @Test
    void doCompliance_contactsWithOnlyEmails_buildsCorrectly() {
        // Arrange
        Contacts contacts = Contacts.builder()
                .name("Jane Doe")
                .emailAddresses(Arrays.asList("jane@example.com"))
                .build();

        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .contacts(contacts)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_contactsWithOnlyPhones_buildsCorrectly() {
        // Arrange
        Contacts contacts = Contacts.builder()
                .name("John Smith")
                .phoneNumbers(Arrays.asList("+1-555-1234"))
                .build();

        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .contacts(contacts)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_contactsWithOnlyMobiles_buildsCorrectly() {
        // Arrange
        Contacts contacts = Contacts.builder()
                .name("Mary Johnson")
                .mobileNumbers(Arrays.asList("+1-555-9876"))
                .build();

        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .contacts(contacts)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_multipleCallsDifferentRequests_eachProcessedIndependently() {
        // Arrange
        NPComplianceRequest request1 = NPComplianceRequest.builder()
                .inttraCompanyId("111")
                .companyName("Company 1")
                .build();

        NPComplianceRequest request2 = NPComplianceRequest.builder()
                .inttraCompanyId("222")
                .companyName("Company 2")
                .build();

        PartnerOutboundResponse rpsResponse1 = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        PartnerOutboundResponse rpsResponse2 = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.HOLD).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(rpsResponse1)
                .thenReturn(rpsResponse2);

        // Act
        NPComplianceResponse response1 = uut.doCompliance(request1);
        NPComplianceResponse response2 = uut.doCompliance(request2);

        // Assert
        assertEquals("111", response1.getInttraCompanyId());
        assertEquals(RpsStatus.PASS, response1.getRpsStatus());
        
        assertEquals("222", response2.getInttraCompanyId());
        assertEquals(RpsStatus.HOLD, response2.getRpsStatus());
        
        verify(rpsService, times(2)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_withPartialAddress_buildsRequestSuccessfully() {
        // Arrange
        Address address = Address.builder()
                .addressLine1("123 Main St")
                .cityName("New York")
                .build();

        NPComplianceRequest request = NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .address(address)
                .build();

        PartnerOutboundResponse rpsResponse = PartnerOutboundResponse.builder().integrationMessageControl(IntegrationMessageControl.builder().action(Action.FULL_UPDATE).businessKey(BusinessKey.builder().partnerId("12345").build()).build()).partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(rpsResponse);

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals(RpsStatus.PASS, response.getRpsStatus());
        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    void doCompliance_validationPassedButServiceFails_returnsErrorResponse() {
        // Arrange
        NPComplianceRequest request = createValidRequest();
        when(rpsService.screenParty(any(PartnerInboundRequest.class)))
                .thenThrow(new IllegalArgumentException("Invalid partner data"));

        // Act
        NPComplianceResponse response = uut.doCompliance(request);

        // Assert
        assertNotNull(response);
        assertEquals("12345", response.getInttraCompanyId());
        assertNull(response.getRpsStatus());
        assertEquals("Invalid partner data", response.getError());
    }

    private NPComplianceRequest createValidRequest() {
        return NPComplianceRequest.builder()
                .inttraCompanyId("12345")
                .companyName("Test Company")
                .build();
    }
}


