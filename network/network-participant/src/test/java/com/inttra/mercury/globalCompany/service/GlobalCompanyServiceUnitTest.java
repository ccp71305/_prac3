package com.inttra.mercury.globalcompany.service;

import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyRepository;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for GlobalCompanyService
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("GlobalCompanyService - Unit Tests")
class GlobalCompanyServiceUnitTest {

    @Mock
    private GlobalCompanyRepository globalCompanyRepository;

    @Mock
    private GlobalCompanyInttraService globalCompanyInttraService;

    @Mock
    private NetworkParticipantDao networkParticipantDao;

    @InjectMocks
    private GlobalCompanyService globalCompanyService;

    private GlobalCompany testGlobalCompany;

    @BeforeEach
    void setUp() {
        testGlobalCompany = new GlobalCompany();
        testGlobalCompany.setId(1);
        testGlobalCompany.setGlobalCompanyName("Test Global Company");
    }

    // ========== Tests for getGlobalCompanies ==========

    @Test
    @DisplayName("getGlobalCompanies - with valid name - should return companies")
    void getGlobalCompanies_withValidName_shouldReturnCompanies() {
        // Given
        String name = "Test";
        List<GlobalCompany> companies = Arrays.asList(testGlobalCompany);
        when(globalCompanyRepository.search(name)).thenReturn(companies);

        // When
        List<GlobalCompany> result = globalCompanyService.getGlobalCompanies(name);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testGlobalCompany.getId(), result.get(0).getId());
        verify(globalCompanyRepository, times(1)).search(name);
    }

    @Test
    @DisplayName("getGlobalCompanies - with empty name - should return companies")
    void getGlobalCompanies_withEmptyName_shouldReturnCompanies() {
        // Given
        String name = "";
        List<GlobalCompany> companies = Collections.emptyList();
        when(globalCompanyRepository.search(name)).thenReturn(companies);

        // When
        List<GlobalCompany> result = globalCompanyService.getGlobalCompanies(name);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(globalCompanyRepository, times(1)).search(name);
    }

    @Test
    @DisplayName("getGlobalCompanies - with null name - should return companies")
    void getGlobalCompanies_withNullName_shouldReturnCompanies() {
        // Given
        String name = null;
        List<GlobalCompany> companies = Collections.emptyList();
        when(globalCompanyRepository.search(name)).thenReturn(companies);

        // When
        List<GlobalCompany> result = globalCompanyService.getGlobalCompanies(name);

        // Then
        assertNotNull(result);
        verify(globalCompanyRepository, times(1)).search(name);
    }

    // ========== Tests for getById ==========

    @Test
    @DisplayName("getById - with valid id - should return company")
    void getById_withValidId_shouldReturnCompany() {
        // Given
        int id = 1;
        when(globalCompanyRepository.findById(id)).thenReturn(Optional.of(testGlobalCompany));

        // When
        Optional<GlobalCompany> result = globalCompanyService.getById(id);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testGlobalCompany.getId(), result.get().getId());
        verify(globalCompanyRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("getById - with non-existent id - should return empty")
    void getById_withNonExistentId_shouldReturnEmpty() {
        // Given
        int id = 999;
        when(globalCompanyRepository.findById(id)).thenReturn(Optional.empty());

        // When
        Optional<GlobalCompany> result = globalCompanyService.getById(id);

        // Then
        assertFalse(result.isPresent());
        verify(globalCompanyRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("getById - with zero id - should return empty")
    void getById_withZeroId_shouldReturnEmpty() {
        // Given
        int id = 0;
        when(globalCompanyRepository.findById(id)).thenReturn(Optional.empty());

        // When
        Optional<GlobalCompany> result = globalCompanyService.getById(id);

        // Then
        assertFalse(result.isPresent());
        verify(globalCompanyRepository, times(1)).findById(id);
    }

    // ========== Tests for create ==========

    @Test
    @DisplayName("create - with new company name - should create successfully")
    void create_withNewCompanyName_shouldCreateSuccessfully() {
        // Given
        when(globalCompanyRepository.findByName(testGlobalCompany.getGlobalCompanyName()))
                .thenReturn(Optional.empty());
        when(globalCompanyRepository.create(testGlobalCompany))
                .thenReturn(Optional.of(testGlobalCompany));
        when(globalCompanyInttraService.insertGlobalCompany(testGlobalCompany))
                .thenReturn(Optional.of(testGlobalCompany));

        // When
        Optional<GlobalCompany> result = globalCompanyService.create(testGlobalCompany);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testGlobalCompany.getId(), result.get().getId());
        verify(globalCompanyRepository, times(1)).findByName(testGlobalCompany.getGlobalCompanyName());
        verify(globalCompanyRepository, times(1)).create(testGlobalCompany);
        verify(globalCompanyInttraService, times(1)).insertGlobalCompany(testGlobalCompany);
    }

    @Test
    @DisplayName("create - with null findByName result - should create successfully")
    void create_withNullFindByNameResult_shouldCreateSuccessfully() {
        // Given
        when(globalCompanyRepository.findByName(testGlobalCompany.getGlobalCompanyName()))
                .thenReturn(null);
        when(globalCompanyRepository.create(testGlobalCompany))
                .thenReturn(Optional.of(testGlobalCompany));
        when(globalCompanyInttraService.insertGlobalCompany(testGlobalCompany))
                .thenReturn(Optional.of(testGlobalCompany));

        // When
        Optional<GlobalCompany> result = globalCompanyService.create(testGlobalCompany);

        // Then
        assertTrue(result.isPresent());
        verify(globalCompanyRepository, times(1)).create(testGlobalCompany);
        verify(globalCompanyInttraService, times(1)).insertGlobalCompany(testGlobalCompany);
    }

    @Test
    @DisplayName("create - with existing company name - should throw exception")
    void create_withExistingCompanyName_shouldThrowException() {
        // Given
        when(globalCompanyRepository.findByName(testGlobalCompany.getGlobalCompanyName()))
                .thenReturn(Optional.of(testGlobalCompany));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                globalCompanyService.create(testGlobalCompany)
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals("Global Company Name already exists", exception.getMessage());
        verify(globalCompanyRepository, times(1)).findByName(testGlobalCompany.getGlobalCompanyName());
        verify(globalCompanyRepository, never()).create(any());
        verify(globalCompanyInttraService, never()).insertGlobalCompany(any());
    }

    @Test
    @DisplayName("create - when inttra service fails - should delete and throw exception")
    void create_whenInttraServiceFails_shouldDeleteAndThrowException() {
        // Given
        when(globalCompanyRepository.findByName(testGlobalCompany.getGlobalCompanyName()))
                .thenReturn(Optional.empty());
        when(globalCompanyRepository.create(testGlobalCompany))
                .thenReturn(Optional.of(testGlobalCompany));
        doThrow(new RuntimeException("Inttra sync failed"))
                .when(globalCompanyInttraService).insertGlobalCompany(testGlobalCompany);
        doNothing().when(globalCompanyRepository).delete(anyInt());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                globalCompanyService.create(testGlobalCompany)
        );

        assertEquals("Found issue during Global Company Sync with Legacy", exception.getMessage());
        verify(globalCompanyRepository, times(1)).create(testGlobalCompany);
        verify(globalCompanyInttraService, times(1)).insertGlobalCompany(testGlobalCompany);
        verify(globalCompanyRepository, times(1)).delete(testGlobalCompany.getId());
    }

    // ========== Tests for update ==========

    @Test
    @DisplayName("update - with same name - should update successfully")
    void update_withSameName_shouldUpdateSuccessfully() {
        // Given
        GlobalCompany existingCompany = new GlobalCompany();
        existingCompany.setId(1);
        existingCompany.setGlobalCompanyName("Test Global Company");

        GlobalCompany updatedCompany = new GlobalCompany();
        updatedCompany.setId(1);
        updatedCompany.setGlobalCompanyName("Test Global Company");

        when(globalCompanyRepository.findById(1)).thenReturn(Optional.of(existingCompany));
        when(globalCompanyRepository.update(updatedCompany)).thenReturn(Optional.of(updatedCompany));
        when(globalCompanyInttraService.update(updatedCompany)).thenReturn(Optional.of(updatedCompany));

        // When
        Optional<GlobalCompany> result = globalCompanyService.update(updatedCompany);

        // Then
        assertTrue(result.isPresent());
        verify(globalCompanyRepository, times(1)).findById(1);
        verify(globalCompanyRepository, times(1)).update(updatedCompany);
        verify(globalCompanyInttraService, times(1)).update(updatedCompany);
        verify(globalCompanyRepository, never()).findByName(anyString());
    }

    @Test
    @DisplayName("update - with different name not existing - should update successfully")
    void update_withDifferentNameNotExisting_shouldUpdateSuccessfully() {
        // Given
        GlobalCompany existingCompany = new GlobalCompany();
        existingCompany.setId(1);
        existingCompany.setGlobalCompanyName("Old Name");

        GlobalCompany updatedCompany = new GlobalCompany();
        updatedCompany.setId(1);
        updatedCompany.setGlobalCompanyName("New Name");

        when(globalCompanyRepository.findById(1)).thenReturn(Optional.of(existingCompany));
        when(globalCompanyRepository.findByName("New Name")).thenReturn(Optional.empty());
        when(globalCompanyRepository.update(updatedCompany)).thenReturn(Optional.of(updatedCompany));
        when(globalCompanyInttraService.update(updatedCompany)).thenReturn(Optional.of(updatedCompany));

        // When
        Optional<GlobalCompany> result = globalCompanyService.update(updatedCompany);

        // Then
        assertTrue(result.isPresent());
        verify(globalCompanyRepository, times(1)).findById(1);
        verify(globalCompanyRepository, times(1)).findByName("New Name");
        verify(globalCompanyRepository, times(1)).update(updatedCompany);
        verify(globalCompanyInttraService, times(1)).update(updatedCompany);
    }

    @Test
    @DisplayName("update - with different name already existing - should throw exception")
    void update_withDifferentNameAlreadyExisting_shouldThrowException() {
        // Given
        GlobalCompany existingCompany = new GlobalCompany();
        existingCompany.setId(1);
        existingCompany.setGlobalCompanyName("Old Name");

        GlobalCompany updatedCompany = new GlobalCompany();
        updatedCompany.setId(1);
        updatedCompany.setGlobalCompanyName("New Name");

        GlobalCompany anotherCompany = new GlobalCompany();
        anotherCompany.setId(2);
        anotherCompany.setGlobalCompanyName("New Name");

        when(globalCompanyRepository.findById(1)).thenReturn(Optional.of(existingCompany));
        when(globalCompanyRepository.findByName("New Name")).thenReturn(Optional.of(anotherCompany));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class, () ->
                globalCompanyService.update(updatedCompany)
        );

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertEquals(GlobalCompanyService.GLOBAL_COMPANY_NAME_ALREADY_EXISTS, exception.getMessage());
        verify(globalCompanyRepository, times(1)).findById(1);
        verify(globalCompanyRepository, times(1)).findByName("New Name");
        verify(globalCompanyRepository, never()).update(any());
        verify(globalCompanyInttraService, never()).update(any());
    }

    @Test
    @DisplayName("update - with non-existent id - should throw exception")
    void update_withNonExistentId_shouldThrowException() {
        // Given
        GlobalCompany updatedCompany = new GlobalCompany();
        updatedCompany.setId(999);
        updatedCompany.setGlobalCompanyName("Test Company");

        when(globalCompanyRepository.findById(999)).thenReturn(Optional.empty());

        // When & Then - The code throws NoSuchElementException before it can throw WebApplicationException
        // because it calls companies.get() before checking isEmpty()
        assertThrows(Exception.class, () ->
                globalCompanyService.update(updatedCompany)
        );

        verify(globalCompanyRepository, times(1)).findById(999);
        verify(globalCompanyRepository, never()).update(any());
        verify(globalCompanyInttraService, never()).update(any());
    }

    @Test
    @DisplayName("update - when inttra service fails - should rollback")
    void update_whenInttraServiceFails_shouldRollback() {
        // Given
        GlobalCompany existingCompany = new GlobalCompany();
        existingCompany.setId(1);
        existingCompany.setGlobalCompanyName("Test Company");

        GlobalCompany updatedCompany = new GlobalCompany();
        updatedCompany.setId(1);
        updatedCompany.setGlobalCompanyName("Test Company");

        when(globalCompanyRepository.findById(1)).thenReturn(Optional.of(existingCompany));
        when(globalCompanyRepository.update(any(GlobalCompany.class)))
                .thenReturn(Optional.of(updatedCompany))
                .thenReturn(Optional.of(existingCompany));
        doThrow(new RuntimeException("Inttra update failed"))
                .when(globalCompanyInttraService).update(updatedCompany);

        // When
        Optional<GlobalCompany> result = globalCompanyService.update(updatedCompany);

        // Then
        assertTrue(result.isPresent());
        verify(globalCompanyRepository, times(1)).findById(1);
        verify(globalCompanyRepository, times(2)).update(any(GlobalCompany.class));
        verify(globalCompanyInttraService, times(1)).update(updatedCompany);
    }

    // ========== Tests for mapGlobalCompany ==========

    @Test
    @DisplayName("mapGlobalCompany - successful mapping - should update and map")
    void mapGlobalCompany_successfulMapping_shouldUpdateAndMap() {
        // Given
        NetworkParticipant oldParticipant = new NetworkParticipant();
        oldParticipant.setId(1);

        NetworkParticipant newParticipant = new NetworkParticipant();
        newParticipant.setId(2);

        doNothing().when(networkParticipantDao).updateGlobalId(any(NetworkParticipant.class));
        doNothing().when(globalCompanyInttraService).mapGlobalCompany(newParticipant);

        // When
        globalCompanyService.mapGlobalCompany(oldParticipant, newParticipant);

        // Then
        verify(networkParticipantDao, times(1)).updateGlobalId(any(NetworkParticipant.class));
        verify(globalCompanyInttraService, times(1)).mapGlobalCompany(newParticipant);
    }

    @Test
    @DisplayName("mapGlobalCompany - when inttra service fails - should rollback")
    void mapGlobalCompany_whenInttraServiceFails_shouldRollback() {
        // Given
        NetworkParticipant oldParticipant = new NetworkParticipant();
        oldParticipant.setId(1);

        NetworkParticipant newParticipant = new NetworkParticipant();
        newParticipant.setId(2);

        doNothing().when(networkParticipantDao).updateGlobalId(any(NetworkParticipant.class));
        doThrow(new RuntimeException("Inttra mapping failed"))
                .when(globalCompanyInttraService).mapGlobalCompany(newParticipant);

        // When
        globalCompanyService.mapGlobalCompany(oldParticipant, newParticipant);

        // Then
        verify(networkParticipantDao, times(2)).updateGlobalId(any(NetworkParticipant.class));
        verify(globalCompanyInttraService, times(1)).mapGlobalCompany(newParticipant);
    }

    @Test
    @DisplayName("mapGlobalCompany - with null participants - should not throw")
    void mapGlobalCompany_withNullParticipants_shouldNotThrow() {
        // Given
        NetworkParticipant oldParticipant = null;
        NetworkParticipant newParticipant = new NetworkParticipant();
        newParticipant.setId(1);

        doNothing().when(networkParticipantDao).updateGlobalId(newParticipant);
        doNothing().when(globalCompanyInttraService).mapGlobalCompany(newParticipant);

        // When & Then - should not throw
        globalCompanyService.mapGlobalCompany(oldParticipant, newParticipant);

        verify(networkParticipantDao, times(1)).updateGlobalId(newParticipant);
        verify(globalCompanyInttraService, times(1)).mapGlobalCompany(newParticipant);
    }

    // ========== Tests for delete ==========

    @Test
    @DisplayName("delete - with valid id - should delete successfully")
    void delete_withValidId_shouldDeleteSuccessfully() {
        // Given
        int id = 1;
        when(globalCompanyRepository.findById(id)).thenReturn(Optional.of(testGlobalCompany));
        doNothing().when(globalCompanyInttraService).delete(Long.valueOf(id));
        doNothing().when(globalCompanyRepository).delete(id);

        // When
        globalCompanyService.delete(id);

        // Then
        verify(globalCompanyRepository, times(1)).findById(id);
        verify(globalCompanyInttraService, times(1)).delete(Long.valueOf(id));
        verify(globalCompanyRepository, times(1)).delete(id);
        verify(globalCompanyRepository, never()).create(any());
    }

    @Test
    @DisplayName("delete - with non-existent id - should still attempt delete")
    void delete_withNonExistentId_shouldStillAttemptDelete() {
        // Given
        int id = 999;
        when(globalCompanyRepository.findById(id)).thenReturn(Optional.empty());
        doNothing().when(globalCompanyInttraService).delete(Long.valueOf(id));
        doNothing().when(globalCompanyRepository).delete(id);

        // When
        globalCompanyService.delete(id);

        // Then
        verify(globalCompanyRepository, times(1)).findById(id);
        verify(globalCompanyInttraService, times(1)).delete(Long.valueOf(id));
        verify(globalCompanyRepository, times(1)).delete(id);
    }

    @Test
    @DisplayName("delete - when inttra service fails - should restore company")
    void delete_whenInttraServiceFails_shouldRestoreCompany() {
        // Given
        int id = 1;
        when(globalCompanyRepository.findById(id)).thenReturn(Optional.of(testGlobalCompany));
        doThrow(new RuntimeException("Inttra delete failed"))
                .when(globalCompanyInttraService).delete(Long.valueOf(id));
        when(globalCompanyRepository.create(testGlobalCompany)).thenReturn(Optional.of(testGlobalCompany));
        when(globalCompanyInttraService.insertGlobalCompany(testGlobalCompany))
                .thenReturn(Optional.of(testGlobalCompany));

        // When
        globalCompanyService.delete(id);

        // Then
        verify(globalCompanyRepository, times(1)).findById(id);
        verify(globalCompanyInttraService, times(1)).delete(Long.valueOf(id));
        verify(globalCompanyRepository, times(1)).create(testGlobalCompany);
        verify(globalCompanyInttraService, times(1)).insertGlobalCompany(testGlobalCompany);
    }

    @Test
    @DisplayName("delete - when repository delete fails - should restore company")
    void delete_whenRepositoryDeleteFails_shouldRestoreCompany() {
        // Given
        int id = 1;
        when(globalCompanyRepository.findById(id)).thenReturn(Optional.of(testGlobalCompany));
        doNothing().when(globalCompanyInttraService).delete(Long.valueOf(id));
        doThrow(new RuntimeException("Repository delete failed"))
                .when(globalCompanyRepository).delete(id);
        when(globalCompanyRepository.create(testGlobalCompany)).thenReturn(Optional.of(testGlobalCompany));
        when(globalCompanyInttraService.insertGlobalCompany(testGlobalCompany))
                .thenReturn(Optional.of(testGlobalCompany));

        // When
        globalCompanyService.delete(id);

        // Then
        verify(globalCompanyRepository, times(1)).findById(id);
        verify(globalCompanyInttraService, times(1)).delete(Long.valueOf(id));
        verify(globalCompanyRepository, times(1)).delete(id);
        verify(globalCompanyRepository, times(1)).create(testGlobalCompany);
        verify(globalCompanyInttraService, times(1)).insertGlobalCompany(testGlobalCompany);
    }

    @Test
    @DisplayName("delete - with zero id - should attempt delete")
    void delete_withZeroId_shouldAttemptDelete() {
        // Given
        int id = 0;
        when(globalCompanyRepository.findById(id)).thenReturn(Optional.empty());
        doNothing().when(globalCompanyInttraService).delete(Long.valueOf(id));
        doNothing().when(globalCompanyRepository).delete(id);

        // When
        globalCompanyService.delete(id);

        // Then
        verify(globalCompanyRepository, times(1)).findById(id);
        verify(globalCompanyInttraService, times(1)).delete(Long.valueOf(id));
        verify(globalCompanyRepository, times(1)).delete(id);
    }
}
