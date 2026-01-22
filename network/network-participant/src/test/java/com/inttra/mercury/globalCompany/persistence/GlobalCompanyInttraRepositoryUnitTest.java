package com.inttra.mercury.globalcompany.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.globalcompany.model.GlobalCompany;

/**
 * Unit tests for GlobalCompanyInttraRepository
 */
@ExtendWith(MockitoExtension.class)
class GlobalCompanyInttraRepositoryUnitTest {

    @Mock
    private InttraGlobalCompanyMapper inttraGlobalCompanyMapper;

    @InjectMocks
    private GlobalCompanyInttraRepository uut;

    private GlobalCompany testCompany;

    @BeforeEach
    void setUp() {
        testCompany = new GlobalCompany();
        testCompany.setId(1);
        testCompany.setGlobalCompanyName("Test Company");
    }

    // ========== Tests for findByName ==========

    @Test
    void findByName_withValidName_returnsCompany() {
        // Given
        String name = "Test Company";
        when(inttraGlobalCompanyMapper.getGlobalCompanyByName(name)).thenReturn(testCompany);

        // When
        Optional<GlobalCompany> result = uut.findByName(name);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompany.getGlobalCompanyName(), result.get().getGlobalCompanyName());
        verify(inttraGlobalCompanyMapper, times(1)).getGlobalCompanyByName(name);
    }

    @Test
    void findByName_withNonExistentName_returnsEmpty() {
        // Given
        String name = "Non Existent";
        when(inttraGlobalCompanyMapper.getGlobalCompanyByName(name)).thenReturn(null);

        // When
        Optional<GlobalCompany> result = uut.findByName(name);

        // Then
        assertFalse(result.isPresent());
        verify(inttraGlobalCompanyMapper, times(1)).getGlobalCompanyByName(name);
    }

    @Test
    void findByName_withEmptyName_returnsEmpty() {
        // Given
        String name = "";
        when(inttraGlobalCompanyMapper.getGlobalCompanyByName(name)).thenReturn(null);

        // When
        Optional<GlobalCompany> result = uut.findByName(name);

        // Then
        assertFalse(result.isPresent());
        verify(inttraGlobalCompanyMapper, times(1)).getGlobalCompanyByName(name);
    }

    // ========== Tests for findById ==========

    @Test
    void findById_withValidId_returnsCompany() {
        // Given
        Long id = 1L;
        when(inttraGlobalCompanyMapper.getGlobalCompanyById(id)).thenReturn(testCompany);

        // When
        Optional<GlobalCompany> result = uut.findById(id);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompany.getId(), result.get().getId());
        verify(inttraGlobalCompanyMapper, times(1)).getGlobalCompanyById(id);
    }

    @Test
    void findById_withNonExistentId_returnsEmpty() {
        // Given
        Long id = 999L;
        when(inttraGlobalCompanyMapper.getGlobalCompanyById(id)).thenReturn(null);

        // When
        Optional<GlobalCompany> result = uut.findById(id);

        // Then
        assertFalse(result.isPresent());
        verify(inttraGlobalCompanyMapper, times(1)).getGlobalCompanyById(id);
    }

    @Test
    void findById_withZeroId_returnsEmpty() {
        // Given
        Long id = 0L;
        when(inttraGlobalCompanyMapper.getGlobalCompanyById(id)).thenReturn(null);

        // When
        Optional<GlobalCompany> result = uut.findById(id);

        // Then
        assertFalse(result.isPresent());
        verify(inttraGlobalCompanyMapper, times(1)).getGlobalCompanyById(id);
    }

    // ========== Tests for findCompanyById ==========

    @Test
    void findCompanyById_withValidId_returnsCount() {
        // Given
        int id = 100;
        when(inttraGlobalCompanyMapper.getCompanyById(100L)).thenReturn(1);

        // When
        int result = uut.findCompanyById(id);

        // Then
        assertEquals(1, result);
        verify(inttraGlobalCompanyMapper, times(1)).getCompanyById(100L);
    }

    @Test
    void findCompanyById_withNonExistentId_returnsZero() {
        // Given
        int id = 999;
        when(inttraGlobalCompanyMapper.getCompanyById(999L)).thenReturn(0);

        // When
        int result = uut.findCompanyById(id);

        // Then
        assertEquals(0, result);
        verify(inttraGlobalCompanyMapper, times(1)).getCompanyById(999L);
    }

    @Test
    void findCompanyById_withZeroId_returnsZero() {
        // Given
        int id = 0;
        when(inttraGlobalCompanyMapper.getCompanyById(0L)).thenReturn(0);

        // When
        int result = uut.findCompanyById(id);

        // Then
        assertEquals(0, result);
        verify(inttraGlobalCompanyMapper, times(1)).getCompanyById(0L);
    }

    // ========== Tests for create ==========

    @Test
    void create_withValidCompany_createsAndReturns() {
        // Given
        doNothing().when(inttraGlobalCompanyMapper).insertGlobalCompany(testCompany);
        when(inttraGlobalCompanyMapper.getGlobalCompanyById(Long.valueOf(testCompany.getId()))).thenReturn(testCompany);

        // When
        Optional<GlobalCompany> result = uut.create(testCompany);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompany.getId(), result.get().getId());
        verify(inttraGlobalCompanyMapper, times(1)).insertGlobalCompany(testCompany);
        verify(inttraGlobalCompanyMapper, times(1)).getGlobalCompanyById(Long.valueOf(testCompany.getId()));
    }

    // ========== Tests for update ==========

    @Test
    void update_withValidCompany_updatesAndReturns() {
        // Given
        doNothing().when(inttraGlobalCompanyMapper).updateGlobalCompany(testCompany);
        when(inttraGlobalCompanyMapper.getGlobalCompanyByName("Test Company")).thenReturn(testCompany);

        // When
        Optional<GlobalCompany> result = uut.update(testCompany);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompany.getGlobalCompanyName(), result.get().getGlobalCompanyName());
        verify(inttraGlobalCompanyMapper, times(1)).updateGlobalCompany(testCompany);
        verify(inttraGlobalCompanyMapper, times(1)).getGlobalCompanyByName("Test Company");
    }

    // ========== Tests for delete ==========

    @Test
    void delete_withValidId_deletesSuccessfully() {
        // Given
        Long id = 1L;
        when(inttraGlobalCompanyMapper.deleteGlobalCompany(id)).thenReturn(1);

        // When
        uut.delete(id);

        // Then
        verify(inttraGlobalCompanyMapper, times(1)).deleteGlobalCompany(id);
    }

    @Test
    void delete_withNonExistentId_returnsZero() {
        // Given
        Long id = 999L;
        when(inttraGlobalCompanyMapper.deleteGlobalCompany(id)).thenReturn(0);

        // When
        uut.delete(id);

        // Then
        verify(inttraGlobalCompanyMapper, times(1)).deleteGlobalCompany(id);
    }

    @Test
    void delete_withZeroId_returnsZero() {
        // Given
        Long id = 0L;
        when(inttraGlobalCompanyMapper.deleteGlobalCompany(id)).thenReturn(0);

        // When
        uut.delete(id);

        // Then
        verify(inttraGlobalCompanyMapper, times(1)).deleteGlobalCompany(id);
    }

    // ========== Tests for updateMapping ==========

    @Test
    void updateMapping_withValidParticipant_updatesMapping() {
        // Given
        com.inttra.mercury.networkparticipant.model.NetworkParticipant participant = new com.inttra.mercury.networkparticipant.model.NetworkParticipant();
        participant.setId(1);
        participant.setGlobalId("2");
        participant.setInttraCompanyId(100);

        doNothing().when(inttraGlobalCompanyMapper).updateCompany(participant);

        // When
        uut.updateMapping(participant);

        // Then
        verify(inttraGlobalCompanyMapper, times(1)).updateCompany(participant);
    }

    @Test
    void updateMapping_withNullGlobalId_updatesMapping() {
        // Given
        com.inttra.mercury.networkparticipant.model.NetworkParticipant participant = new com.inttra.mercury.networkparticipant.model.NetworkParticipant();
        participant.setId(1);
        participant.setGlobalId(null);
        participant.setInttraCompanyId(100);

        doNothing().when(inttraGlobalCompanyMapper).updateCompany(participant);

        // When
        uut.updateMapping(participant);

        // Then
        verify(inttraGlobalCompanyMapper, times(1)).updateCompany(participant);
    }

    @Test
    void updateMapping_withZeroInttraCompanyId_updatesMapping() {
        // Given
        com.inttra.mercury.networkparticipant.model.NetworkParticipant participant = new com.inttra.mercury.networkparticipant.model.NetworkParticipant();
        participant.setId(1);
        participant.setGlobalId("2");
        participant.setInttraCompanyId(0);

        doNothing().when(inttraGlobalCompanyMapper).updateCompany(participant);

        // When
        uut.updateMapping(participant);

        // Then
        verify(inttraGlobalCompanyMapper, times(1)).updateCompany(participant);
    }
}
