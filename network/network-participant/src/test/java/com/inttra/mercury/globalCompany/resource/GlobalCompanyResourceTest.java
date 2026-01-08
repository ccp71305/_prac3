package com.inttra.mercury.globalcompany.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.service.GlobalCompanyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test for Global Company Resource
 */
@ExtendWith(MockitoExtension.class)
public class GlobalCompanyResourceTest {

    private static final int GLOBAL_COMPANY_ID = 100;
    private static final int PARTICIPANT_ID = 789;
    private static final int INTTRA_COMPANY_ID = 1234;
    private static final String GLOBAL_COMPANY_NAME = "Test Global Company";
    private static final Integer LEGACY_USER_ID = 12345;
    private static final String USER_FULL_NAME = "Test User";

    @Mock
    private GlobalCompanyService service;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private SecurityContext securityContext;

    private GlobalCompanyResource resource;

    @BeforeEach
    void setUp() {
        resource = new GlobalCompanyResource(service, networkParticipantService);
    }

    private void setupSecurityContext() {
        setupSecurityContext(true);
    }

    private void setupSecurityContext(boolean includeFullName) {
        User user = mock(User.class);
        when(user.getLegacyUserId()).thenReturn(LEGACY_USER_ID);
        if (includeFullName) {
            when(user.calcFullName()).thenReturn(USER_FULL_NAME);
        }
        when(securityContext.getUserPrincipal()).thenReturn(user);
    }

