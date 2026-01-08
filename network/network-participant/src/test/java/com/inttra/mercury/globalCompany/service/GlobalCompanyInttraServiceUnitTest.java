package com.inttra.mercury.globalcompany.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyInttraRepository;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

/**
 * Unit tests for GlobalCompanyInttraService
 */
@ExtendWith(MockitoExtension.class)
class GlobalCompanyInttraServiceUnitTest {

    @Mock
    private GlobalCompanyInttraRepository globalCompanyInttraRepository;

    @InjectMocks
    private GlobalCompanyInttraService uut;

    private GlobalCompany testCompany;

    @BeforeEach
    void setUp() {
        testCompany = new GlobalCompany();
        testCompany.setId(1);
        testCompany.setGlobalCompanyName("Test Company");
    }

    // ========== Tests for insertGlobalCompany ==========

    @Test
    void insertGlobalCompany_withNewCompany_insertsSuccessfully() {
        // Given
        when(globalCompanyInttraRepository.findByName("Test Company")).thenReturn(Optional.empty());
        when(globalCompanyInttraRepository.create(testCompany)).thenReturn(Optional.of(testCompany));

        // When
        Optional<GlobalCompany> result = uut.insertGlobalCompany(testCompany);

        // Then
        assertTrue(result.isPresent());
        verify(globalCompanyInttraRepository, times(1)).findByName("Test Company");
        verify(globalCompanyInttraRepository, times(1)).create(testCompany);
        
        ArgumentCaptor<GlobalCompany> captor = ArgumentCaptor.forClass(GlobalCompany.class);
        verify(globalCompanyInttraRepository).create(captor.capture());
        assertNotNull(captor.getValue().getCreatedDate());
    }

    @Test
    void insertGlobalCompany_withExistingCompany_returnsExisting() {
        // Given
        when(globalCompanyInttraRepository.findByName("Test Company")).thenReturn(Optional.of(testCompany));

        // When
        Optional<GlobalCompany> result = uut.insertGlobalCompany(testCompany);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompany.getId(), result.get().getId());
        verify(globalCompanyInttraRepository, times(1)).findByName("Test Company");
        verify(globalCompanyInttraRepository, never()).create(any());
    }

    // ========== Tests for update ==========

    @Test
    void update_withValidCompany_updatesSuccessfully() {
        // Given
        when(globalCompanyInttraRepository.findById(1L)).thenReturn(Optional.of(testCompany));
        when(globalCompanyInttraRepository.update(testCompany)).thenReturn(Optional.of(testCompany));

        // When
        Optional<GlobalCompany> result = uut.update(testCompany);

        // Then
        assertTrue(result.isPresent());
        verify(globalCompanyInttraRepository, times(1)).findById(1L);
        verify(globalCompanyInttraRepository, times(1)).update(testCompany);
        
        ArgumentCaptor<GlobalCompany> captor = ArgumentCaptor.forClass(GlobalCompany.class);
        verify(globalCompanyInttraRepository).update(captor.capture());
        assertNotNull(captor.getValue().getLastModifiedDate());
    }

    @Test
    void update_withNonExistentCompany_throwsException() {
        // Given
        when(globalCompanyInttraRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(Exception.class, () -> {
            uut.update(testCompany);
        });

        verify(globalCompanyInttraRepository, times(1)).findById(1L);
        verify(globalCompanyInttraRepository, never()).update(any());
    }

    // ========== Tests for delete ==========

    @Test
    void delete_withExistingCompany_deletesSuccessfully() {
        // Given
        Long id = 1L;
        when(globalCompanyInttraRepository.findById(id)).thenReturn(Optional.of(testCompany));
        doNothing().when(globalCompanyInttraRepository).delete(id);

        // When
        uut.delete(id);

        // Then
        verify(globalCompanyInttraRepository, times(1)).findById(id);
        verify(globalCompanyInttraRepository, times(1)).delete(id);
    }

    @Test
    void delete_withNonExistentCompany_doesNotDelete() {
        // Given
        Long id = 999L;
        when(globalCompanyInttraRepository.findById(id)).thenReturn(Optional.empty());

        // When
        uut.delete(id);

        // Then
        verify(globalCompanyInttraRepository, times(1)).findById(id);
        verify(globalCompanyInttraRepository, never()).delete(anyLong());
    }

    @Test
    void delete_withNullId_doesNotThrowException() {
        // Given
        Long id = null;
        when(globalCompanyInttraRepository.findById(id)).thenReturn(Optional.empty());

        // When
        uut.delete(id);

        // Then
        verify(globalCompanyInttraRepository, times(1)).findById(id);
        verify(globalCompanyInttraRepository, never()).delete(anyLong());
    }

    // ========== Tests for mapGlobalCompany ==========

    @Test
    void mapGlobalCompany_withValidParticipant_mapsSuccessfully() {
        // Given
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(1);
        participant.setInttraCompanyId(100);

        when(globalCompanyInttraRepository.findCompanyById(100)).thenReturn(1);
        doNothing().when(globalCompanyInttraRepository).updateMapping(participant);

        // When
        uut.mapGlobalCompany(participant);

        // Then
        verify(globalCompanyInttraRepository, times(1)).findCompanyById(100);
        verify(globalCompanyInttraRepository, times(1)).updateMapping(participant);
    }

    @Test
    void mapGlobalCompany_withNonExistentCompany_doesNotMap() {
        // Given
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(1);
        participant.setInttraCompanyId(999);

        when(globalCompanyInttraRepository.findCompanyById(999)).thenReturn(0);

        // When & Then
        assertThrows(Exception.class, () -> {
            uut.mapGlobalCompany(participant);
        });

        verify(globalCompanyInttraRepository, times(1)).findCompanyById(999);
        verify(globalCompanyInttraRepository, never()).updateMapping(any());
    }

    @Test
    void mapGlobalCompany_withZeroInttraCompanyId_doesNotMap() {
        // Given
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(1);
        participant.setInttraCompanyId(0);

        when(globalCompanyInttraRepository.findCompanyById(0)).thenReturn(0);

        // When & Then
        assertThrows(Exception.class, () -> {
            uut.mapGlobalCompany(participant);
        });

        verify(globalCompanyInttraRepository, times(1)).findCompanyById(0);
        verify(globalCompanyInttraRepository, never()).updateMapping(any());
    }

    @Test
    void mapGlobalCompany_withNegativeInttraCompanyId_doesNotMap() {
        // Given
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(1);
        participant.setInttraCompanyId(-1);

        when(globalCompanyInttraRepository.findCompanyById(-1)).thenReturn(0);

        // When & Then
        assertThrows(Exception.class, () -> {
            uut.mapGlobalCompany(participant);
        });

        verify(globalCompanyInttraRepository, times(1)).findCompanyById(-1);
        verify(globalCompanyInttraRepository, never()).updateMapping(any());
    }
}
