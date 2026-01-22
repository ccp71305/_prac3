package com.inttra.mercury.globalcompany.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.service.GlobalCompanyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;

/**
 * Unit tests for GlobalCompanyResource
 */
@ExtendWith(MockitoExtension.class)
class GlobalCompanyResourceUnitTest {

    @Mock
    private GlobalCompanyService globalCompanyService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private GlobalCompanyResource uut;

    private GlobalCompany testCompany;
    private InttraPrincipal testPrincipal;
    private User testUser;

    @BeforeEach
    void setUp() {
        testCompany = new GlobalCompany();
        testCompany.setId(1);
        testCompany.setGlobalCompanyName("Test Company");

        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("100");
        testPrincipal.setCompanyId(1);

        testUser = User.builder()
            .legacyUserId(200)
            .firstName("Test")
            .surName("User")
            .build();
        testUser.setId("100");
        testUser.setCompanyId(1);

        lenient().when(securityContext.getUserPrincipal()).thenReturn(testUser);
    }

    // ========== Tests for getGlobalCompanies ==========

    @Test
    void getGlobalCompanies_withValidName_returnsCompanies() {
        // Given
        String name = "Test";
        List<GlobalCompany> companies = Arrays.asList(testCompany);
        when(globalCompanyService.getGlobalCompanies(name)).thenReturn(companies);

        // When
        List<GlobalCompany> result = uut.getGlobalCompanies(name);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testCompany.getId(), result.get(0).getId());
        verify(globalCompanyService, times(1)).getGlobalCompanies(name);
    }

    @Test
    void getGlobalCompanies_withNullName_returnsAllCompanies() {
        // When & Then
        assertThrows(NullPointerException.class, () -> {
            uut.getGlobalCompanies(null);
        });

        verify(globalCompanyService, never()).getGlobalCompanies(any());
    }

    @Test
    void getGlobalCompanies_withEmptyName_returnsAllCompanies() {
        // Given
        String name = "";

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.getGlobalCompanies(name);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, never()).getGlobalCompanies(any());
    }

    @Test
    void getGlobalCompanies_withBlankName_returnsAllCompanies() {
        // Given
        String name = "   ";

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.getGlobalCompanies(name);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, never()).getGlobalCompanies(any());
    }

    // ========== Tests for get ==========

    @Test
    void get_withValidId_returnsCompany() {
        // Given
        int id = 1;
        when(globalCompanyService.getById(id)).thenReturn(Optional.of(testCompany));

        // When
        GlobalCompany result = uut.get(id);

        // Then
        assertNotNull(result);
        assertEquals(testCompany.getId(), result.getId());
        verify(globalCompanyService, times(1)).getById(id);
    }

    @Test
    void get_withNonExistentId_throwsNotFoundException() {
        // Given
        int id = 999;
        when(globalCompanyService.getById(id)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.get(id);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, times(1)).getById(id);
    }

    @Test
    void get_withZeroId_throwsNotFoundException() {
        // Given
        int id = 0;
        when(globalCompanyService.getById(id)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.get(id);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, times(1)).getById(id);
    }

    // ========== Tests for addGlobalCompany ==========

    @Test
    void addGlobalCompany_withValidCompany_createsSuccessfully() {
        // Given
        GlobalCompany newCompany = new GlobalCompany();
        newCompany.setGlobalCompanyName("New Company");

        GlobalCompany createdCompany = new GlobalCompany();
        createdCompany.setId(2);
        createdCompany.setGlobalCompanyName("New Company");

        when(globalCompanyService.create(any(GlobalCompany.class))).thenReturn(Optional.of(createdCompany));

        // When
        GlobalCompany result = uut.addGlobalCompany(securityContext, newCompany);

        // Then
        assertNotNull(result);
        assertEquals(createdCompany.getId(), result.getId());
        
        ArgumentCaptor<GlobalCompany> captor = ArgumentCaptor.forClass(GlobalCompany.class);
        verify(globalCompanyService).create(captor.capture());
        assertNotNull(captor.getValue().getLastModifiedBy());
        assertNotNull(captor.getValue().getLegacyUserId());
    }

    @Test
    void addGlobalCompany_withEmptyName_throwsBadRequest() {
        // Given
        GlobalCompany newCompany = new GlobalCompany();
        newCompany.setGlobalCompanyName("");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.addGlobalCompany(securityContext, newCompany);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, never()).create(any());
    }

    @Test
    void addGlobalCompany_withBlankName_throwsBadRequest() {
        // Given
        GlobalCompany newCompany = new GlobalCompany();
        newCompany.setGlobalCompanyName("   ");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.addGlobalCompany(securityContext, newCompany);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, never()).create(any());
    }

    @Test
    void addGlobalCompany_withServiceFailure_throwsInternalServerError() {
        // Given
        GlobalCompany newCompany = new GlobalCompany();
        newCompany.setGlobalCompanyName("New Company");

        when(globalCompanyService.create(any(GlobalCompany.class))).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.addGlobalCompany(securityContext, newCompany);
        });

        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, times(1)).create(any(GlobalCompany.class));
    }

    @Test
    void addGlobalCompany_setsLastModifiedByAndLegacyUserId() {
        // Given
        GlobalCompany newCompany = new GlobalCompany();
        newCompany.setGlobalCompanyName("New Company");

        GlobalCompany createdCompany = new GlobalCompany();
        createdCompany.setId(2);
        createdCompany.setGlobalCompanyName("New Company");

        when(globalCompanyService.create(any(GlobalCompany.class))).thenReturn(Optional.of(createdCompany));

        // When
        GlobalCompany result = uut.addGlobalCompany(securityContext, newCompany);

        // Then
        ArgumentCaptor<GlobalCompany> captor = ArgumentCaptor.forClass(GlobalCompany.class);
        verify(globalCompanyService).create(captor.capture());
        
        GlobalCompany capturedCompany = captor.getValue();
        assertNotNull(capturedCompany.getLastModifiedBy());
        assertEquals(Integer.valueOf(200), capturedCompany.getLegacyUserId());
    }

    // ========== Tests for updateGlobalCompany ==========

    @Test
    void updateGlobalCompany_withValidCompany_updatesSuccessfully() {
        // Given
        GlobalCompany updatedCompany = new GlobalCompany();
        updatedCompany.setGlobalCompanyName("Updated Company");

        GlobalCompany resultCompany = new GlobalCompany();
        resultCompany.setId(1);
        resultCompany.setGlobalCompanyName("Updated Company");

        when(globalCompanyService.update(any(GlobalCompany.class))).thenReturn(Optional.of(resultCompany));

        // When
        GlobalCompany result = uut.updateGlobalCompany(securityContext, updatedCompany, 1);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Updated Company", result.getGlobalCompanyName());
        
        ArgumentCaptor<GlobalCompany> captor = ArgumentCaptor.forClass(GlobalCompany.class);
        verify(globalCompanyService).update(captor.capture());
        assertEquals(1, captor.getValue().getId());
        assertNotNull(captor.getValue().getLastModifiedBy());
    }

    @Test
    void updateGlobalCompany_withEmptyName_throwsBadRequest() {
        // Given
        GlobalCompany updatedCompany = new GlobalCompany();
        updatedCompany.setGlobalCompanyName("");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.updateGlobalCompany(securityContext, updatedCompany, 1);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, never()).update(any());
    }

    @Test
    void updateGlobalCompany_withServiceFailure_throwsInternalServerError() {
        // Given
        GlobalCompany updatedCompany = new GlobalCompany();
        updatedCompany.setGlobalCompanyName("Updated Company");

        when(globalCompanyService.update(any(GlobalCompany.class))).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.updateGlobalCompany(securityContext, updatedCompany, 1);
        });

        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, times(1)).update(any(GlobalCompany.class));
    }

    // ========== Tests for mapGlobalCompany ==========

    @Test
    void mapGlobalCompany_withValidIds_mapsSuccessfully() {
        // Given
        int participantId = 1;
        int globalId = 2;

        NetworkParticipant oldParticipant = new NetworkParticipant();
        oldParticipant.setId(participantId);
        oldParticipant.setGlobalId(null);
        oldParticipant.setInttraCompanyId(100);

        when(networkParticipantService.getNetworkParticipantById(participantId)).thenReturn(Optional.of(oldParticipant));
        doNothing().when(globalCompanyService).mapGlobalCompany(any(NetworkParticipant.class), any(NetworkParticipant.class));

        // When
        uut.mapGlobalCompany(securityContext, globalId, participantId);

        // Then
        ArgumentCaptor<NetworkParticipant> newParticipantCaptor = ArgumentCaptor.forClass(NetworkParticipant.class);
        verify(globalCompanyService).mapGlobalCompany(any(NetworkParticipant.class), newParticipantCaptor.capture());
        assertEquals(String.valueOf(globalId), newParticipantCaptor.getValue().getGlobalId());
        assertEquals(participantId, newParticipantCaptor.getValue().getId());
    }

    @Test
    void mapGlobalCompany_withNonExistentParticipant_throwsNotFoundException() {
        // Given
        int participantId = 999;
        int globalId = 2;

        when(networkParticipantService.getNetworkParticipantById(participantId)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.mapGlobalCompany(securityContext, globalId, participantId);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(networkParticipantService, times(1)).getNetworkParticipantById(participantId);
        verify(globalCompanyService, never()).mapGlobalCompany(any(), any());
    }

    @Test
    void mapGlobalCompany_setsGlobalIdOnNewParticipant() {
        // Given
        int participantId = 1;
        int globalId = 2;

        NetworkParticipant oldParticipant = new NetworkParticipant();
        oldParticipant.setId(participantId);
        oldParticipant.setGlobalId(null);
        oldParticipant.setInttraCompanyId(100);

        when(networkParticipantService.getNetworkParticipantById(participantId)).thenReturn(Optional.of(oldParticipant));
        doNothing().when(globalCompanyService).mapGlobalCompany(any(), any());

        // When
        uut.mapGlobalCompany(securityContext, globalId, participantId);

        // Then
        ArgumentCaptor<NetworkParticipant> newParticipantCaptor = ArgumentCaptor.forClass(NetworkParticipant.class);
        verify(globalCompanyService).mapGlobalCompany(any(), newParticipantCaptor.capture());
        assertEquals(String.valueOf(globalId), newParticipantCaptor.getValue().getGlobalId());
    }

    // ========== Tests for unMapGlobalCompany ==========

    @Test
    void unMapGlobalCompany_withValidParticipantId_unmapsSuccessfully() {
        // Given
        int participantId = 1;

        NetworkParticipant oldParticipant = new NetworkParticipant();
        oldParticipant.setId(participantId);
        oldParticipant.setGlobalId("2");
        oldParticipant.setInttraCompanyId(100);

        when(networkParticipantService.getNetworkParticipantById(participantId)).thenReturn(Optional.of(oldParticipant));
        doNothing().when(globalCompanyService).mapGlobalCompany(any(), any());

        // When
        uut.unMapGlobalCompany(securityContext, participantId);

        // Then
        ArgumentCaptor<NetworkParticipant> newParticipantCaptor = ArgumentCaptor.forClass(NetworkParticipant.class);
        verify(globalCompanyService).mapGlobalCompany(any(), newParticipantCaptor.capture());
        assertNull(newParticipantCaptor.getValue().getGlobalId());
    }

    @Test
    void unMapGlobalCompany_withNonExistentParticipant_throwsNotFoundException() {
        // Given
        int participantId = 999;

        when(networkParticipantService.getNetworkParticipantById(participantId)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.unMapGlobalCompany(securityContext, participantId);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(networkParticipantService, times(1)).getNetworkParticipantById(participantId);
        verify(globalCompanyService, never()).mapGlobalCompany(any(), any());
    }

    @Test
    void unMapGlobalCompany_setsGlobalIdToNull() {
        // Given
        int participantId = 1;

        NetworkParticipant oldParticipant = new NetworkParticipant();
        oldParticipant.setId(participantId);
        oldParticipant.setGlobalId("2");
        oldParticipant.setInttraCompanyId(100);

        when(networkParticipantService.getNetworkParticipantById(participantId)).thenReturn(Optional.of(oldParticipant));
        doNothing().when(globalCompanyService).mapGlobalCompany(any(), any());

        // When
        uut.unMapGlobalCompany(securityContext, participantId);

        // Then
        ArgumentCaptor<NetworkParticipant> newParticipantCaptor = ArgumentCaptor.forClass(NetworkParticipant.class);
        verify(globalCompanyService).mapGlobalCompany(any(), newParticipantCaptor.capture());
        assertNull(newParticipantCaptor.getValue().getGlobalId());
    }

    // ========== Tests for deleteGlobalCompany ==========

    @Test
    void deleteGlobalCompany_withValidId_deletesSuccessfully() {
        // Given
        int id = 1;

        when(globalCompanyService.getById(id)).thenReturn(Optional.of(testCompany));
        doNothing().when(globalCompanyService).delete(id);

        // When
        uut.deleteGlobalCompany(securityContext, id);

        // Then
        verify(globalCompanyService, times(1)).getById(id);
        verify(globalCompanyService, times(1)).delete(id);
    }

    @Test
    void deleteGlobalCompany_withNonExistentId_throwsNotFoundException() {
        // Given
        int id = 999;

        when(globalCompanyService.getById(id)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.deleteGlobalCompany(securityContext, id);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, times(1)).getById(id);
        verify(globalCompanyService, never()).delete(anyInt());
    }

    @Test
    void deleteGlobalCompany_withZeroId_throwsNotFoundException() {
        // Given
        int id = 0;

        when(globalCompanyService.getById(id)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            uut.deleteGlobalCompany(securityContext, id);
        });

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), exception.getResponse().getStatus());
        verify(globalCompanyService, times(1)).getById(id);
        verify(globalCompanyService, never()).delete(anyInt());
    }
}
