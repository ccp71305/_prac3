package com.inttra.mercury.globalcompany.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.globalcompany.model.GlobalCompany;

/**
 * Unit tests for GlobalCompanyRepository
 */
@ExtendWith(MockitoExtension.class)
class GlobalCompanyRepositoryUnitTest {

    @Mock
    private GlobalCompanyMapper globalCompanyMapper;

    @Mock
    private GlobalCompanyReadOnlyMapper globalCompanyReadOnlyMapper;

    @InjectMocks
    private GlobalCompanyRepository uut;

    private GlobalCompany testCompany;

    @BeforeEach
    void setUp() {
        testCompany = new GlobalCompany();
        testCompany.setId(1);
        testCompany.setGlobalCompanyName("Test Company");
    }

    // ========== Tests for search ==========

    @Test
    void search_withValidName_returnsCompanies() {
        // Given
        String name = "Test";
        List<GlobalCompany> companies = Arrays.asList(testCompany);
        when(globalCompanyReadOnlyMapper.search(name)).thenReturn(companies);

        // When
        List<GlobalCompany> result = uut.search(name);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testCompany.getId(), result.get(0).getId());
        verify(globalCompanyReadOnlyMapper, times(1)).search(name);
    }

    @Test
    void search_withNullResult_returnsEmptyList() {
        // Given
        String name = "Test";
        when(globalCompanyReadOnlyMapper.search(name)).thenReturn(null);

        // When
        List<GlobalCompany> result = uut.search(name);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(globalCompanyReadOnlyMapper, times(1)).search(name);
    }

    @Test
    void search_withEmptyName_returnsCompanies() {
        // Given
        String name = "";
        List<GlobalCompany> companies = Arrays.asList(testCompany);
        when(globalCompanyReadOnlyMapper.search(name)).thenReturn(companies);

        // When
        List<GlobalCompany> result = uut.search(name);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(globalCompanyReadOnlyMapper, times(1)).search(name);
    }

    @Test
    void search_withMultipleResults_returnsAllCompanies() {
        // Given
        String name = "Company";
        GlobalCompany company2 = new GlobalCompany();
        company2.setId(2);
        company2.setGlobalCompanyName("Another Company");
        List<GlobalCompany> companies = Arrays.asList(testCompany, company2);
        when(globalCompanyReadOnlyMapper.search(name)).thenReturn(companies);

        // When
        List<GlobalCompany> result = uut.search(name);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(globalCompanyReadOnlyMapper, times(1)).search(name);
    }

    // ========== Tests for findById ==========

    @Test
    void findById_withValidId_returnsCompany() {
        // Given
        int id = 1;
        when(globalCompanyMapper.findById(id)).thenReturn(testCompany);

        // When
        Optional<GlobalCompany> result = uut.findById(id);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompany.getId(), result.get().getId());
        verify(globalCompanyMapper, times(1)).findById(id);
    }

    @Test
    void findById_withNonExistentId_returnsEmpty() {
        // Given
        int id = 999;
        when(globalCompanyMapper.findById(id)).thenReturn(null);

        // When
        Optional<GlobalCompany> result = uut.findById(id);

        // Then
        assertFalse(result.isPresent());
        verify(globalCompanyMapper, times(1)).findById(id);
    }

    @Test
    void findById_withZeroId_returnsEmpty() {
        // Given
        int id = 0;
        when(globalCompanyMapper.findById(id)).thenReturn(null);

        // When
        Optional<GlobalCompany> result = uut.findById(id);

        // Then
        assertFalse(result.isPresent());
        verify(globalCompanyMapper, times(1)).findById(id);
    }

    // ========== Tests for create ==========

    @Test
    void create_withValidCompany_createsAndReturns() {
        // Given
        when(globalCompanyMapper.create(testCompany)).thenReturn(1);
        when(globalCompanyMapper.findById(testCompany.getId())).thenReturn(testCompany);

        // When
        Optional<GlobalCompany> result = uut.create(testCompany);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompany.getId(), result.get().getId());
        verify(globalCompanyMapper, times(1)).create(testCompany);
        verify(globalCompanyMapper, times(1)).findById(testCompany.getId());
    }

    // ========== Tests for update ==========

    @Test
    void update_withValidCompany_updatesAndReturns() {
        // Given
        when(globalCompanyMapper.update(testCompany)).thenReturn(1);
        when(globalCompanyMapper.findById(1)).thenReturn(testCompany);

        // When
        Optional<GlobalCompany> result = uut.update(testCompany);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompany.getId(), result.get().getId());
        verify(globalCompanyMapper, times(1)).update(testCompany);
        verify(globalCompanyMapper, times(1)).findById(1);
    }

    // ========== Tests for delete ==========

    @Test
    void delete_withValidId_deletesSuccessfully() {
        // Given
        int id = 1;
        when(globalCompanyMapper.delete(id)).thenReturn(1);

        // When
        uut.delete(id);

        // Then
        verify(globalCompanyMapper, times(1)).delete(id);
    }

    @Test
    void delete_withNonExistentId_deletesAnyway() {
        // Given
        int id = 999;
        when(globalCompanyMapper.delete(id)).thenReturn(0);

        // When
        uut.delete(id);

        // Then
        verify(globalCompanyMapper, times(1)).delete(id);
    }

    @Test
    void delete_withZeroId_deletesAnyway() {
        // Given
        int id = 0;
        when(globalCompanyMapper.delete(id)).thenReturn(0);

        // When
        uut.delete(id);

        // Then
        verify(globalCompanyMapper, times(1)).delete(id);
    }

    // ========== Tests for findByName ==========

    @Test
    void findByName_withValidName_returnsCompany() {
        // Given
        String name = "Test Company";
        when(globalCompanyReadOnlyMapper.findByName(name)).thenReturn(testCompany);

        // When
        Optional<GlobalCompany> result = uut.findByName(name);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testCompany.getId(), result.get().getId());
        verify(globalCompanyReadOnlyMapper, times(1)).findByName(name);
    }

    @Test
    void findByName_withNonExistentName_returnsEmpty() {
        // Given
        String name = "Non Existent";
        when(globalCompanyReadOnlyMapper.findByName(name)).thenReturn(null);

        // When
        Optional<GlobalCompany> result = uut.findByName(name);

        // Then
        assertFalse(result.isPresent());
        verify(globalCompanyReadOnlyMapper, times(1)).findByName(name);
    }

    @Test
    void findByName_withEmptyName_returnsEmpty() {
        // Given
        String name = "";
        when(globalCompanyReadOnlyMapper.findByName(name)).thenReturn(null);

        // When
        Optional<GlobalCompany> result = uut.findByName(name);

        // Then
        assertFalse(result.isPresent());
        verify(globalCompanyReadOnlyMapper, times(1)).findByName(name);
    }

    @Test
    void findByName_withNullName_returnsEmpty() {
        // Given
        String name = null;
        when(globalCompanyReadOnlyMapper.findByName(name)).thenReturn(null);

        // When
        Optional<GlobalCompany> result = uut.findByName(name);

        // Then
        assertFalse(result.isPresent());
        verify(globalCompanyReadOnlyMapper, times(1)).findByName(name);
    }
}