    @Test
    void getGlobalCompanies_validName_returnsCompanies() {
        // Arrange
        GlobalCompany company1 = GlobalCompany.builder().id(1).globalCompanyName("Company One").build();
        GlobalCompany company2 = GlobalCompany.builder().id(2).globalCompanyName("Company Two").build();
        List<GlobalCompany> expectedCompanies = Arrays.asList(company1, company2);
        
        when(service.getGlobalCompanies(anyString())).thenReturn(expectedCompanies);

        // Act
        List<GlobalCompany> result = resource.getGlobalCompanies("Test");

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsAll(Arrays.asList(company1, company2)));
        verify(service).getGlobalCompanies("Test");
    }

    @Test
    void getGlobalCompanies_emptyName_throwsWebApplicationException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getGlobalCompanies("");
        });
        
        assertEquals("Global Company Name value cannot be empty", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(service, never()).getGlobalCompanies(anyString());
    }

    @Test
    void getGlobalCompanies_whitespaceOnlyName_throwsWebApplicationException() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getGlobalCompanies("   ");
        });
        
        assertEquals("Global Company Name value cannot be empty", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(service, never()).getGlobalCompanies(anyString());
    }

    @Test
    void get_existingId_returnsGlobalCompany() {
        // Arrange
        GlobalCompany expectedCompany = GlobalCompany.builder()
                .id(GLOBAL_COMPANY_ID)
                .globalCompanyName(GLOBAL_COMPANY_NAME)
                .build();
        when(service.getById(GLOBAL_COMPANY_ID)).thenReturn(Optional.of(expectedCompany));

        // Act
        GlobalCompany result = resource.get(GLOBAL_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(GLOBAL_COMPANY_ID, result.getId());
        assertEquals(GLOBAL_COMPANY_NAME, result.getGlobalCompanyName());
        verify(service).getById(GLOBAL_COMPANY_ID);
    }

    @Test
    void get_nonExistingId_throwsWebApplicationException() {
        // Arrange
        when(service.getById(GLOBAL_COMPANY_ID)).thenReturn(Optional.empty());

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.get(GLOBAL_COMPANY_ID);
        });
        
        assertEquals("Global Company Id not found", exception.getMessage());
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(service).getById(GLOBAL_COMPANY_ID);
    }

    @Test
    void addGlobalCompany_validCompany_createsAndReturnsCompany() {
        // Arrange
        setupSecurityContext();
        GlobalCompany newCompany = GlobalCompany.builder()
                .globalCompanyName(GLOBAL_COMPANY_NAME)
                .build();
        GlobalCompany createdCompany = GlobalCompany.builder()
                .id(GLOBAL_COMPANY_ID)
                .globalCompanyName(GLOBAL_COMPANY_NAME)
                .lastModifiedBy(USER_FULL_NAME)
                .legacyUserId(LEGACY_USER_ID)
                .build();

        when(service.create(any(GlobalCompany.class))).thenReturn(Optional.of(createdCompany));

        // Act
        GlobalCompany result = resource.addGlobalCompany(securityContext, newCompany);

        // Assert
        assertNotNull(result);
        assertEquals(GLOBAL_COMPANY_ID, result.getId());
        assertEquals(GLOBAL_COMPANY_NAME, result.getGlobalCompanyName());
        verify(service).create(any(GlobalCompany.class));
    }

    @Test
    void addGlobalCompany_emptyName_throwsWebApplicationException() {
        // Arrange
        GlobalCompany newCompany = GlobalCompany.builder()
                .globalCompanyName("")
                .build();

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.addGlobalCompany(securityContext, newCompany);
        });
        
        assertEquals("Global Company Name value cannot be empty", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(service, never()).create(any(GlobalCompany.class));
    }

    @Test
    void addGlobalCompany_whitespaceOnlyName_throwsWebApplicationException() {
        // Arrange
        GlobalCompany newCompany = GlobalCompany.builder()
                .globalCompanyName("   ")
                .build();

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.addGlobalCompany(securityContext, newCompany);
        });
        
        assertEquals("Global Company Name value cannot be empty", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(service, never()).create(any(GlobalCompany.class));
    }

    @Test
    void addGlobalCompany_serviceReturnsEmpty_throwsWebApplicationException() {
        // Arrange
        setupSecurityContext();
        GlobalCompany newCompany = GlobalCompany.builder()
                .globalCompanyName(GLOBAL_COMPANY_NAME)
                .build();

        when(service.create(any(GlobalCompany.class))).thenReturn(Optional.empty());

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.addGlobalCompany(securityContext, newCompany);
        });
        
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), exception.getResponse().getStatus());
        verify(service).create(any(GlobalCompany.class));
    }

    @Test
    void updateGlobalCompany_validCompany_updatesAndReturnsCompany() {
        // Arrange
        setupSecurityContext();
        GlobalCompany changedCompany = GlobalCompany.builder()
                .globalCompanyName("Updated Company Name")
                .build();
        GlobalCompany updatedCompany = GlobalCompany.builder()
                .id(GLOBAL_COMPANY_ID)
                .globalCompanyName("Updated Company Name")
                .lastModifiedBy(USER_FULL_NAME)
                .legacyUserId(LEGACY_USER_ID)
                .build();

        when(service.update(any(GlobalCompany.class))).thenReturn(Optional.of(updatedCompany));

        // Act
        GlobalCompany result = resource.updateGlobalCompany(securityContext, changedCompany, GLOBAL_COMPANY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(GLOBAL_COMPANY_ID, result.getId());
        assertEquals("Updated Company Name", result.getGlobalCompanyName());
        verify(service).update(any(GlobalCompany.class));
    }

    @Test
    void updateGlobalCompany_emptyName_throwsWebApplicationException() {
        // Arrange
        GlobalCompany changedCompany = GlobalCompany.builder()
                .globalCompanyName("")
                .build();

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.updateGlobalCompany(securityContext, changedCompany, GLOBAL_COMPANY_ID);
        });
        
        assertEquals("Global Company Name value cannot be empty", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(service, never()).update(any(GlobalCompany.class));
    }

    @Test
    void updateGlobalCompany_whitespaceOnlyName_throwsWebApplicationException() {
        // Arrange
        GlobalCompany changedCompany = GlobalCompany.builder()
                .globalCompanyName("   ")
                .build();

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.updateGlobalCompany(securityContext, changedCompany, GLOBAL_COMPANY_ID);
        });
        
        assertEquals("Global Company Name value cannot be empty", exception.getMessage());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(service, never()).update(any(GlobalCompany.class));
    }

    @Test
    void updateGlobalCompany_serviceReturnsEmpty_throwsWebApplicationException() {
        // Arrange
        setupSecurityContext();
        GlobalCompany changedCompany = GlobalCompany.builder()
                .globalCompanyName(GLOBAL_COMPANY_NAME)
                .build();

        when(service.update(any(GlobalCompany.class))).thenReturn(Optional.empty());

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.updateGlobalCompany(securityContext, changedCompany, GLOBAL_COMPANY_ID);
        });
        
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), exception.getResponse().getStatus());
        verify(service).update(any(GlobalCompany.class));
    }

    @Test
    void mapGlobalCompany_validParticipant_mapsSuccessfully() {
        // Arrange
        setupSecurityContext(false);
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(INTTRA_COMPANY_ID)
                .id(PARTICIPANT_ID)
                .globalId(null)
                .build();

        when(networkParticipantService.getNetworkParticipantById(PARTICIPANT_ID))
                .thenReturn(Optional.of(networkParticipant));

        // Act
        resource.mapGlobalCompany(securityContext, GLOBAL_COMPANY_ID, PARTICIPANT_ID);

        // Assert
        verify(networkParticipantService).getNetworkParticipantById(PARTICIPANT_ID);
        verify(service).mapGlobalCompany(any(NetworkParticipant.class), any(NetworkParticipant.class));
    }

    @Test
    void mapGlobalCompany_participantNotFound_throwsWebApplicationException() {
        // Arrange
        when(networkParticipantService.getNetworkParticipantById(PARTICIPANT_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.mapGlobalCompany(securityContext, GLOBAL_COMPANY_ID, PARTICIPANT_ID);
        });
        
        assertEquals("Company not found", exception.getMessage());
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(networkParticipantService).getNetworkParticipantById(PARTICIPANT_ID);
        verify(service, never()).mapGlobalCompany(any(NetworkParticipant.class), any(NetworkParticipant.class));
    }

    @Test
    void unMapGlobalCompany_validParticipant_unmapsSuccessfully() {
        // Arrange
        setupSecurityContext(false);
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .inttraCompanyId(INTTRA_COMPANY_ID)
                .id(PARTICIPANT_ID)
                .globalId(String.valueOf(GLOBAL_COMPANY_ID))
                .build();

        when(networkParticipantService.getNetworkParticipantById(PARTICIPANT_ID))
                .thenReturn(Optional.of(networkParticipant));

        // Act
        resource.unMapGlobalCompany(securityContext, PARTICIPANT_ID);

        // Assert
        verify(networkParticipantService).getNetworkParticipantById(PARTICIPANT_ID);
        verify(service).mapGlobalCompany(any(NetworkParticipant.class), any(NetworkParticipant.class));
    }

    @Test
    void unMapGlobalCompany_participantNotFound_throwsWebApplicationException() {
        // Arrange
        when(networkParticipantService.getNetworkParticipantById(PARTICIPANT_ID))
                .thenReturn(Optional.empty());

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.unMapGlobalCompany(securityContext, PARTICIPANT_ID);
        });
        
        assertEquals("Company not found", exception.getMessage());
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(networkParticipantService).getNetworkParticipantById(PARTICIPANT_ID);
        verify(service, never()).mapGlobalCompany(any(NetworkParticipant.class), any(NetworkParticipant.class));
    }

    @Test
    void deleteGlobalCompany_existingCompany_deletesSuccessfully() {
        // Arrange
        GlobalCompany existingCompany = GlobalCompany.builder()
                .id(GLOBAL_COMPANY_ID)
                .globalCompanyName(GLOBAL_COMPANY_NAME)
                .build();
        when(service.getById(GLOBAL_COMPANY_ID)).thenReturn(Optional.of(existingCompany));

        // Act
        resource.deleteGlobalCompany(securityContext, GLOBAL_COMPANY_ID);

        // Assert
        verify(service).getById(GLOBAL_COMPANY_ID);
        verify(service).delete(GLOBAL_COMPANY_ID);
    }

    @Test
    void deleteGlobalCompany_nonExistingCompany_throwsWebApplicationException() {
        // Arrange
        when(service.getById(GLOBAL_COMPANY_ID)).thenReturn(Optional.empty());

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.deleteGlobalCompany(securityContext, GLOBAL_COMPANY_ID);
        });
        
        assertEquals("Global Company Id not found", exception.getMessage());
        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(service).getById(GLOBAL_COMPANY_ID);
        verify(service, never()).delete(GLOBAL_COMPANY_ID);
    }
}
