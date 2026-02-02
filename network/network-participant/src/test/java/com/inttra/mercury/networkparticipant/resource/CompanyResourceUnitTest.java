package com.inttra.mercury.networkparticipant.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.resources.CompanyResource;
import com.inttra.mercury.networkparticipant.service.CompanyService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyResourceUnitTest {

    @Mock
    private CompanyService companyService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal principal;

    @InjectMocks
    private CompanyResource companyResource;

    private CompanyCreationRequest companyCreationRequest;
    private NetworkParticipant networkParticipant;
    private Address address;
    private Contact contact;
    private Identifier<NetworkParticipantIdentifierType> networkIdentifier;

    @BeforeEach
    void setUp() {
        // Setup common test data
        address = Address.builder()
                .id(1)
                .street1("123 Test St")
                .city("Test City")
                .country("United States")
                .postalCode("12345")
                .build();

        contact = Contact.builder()
                .id(1)
                .firstName("John")
                .surname("Doe")
                .emailAddress("john.doe@example.com")
                .primaryPhone("123-456-7890")
                .build();

        companyCreationRequest = CompanyCreationRequest.builder()
                .companyName("Test Company")
                .inttraCompanyId("100")
                .address1("123 Test St")
                .city("Test City")
                .country("United States")
                .postalCode("12345")
                .firstName("John")
                .lastName("Doe")
                .emailAddress("john.doe@example.com")
                .telephoneNumber("123-456-7890")
                .build();

        networkParticipant = NetworkParticipant.builder()
                .id(1)
                .inttraCompanyId(100)
                .name("Test Company")
                .address(Collections.singletonList(address))
                .contact(contact)
                .status("Active")
                .build();

        networkIdentifier = Identifier.<NetworkParticipantIdentifierType>builder()
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("ABC123")
                .build();
    }
    
    private void setupSecurityContext() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
    }

    @Test
    void testGenerateInttraCompanyId_Success() {
        when(companyService.getNextInttraCompanyId()).thenReturn(12345L);

        Long result = companyResource.generateInttraCompanyId();

        assertNotNull(result);
        assertEquals(12345L, result);
        verify(companyService).getNextInttraCompanyId();
    }

    @Test
    void testGenerateInttraCompanyId_ServiceThrowsException() {
        when(companyService.getNextInttraCompanyId()).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () -> companyResource.generateInttraCompanyId());
    }

    @Test
    void testCreateCompany_Success() {
        setupSecurityContext();
        
        companyResource.createCompany(securityContext, companyCreationRequest);

        verify(companyService).createCompany(principal, companyCreationRequest);
    }

    @Test
    void testCreateCompany_InvalidRequest() {
        setupSecurityContext();
        doThrow(new WebApplicationException("Invalid request")).when(companyService)
                .createCompany(any(InttraPrincipal.class), any(CompanyCreationRequest.class));

        assertThrows(WebApplicationException.class, 
                () -> companyResource.createCompany(securityContext, companyCreationRequest));
    }

    @Test
    void testUpdateNameAndAddress_Success() throws Exception {
        setupSecurityContext();
        when(companyService.updateCompanyNameAndAddress(any(InttraPrincipal.class), 
                any(NetworkParticipant.class), anyBoolean())).thenReturn(networkParticipant);

        NetworkParticipant result = companyResource.updateNameAndAddress(securityContext, 
                networkParticipant, false);

        assertNotNull(result);
        assertEquals(networkParticipant, result);
        verify(companyService).updateCompanyNameAndAddress(principal, networkParticipant, false);
    }

    @Test
    void testUpdateNameAndAddress_WithOfacOverride() throws Exception {
        setupSecurityContext();
        when(companyService.updateCompanyNameAndAddress(any(InttraPrincipal.class), 
                any(NetworkParticipant.class), anyBoolean())).thenReturn(networkParticipant);

        NetworkParticipant result = companyResource.updateNameAndAddress(securityContext, 
                networkParticipant, true);

        assertNotNull(result);
        verify(companyService).updateCompanyNameAndAddress(principal, networkParticipant, true);
    }

    @Test
    void testUpdateNameAndAddress_ThrowsException() throws Exception {
        setupSecurityContext();
        when(companyService.updateCompanyNameAndAddress(any(InttraPrincipal.class), 
                any(NetworkParticipant.class), anyBoolean()))
                .thenThrow(new RuntimeException("Access denied"));

        assertThrows(RuntimeException.class, 
                () -> companyResource.updateNameAndAddress(securityContext, networkParticipant, false));
    }

    @Test
    void testNotifyNameAndAddressChange_Success() throws Exception {
        setupSecurityContext();
        Map<String, Boolean> expectedResult = Map.of("carriersNotified", true, "customerNotified", true);
        when(companyService.notifyCompanyNameAndAddressChange(any(InttraPrincipal.class), anyInt()))
                .thenReturn(expectedResult);

        Map<String, Boolean> result = companyResource.notifyNameAndAddressChange(securityContext, 1);

        assertNotNull(result);
        assertEquals(expectedResult, result);
        verify(companyService).notifyCompanyNameAndAddressChange(principal, 1);
    }

    @Test
    void testNotifyNameAndAddressChange_ThrowsException() throws Exception {
        setupSecurityContext();
        when(companyService.notifyCompanyNameAndAddressChange(any(InttraPrincipal.class), anyInt()))
                .thenThrow(new RuntimeException("Access denied"));

        assertThrows(RuntimeException.class, 
                () -> companyResource.notifyNameAndAddressChange(securityContext, 1));
    }

    @Test
    void testUpdateCompanyStatus_Success() {
        setupSecurityContext();
        when(companyService.updateCompanyStatus(anyInt(), any(InttraPrincipal.class), anyString()))
                .thenReturn(networkParticipant);

        NetworkParticipant result = companyResource.updateCompanyStatus(securityContext, 1, "Inactive");

        assertNotNull(result);
        assertEquals(networkParticipant, result);
        verify(companyService).updateCompanyStatus(1, principal, "Inactive");
    }

    @Test
    void testUpdateCompanyStatus_ThrowsWebApplicationException() {
        setupSecurityContext();
        when(companyService.updateCompanyStatus(anyInt(), any(InttraPrincipal.class), anyString()))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(WebApplicationException.class, 
                () -> companyResource.updateCompanyStatus(securityContext, 1, "Invalid"));
    }

    @Test
    void testUpdateCompanyName_Success() {
        setupSecurityContext();
        when(companyService.updateCompanyName(any(NetworkParticipant.class), 
                any(InttraPrincipal.class), anyBoolean())).thenReturn(networkParticipant);

        NetworkParticipant result = companyResource.updateCompanyName(securityContext, 
                networkParticipant, false);

        assertNotNull(result);
        assertEquals(networkParticipant, result);
        verify(companyService).updateCompanyName(networkParticipant, principal, false);
    }

    @Test
    void testUpdateCompanyName_WithOfacOverride() {
        setupSecurityContext();
        when(companyService.updateCompanyName(any(NetworkParticipant.class), 
                any(InttraPrincipal.class), anyBoolean())).thenReturn(networkParticipant);

        NetworkParticipant result = companyResource.updateCompanyName(securityContext, 
                networkParticipant, true);

        assertNotNull(result);
        verify(companyService).updateCompanyName(networkParticipant, principal, true);
    }

    @Test
    void testUpdateCompanyAddress_Success() {
        setupSecurityContext();
        when(companyService.updateCompanyAddress(any(Address.class), anyInt(), 
                any(InttraPrincipal.class), anyBoolean())).thenReturn(address);

        Address result = companyResource.updateCompanyAddress(securityContext, address, 1, false);

        assertNotNull(result);
        assertEquals(address, result);
        verify(companyService).updateCompanyAddress(address, 1, principal, false);
    }

    @Test
    void testUpdateCompanyAddress_WithOfacOverride() {
        setupSecurityContext();
        when(companyService.updateCompanyAddress(any(Address.class), anyInt(), 
                any(InttraPrincipal.class), anyBoolean())).thenReturn(address);

        Address result = companyResource.updateCompanyAddress(securityContext, address, 1, true);

        assertNotNull(result);
        verify(companyService).updateCompanyAddress(address, 1, principal, true);
    }

    @Test
    void testUpsertNetworkIdentifier_Success() {
        setupSecurityContext();
        when(companyService.createOrUpdateNetworkIdentifier(any(InttraPrincipal.class), anyInt(), 
                any(Identifier.class))).thenReturn(networkIdentifier);

        Identifier<NetworkParticipantIdentifierType> result = companyResource.upsertNetworkIdentifier(
                securityContext, networkIdentifier, 1);

        assertNotNull(result);
        assertEquals(networkIdentifier, result);
        verify(companyService).createOrUpdateNetworkIdentifier(principal, 1, networkIdentifier);
    }

    @Test
    void testUpsertNetworkIdentifier_InvalidIdentifier() {
        setupSecurityContext();
        when(companyService.createOrUpdateNetworkIdentifier(any(InttraPrincipal.class), anyInt(), 
                any(Identifier.class))).thenThrow(new WebApplicationException("Invalid identifier"));

        assertThrows(WebApplicationException.class, 
                () -> companyResource.upsertNetworkIdentifier(securityContext, networkIdentifier, 1));
    }

    @Test
    void testGetParent_Success() {
        setupSecurityContext();
        when(companyService.getParent(any(InttraPrincipal.class), anyInt()))
                .thenReturn(networkParticipant);

        NetworkParticipant result = companyResource.getParent(securityContext, 1);

        assertNotNull(result);
        assertEquals(networkParticipant, result);
        verify(companyService).getParent(principal, 1);
    }

    @Test
    void testGetParent_NoParentFound() {
        setupSecurityContext();
        when(companyService.getParent(any(InttraPrincipal.class), anyInt()))
                .thenThrow(new WebApplicationException("Parent not found"));

        assertThrows(WebApplicationException.class, 
                () -> companyResource.getParent(securityContext, 1));
    }

    @Test
    void testUpdateParent_Success() {
        setupSecurityContext();
        when(companyService.updateParent(any(InttraPrincipal.class), anyInt(), anyInt()))
                .thenReturn(networkParticipant);

        NetworkParticipant result = companyResource.updateParent(securityContext, 1, 2);

        assertNotNull(result);
        assertEquals(networkParticipant, result);
        verify(companyService).updateParent(principal, 1, 2);
    }

    @Test
    void testUpdateParent_InvalidParentId() {
        setupSecurityContext();
        when(companyService.updateParent(any(InttraPrincipal.class), anyInt(), anyInt()))
                .thenThrow(new WebApplicationException("Invalid parent ID"));

        assertThrows(WebApplicationException.class, 
                () -> companyResource.updateParent(securityContext, 1, 2));
    }

    @Test
    void testRemoveParent_Success() throws Exception {
        setupSecurityContext();
        companyResource.removeParent(securityContext, 1);

        verify(companyService).removeParent(principal, 1);
    }

    @Test
    void testRemoveParent_ThrowsException() throws Exception {
        setupSecurityContext();
        doThrow(new RuntimeException("Access denied")).when(companyService)
                .removeParent(any(InttraPrincipal.class), anyInt());

        assertThrows(RuntimeException.class, 
                () -> companyResource.removeParent(securityContext, 1));
    }

    @Test
    void testUpdateContact_Success() {
        setupSecurityContext();
        when(companyService.updateCompanyContact(any(InttraPrincipal.class), any(Contact.class), anyInt()))
                .thenReturn(contact);

        Contact result = companyResource.updateContact(securityContext, contact, 1);

        assertNotNull(result);
        assertEquals(contact, result);
        verify(companyService).updateCompanyContact(principal, contact, 1);
    }

    @Test
    void testUpdateContact_InvalidContact() {
        setupSecurityContext();
        when(companyService.updateCompanyContact(any(InttraPrincipal.class), any(Contact.class), anyInt()))
                .thenThrow(new WebApplicationException("Invalid contact"));

        assertThrows(WebApplicationException.class, 
                () -> companyResource.updateContact(securityContext, contact, 1));
    }

    @Test
    void testSecurityContextInjection() {
        assertNotNull(companyResource);
    }
}
