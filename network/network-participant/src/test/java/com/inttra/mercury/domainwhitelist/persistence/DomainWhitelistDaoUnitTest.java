package com.inttra.mercury.domainwhitelist.persistence;

import com.inttra.mercury.domainwhitelist.model.CompanyDomainWhitelist;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DomainWhitelistDaoUnitTest {

    @Mock
    private DomainWhitelistMapper mapper;

    @InjectMocks
    private DomainWhitelistDao uut;

    private CompanyDomainWhitelist testDomain;

    @BeforeEach
    void setUp() {
        testDomain = new CompanyDomainWhitelist();
        testDomain.setId(1);
        testDomain.setInttraCompanyId(1000);
        testDomain.setDomain("example.com");
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    // ========== Tests for insertDomainWhiteList ==========

    @Test
    void insertDomainWhiteList_withValidDomain_returnsRowCount() {
        // Given
        when(mapper.insertDomainWhitelist(testDomain)).thenReturn(1);

        // When
        int result = uut.insertDomainWhiteList(testDomain);

        // Then
        assertEquals(1, result);
        verify(mapper, times(1)).insertDomainWhitelist(testDomain);
    }

    @Test
    void insertDomainWhiteList_withNullDomain_callsMapper() {
        // Given
        when(mapper.insertDomainWhitelist(null)).thenReturn(0);

        // When
        int result = uut.insertDomainWhiteList(null);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).insertDomainWhitelist(null);
    }

    @Test
    void insertDomainWhiteList_returnsZero_whenInsertFails() {
        // Given
        when(mapper.insertDomainWhitelist(testDomain)).thenReturn(0);

        // When
        int result = uut.insertDomainWhiteList(testDomain);

        // Then
        assertEquals(0, result);
        verify(mapper, times(1)).insertDomainWhitelist(testDomain);
    }

    // ========== Tests for getDomainsByInttraCompanyId ==========

    @Test
    void getDomainsByInttraCompanyId_withValidCompanyId_returnsList() {
        // Given
        int companyId = 1000;
        List<CompanyDomainWhitelist> expected = Arrays.asList(testDomain);
        when(mapper.getDomainsByInttraCompanyId(companyId)).thenReturn(expected);

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(companyId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testDomain, result.get(0));
        verify(mapper, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    @Test
    void getDomainsByInttraCompanyId_withNoResults_returnsEmptyList() {
        // Given
        int companyId = 9999;
        when(mapper.getDomainsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 1000, 9999})
    void getDomainsByInttraCompanyId_withVariousCompanyIds_callsMapper(int companyId) {
        // Given
        when(mapper.getDomainsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(companyId);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    @Test
    void getDomainsByInttraCompanyId_withMultipleResults_returnsAllDomains() {
        // Given
        int companyId = 1000;
        CompanyDomainWhitelist domain1 = new CompanyDomainWhitelist();
        domain1.setId(1);
        domain1.setDomain("example1.com");
        
        CompanyDomainWhitelist domain2 = new CompanyDomainWhitelist();
        domain2.setId(2);
        domain2.setDomain("example2.com");
        
        List<CompanyDomainWhitelist> expected = Arrays.asList(domain1, domain2);
        when(mapper.getDomainsByInttraCompanyId(companyId)).thenReturn(expected);

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(companyId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    // ========== Tests for getDomainById ==========

    @Test
    void getDomainById_withValidId_returnsDomain() {
        // Given
        int id = 1;
        when(mapper.getDomainById(id)).thenReturn(testDomain);

        // When
        CompanyDomainWhitelist result = uut.getDomainById(id);

        // Then
        assertNotNull(result);
        assertEquals(testDomain, result);
        verify(mapper, times(1)).getDomainById(id);
    }

    @Test
    void getDomainById_withInvalidId_returnsNull() {
        // Given
        int id = 9999;
        when(mapper.getDomainById(id)).thenReturn(null);

        // When
        CompanyDomainWhitelist result = uut.getDomainById(id);

        // Then
        assertNull(result);
        verify(mapper, times(1)).getDomainById(id);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 9999})
    void getDomainById_withVariousIds_callsMapper(int id) {
        // Given
        when(mapper.getDomainById(id)).thenReturn(null);

        // When
        CompanyDomainWhitelist result = uut.getDomainById(id);

        // Then
        verify(mapper, times(1)).getDomainById(id);
    }

    // ========== Tests for deleteDomainById ==========

    @Test
    void deleteDomainById_withValidId_callsMapper() {
        // Given
        int id = 1;
        doNothing().when(mapper).deleteDomainById(id);

        // When
        assertDoesNotThrow(() -> uut.deleteDomainById(id));

        // Then
        verify(mapper, times(1)).deleteDomainById(id);
    }

    @Test
    void deleteDomainById_withInvalidId_callsMapper() {
        // Given
        int id = 9999;
        doNothing().when(mapper).deleteDomainById(id);

        // When
        assertDoesNotThrow(() -> uut.deleteDomainById(id));

        // Then
        verify(mapper, times(1)).deleteDomainById(id);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 9999})
    void deleteDomainById_withVariousIds_callsMapper(int id) {
        // Given
        doNothing().when(mapper).deleteDomainById(id);

        // When
        assertDoesNotThrow(() -> uut.deleteDomainById(id));

        // Then
        verify(mapper, times(1)).deleteDomainById(id);
    }

    // ========== Tests for getDomainsByDomainName ==========

    @Test
    void getDomainsByDomainName_withValidDomain_returnsList() {
        // Given
        String domain = "example.com";
        List<CompanyDomainWhitelist> expected = Arrays.asList(testDomain);
        when(mapper.getDomainsByDomainName(domain)).thenReturn(expected);

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(domain);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testDomain, result.get(0));
        verify(mapper, times(1)).getDomainsByDomainName(domain);
    }

    @Test
    void getDomainsByDomainName_withNoResults_returnsEmptyList() {
        // Given
        String domain = "nonexistent.com";
        when(mapper.getDomainsByDomainName(domain)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(domain);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getDomainsByDomainName(domain);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test.com", " ", "null", "example.com", "subdomain.example.com"})
    void getDomainsByDomainName_withVariousDomains_callsMapper(String domain) {
        // Given
        when(mapper.getDomainsByDomainName(domain)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(domain);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).getDomainsByDomainName(domain);
    }

    @Test
    void getDomainsByDomainName_withNullDomain_callsMapper() {
        // Given
        when(mapper.getDomainsByDomainName(null)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(null);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).getDomainsByDomainName(null);
    }

    @Test
    void getDomainsByDomainName_withMultipleResults_returnsAllDomains() {
        // Given
        String domain = "example.com";
        CompanyDomainWhitelist domain1 = new CompanyDomainWhitelist();
        domain1.setId(1);
        domain1.setInttraCompanyId(1000);
        domain1.setDomain(domain);
        
        CompanyDomainWhitelist domain2 = new CompanyDomainWhitelist();
        domain2.setId(2);
        domain2.setInttraCompanyId(2000);
        domain2.setDomain(domain);
        
        List<CompanyDomainWhitelist> expected = Arrays.asList(domain1, domain2);
        when(mapper.getDomainsByDomainName(domain)).thenReturn(expected);

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(domain);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper, times(1)).getDomainsByDomainName(domain);
    }
}
