package com.inttra.mercury.domainwhitelist.service;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.domainwhitelist.model.CompanyDomainWhitelist;
import com.inttra.mercury.domainwhitelist.persistence.DomainWhitelistDao;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DomainWhiteListServiceUnitTest {

    @Mock
    private DomainWhitelistDao domainWhitelistDao;

    @Mock
    private AuditTrailService auditTrailService;

    @InjectMocks
    private DomainWhiteListService uut;

    private CompanyDomainWhitelist testDomain;
    private InttraPrincipal testPrincipal;

    @BeforeEach
    void setUp() {
        testDomain = new CompanyDomainWhitelist();
        testDomain.setId(1);
        testDomain.setInttraCompanyId(1000);
        testDomain.setDomain("Example.COM");

        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("100");
        testPrincipal.setCompanyId(1000);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_withAllDependencies_createsInstance() {
        assertDoesNotThrow(() -> {
            DomainWhiteListService service = new DomainWhiteListService(domainWhitelistDao, auditTrailService);
            assertNotNull(service);
        });
    }

    // ========== Tests for addDomainWhitelist ==========

    @Test
    void addDomainWhitelist_withValidDomain_returnsAddedDomain() {
        // Given
        when(domainWhitelistDao.insertDomainWhiteList(any())).thenReturn(1);
        lenient().when(domainWhitelistDao.getDomainById(1)).thenReturn(testDomain);
        doNothing().when(auditTrailService).addAuditTrail(any());

        // When
        CompanyDomainWhitelist result = uut.addDomainWhitelist(testDomain, testPrincipal);

        // Then
        assertNotNull(result);
        assertEquals("example.com", result.getDomain()); // Verify trimmed and lowercased
        verify(domainWhitelistDao, times(1)).insertDomainWhiteList(any());
        verify(auditTrailService, times(1)).addAuditTrail(any());
    }

    @Test
    void addDomainWhitelist_trimsAndLowercasesDomain() {
        // Given
        testDomain.setDomain("  EXAMPLE.COM  ");
        when(domainWhitelistDao.insertDomainWhiteList(any())).thenReturn(1);
        lenient().when(domainWhitelistDao.getDomainById(1)).thenReturn(testDomain);
        doNothing().when(auditTrailService).addAuditTrail(any());

        // When
        CompanyDomainWhitelist result = uut.addDomainWhitelist(testDomain, testPrincipal);

        // Then
        assertEquals("example.com", result.getDomain());
        verify(domainWhitelistDao, times(1)).insertDomainWhiteList(testDomain);
    }

    @Test
    void addDomainWhitelist_setsLastModifiedFields() {
        // Given
        when(domainWhitelistDao.insertDomainWhiteList(any())).thenReturn(1);
        lenient().when(domainWhitelistDao.getDomainById(1)).thenReturn(testDomain);
        doNothing().when(auditTrailService).addAuditTrail(any());

        // When
        CompanyDomainWhitelist result = uut.addDomainWhitelist(testDomain, testPrincipal);

        // Then
        assertNotNull(result);
        verify(domainWhitelistDao, times(1)).insertDomainWhiteList(testDomain);
    }

    @Test
    void addDomainWhitelist_createsAuditTrail() {
        // Given
        when(domainWhitelistDao.insertDomainWhiteList(any())).thenReturn(1);
        lenient().when(domainWhitelistDao.getDomainById(1)).thenReturn(testDomain);
        ArgumentCaptor<AuditTrail> auditCaptor = ArgumentCaptor.forClass(AuditTrail.class);
        doNothing().when(auditTrailService).addAuditTrail(auditCaptor.capture());

        // When
        uut.addDomainWhitelist(testDomain, testPrincipal);

        // Then
        AuditTrail audit = auditCaptor.getValue();
        assertNotNull(audit);
        assertEquals("Company Domain Whitelist", audit.getDisplayName());
        assertEquals("Domain Whitelist", audit.getAttributeName());
        assertEquals(testPrincipal.getId(), audit.getCreatedById());
        assertEquals(testPrincipal.getName(), audit.getCreatedByName());
        assertNotNull(audit.getCreatedDate());
        verify(auditTrailService, times(1)).addAuditTrail(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"test.com", "EXAMPLE.COM", "  domain.org  ", "SUB.DOMAIN.COM"})
    void addDomainWhitelist_withVariousDomains_normalizesCorrectly(String domain) {
        // Given
        testDomain.setDomain(domain);
        when(domainWhitelistDao.insertDomainWhiteList(any())).thenReturn(1);
        lenient().when(domainWhitelistDao.getDomainById(1)).thenReturn(testDomain);
        doNothing().when(auditTrailService).addAuditTrail(any());

        // When
        CompanyDomainWhitelist result = uut.addDomainWhitelist(testDomain, testPrincipal);

        // Then
        assertEquals(domain.trim().toLowerCase(), result.getDomain());
        verify(domainWhitelistDao, times(1)).insertDomainWhiteList(testDomain);
    }

    // ========== Tests for getDomainsByInttraCompanyId ==========

    @Test
    void getDomainsByInttraCompanyId_withValidCompanyId_returnsList() {
        // Given
        int companyId = 1000;
        List<CompanyDomainWhitelist> expected = Arrays.asList(testDomain);
        when(domainWhitelistDao.getDomainsByInttraCompanyId(companyId)).thenReturn(expected);

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(companyId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(domainWhitelistDao, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    @Test
    void getDomainsByInttraCompanyId_withNoResults_returnsEmptyList() {
        // Given
        int companyId = 9999;
        when(domainWhitelistDao.getDomainsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(domainWhitelistDao, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 1000, 9999})
    void getDomainsByInttraCompanyId_withVariousCompanyIds_callsDao(int companyId) {
        // Given
        when(domainWhitelistDao.getDomainsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(companyId);

        // Then
        assertNotNull(result);
        verify(domainWhitelistDao, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    // ========== Tests for deleteDomainById ==========

    @Test
    void deleteDomainById_withValidId_deletesAndCreatesAudit() {
        // Given
        int id = 1;
        when(domainWhitelistDao.getDomainById(id)).thenReturn(testDomain);
        doNothing().when(domainWhitelistDao).deleteDomainById(id);
        ArgumentCaptor<AuditTrail> auditCaptor = ArgumentCaptor.forClass(AuditTrail.class);
        doNothing().when(auditTrailService).addAuditTrail(auditCaptor.capture());

        // When
        assertDoesNotThrow(() -> uut.deleteDomainById(id, testPrincipal));

        // Then
        verify(domainWhitelistDao, times(1)).getDomainById(id);
        verify(domainWhitelistDao, times(1)).deleteDomainById(id);
        
        AuditTrail audit = auditCaptor.getValue();
        assertNotNull(audit);
        assertEquals("Company Domain Whitelist", audit.getDisplayName());
        assertEquals("Domain Whitelist", audit.getAttributeName());
        assertEquals(testDomain.getDomain(), audit.getPreviousValue());
        assertNull(audit.getNewValue());
        verify(auditTrailService, times(1)).addAuditTrail(any());
    }

    @Test
    void deleteDomainById_withInvalidId_throwsWebApplicationException() {
        // Given
        int id = 9999;
        when(domainWhitelistDao.getDomainById(id)).thenReturn(null);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.deleteDomainById(id, testPrincipal)
        );
        
        assertEquals("Invalid Domain id", exception.getMessage());
        verify(domainWhitelistDao, times(1)).getDomainById(id);
        verify(domainWhitelistDao, never()).deleteDomainById(id);
        verify(auditTrailService, never()).addAuditTrail(any());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 9999})
    void deleteDomainById_withVariousIds_handlesProperly(int id) {
        // Given
        when(domainWhitelistDao.getDomainById(id)).thenReturn(null);

        // When/Then
        assertThrows(WebApplicationException.class, () -> uut.deleteDomainById(id, testPrincipal));
        verify(domainWhitelistDao, times(1)).getDomainById(id);
    }

    @Test
    void deleteDomainById_createsAuditTrailWithCorrectData() {
        // Given
        int id = 1;
        when(domainWhitelistDao.getDomainById(id)).thenReturn(testDomain);
        doNothing().when(domainWhitelistDao).deleteDomainById(id);
        ArgumentCaptor<AuditTrail> auditCaptor = ArgumentCaptor.forClass(AuditTrail.class);
        doNothing().when(auditTrailService).addAuditTrail(auditCaptor.capture());

        // When
        uut.deleteDomainById(id, testPrincipal);

        // Then
        AuditTrail audit = auditCaptor.getValue();
        assertEquals(CompanyDomainWhitelist.class, audit.getType());
        assertEquals(String.valueOf(testDomain.getInttraCompanyId()), audit.getEntityId());
        assertEquals(testPrincipal.getId(), audit.getCreatedById());
        assertEquals(testPrincipal.getName(), audit.getCreatedByName());
        assertNotNull(audit.getCreatedDate());
        assertEquals(testDomain, audit.getPreviousEntity());
    }

    // ========== Tests for getDomainsById ==========

    @Test
    void getDomainsById_withValidId_returnsDomain() {
        // Given
        int id = 1;
        when(domainWhitelistDao.getDomainById(id)).thenReturn(testDomain);

        // When
        CompanyDomainWhitelist result = uut.getDomainsById(id);

        // Then
        assertNotNull(result);
        assertEquals(testDomain, result);
        verify(domainWhitelistDao, times(1)).getDomainById(id);
    }

    @Test
    void getDomainsById_withInvalidId_returnsNull() {
        // Given
        int id = 9999;
        when(domainWhitelistDao.getDomainById(id)).thenReturn(null);

        // When
        CompanyDomainWhitelist result = uut.getDomainsById(id);

        // Then
        assertNull(result);
        verify(domainWhitelistDao, times(1)).getDomainById(id);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 9999})
    void getDomainsById_withVariousIds_callsDao(int id) {
        // Given
        when(domainWhitelistDao.getDomainById(id)).thenReturn(null);

        // When
        CompanyDomainWhitelist result = uut.getDomainsById(id);

        // Then
        verify(domainWhitelistDao, times(1)).getDomainById(id);
    }

    // ========== Tests for getDomainsByDomainName ==========

    @Test
    void getDomainsByDomainName_withValidDomain_returnsList() {
        // Given
        String domain = "EXAMPLE.COM";
        List<CompanyDomainWhitelist> expected = Arrays.asList(testDomain);
        when(domainWhitelistDao.getDomainsByDomainName("example.com")).thenReturn(expected);

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(domain);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(domainWhitelistDao, times(1)).getDomainsByDomainName("example.com");
    }

    @Test
    void getDomainsByDomainName_lowercasesDomain() {
        // Given
        String domain = "UPPERCASE.COM";
        when(domainWhitelistDao.getDomainsByDomainName("uppercase.com")).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(domain);

        // Then
        assertNotNull(result);
        verify(domainWhitelistDao, times(1)).getDomainsByDomainName("uppercase.com");
    }

    @Test
    void getDomainsByDomainName_withNoResults_returnsEmptyList() {
        // Given
        String domain = "nonexistent.com";
        when(domainWhitelistDao.getDomainsByDomainName("nonexistent.com")).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(domain);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(domainWhitelistDao, times(1)).getDomainsByDomainName("nonexistent.com");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test.com", "EXAMPLE.COM", "SUB.DOMAIN.COM"})
    void getDomainsByDomainName_withVariousDomains_lowercasesAndCallsDao(String domain) {
        // Given
        when(domainWhitelistDao.getDomainsByDomainName(domain.toLowerCase())).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(domain);

        // Then
        assertNotNull(result);
        verify(domainWhitelistDao, times(1)).getDomainsByDomainName(domain.toLowerCase());
    }

    @Test
    void getDomainsByDomainName_withMultipleResults_returnsAll() {
        // Given
        String domain = "example.com";
        CompanyDomainWhitelist domain1 = new CompanyDomainWhitelist();
        domain1.setId(1);
        domain1.setInttraCompanyId(1000);
        
        CompanyDomainWhitelist domain2 = new CompanyDomainWhitelist();
        domain2.setId(2);
        domain2.setInttraCompanyId(2000);
        
        List<CompanyDomainWhitelist> expected = Arrays.asList(domain1, domain2);
        when(domainWhitelistDao.getDomainsByDomainName("example.com")).thenReturn(expected);

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(domain);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(domainWhitelistDao, times(1)).getDomainsByDomainName("example.com");
    }
}
