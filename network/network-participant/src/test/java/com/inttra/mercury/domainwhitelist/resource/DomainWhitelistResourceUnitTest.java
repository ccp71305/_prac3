package com.inttra.mercury.domainwhitelist.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.domainwhitelist.model.CompanyDomainWhitelist;
import com.inttra.mercury.domainwhitelist.service.DomainWhiteListService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DomainWhitelistResourceUnitTest {

    @Mock
    private DomainWhiteListService domainWhiteListService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private DomainWhitelistResource uut;

    private InttraPrincipal testPrincipal;
    private InttraPrincipal nonInttraPrincipal;
    private CompanyDomainWhitelist testDomain;

    @BeforeEach
    void setUp() {
        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("100");
        testPrincipal.setCompanyId(1000); // INTTRA company ID

        nonInttraPrincipal = new InttraPrincipal();
        nonInttraPrincipal.setId("200");
        nonInttraPrincipal.setCompanyId(2000); // Non-INTTRA company ID

        testDomain = new CompanyDomainWhitelist();
        testDomain.setId(1);
        testDomain.setInttraCompanyId(1000);
        testDomain.setDomain("example.com");
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_withService_createsInstance() {
        assertDoesNotThrow(() -> {
            DomainWhitelistResource resource = new DomainWhitelistResource(domainWhiteListService);
            assertNotNull(resource);
        });
    }

    // ========== Tests for addDomainWhitelist ==========

    @Test
    void addDomainWhitelist_withValidRequest_returnsAddedDomain() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.addDomainWhitelist(testDomain, testPrincipal)).thenReturn(testDomain);

        // When
        CompanyDomainWhitelist result = uut.addDomainWhitelist(securityContext, testDomain);

        // Then
        assertNotNull(result);
        assertEquals(testDomain, result);
        verify(domainWhiteListService, times(1)).addDomainWhitelist(testDomain, testPrincipal);
    }

    @Test
    void addDomainWhitelist_withNonIntraUser_throwsForbidden() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(nonInttraPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.addDomainWhitelist(securityContext, testDomain)
        );
        
        assertEquals(403, exception.getResponse().getStatus());
        verify(domainWhiteListService, never()).addDomainWhitelist(any(), any());
    }

    @Test
    void addDomainWhitelist_withBlankDomain_throwsBadRequest() {
        // Given
        testDomain.setDomain("");
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.addDomainWhitelist(securityContext, testDomain)
        );
        
        assertTrue(exception.getMessage().contains("mandatory fields"));
        verify(domainWhiteListService, never()).addDomainWhitelist(any(), any());
    }

    @Test
    void addDomainWhitelist_withZeroCompanyId_throwsBadRequest() {
        // Given
        testDomain.setInttraCompanyId(0);
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.addDomainWhitelist(securityContext, testDomain)
        );
        
        assertTrue(exception.getMessage().contains("mandatory fields"));
        verify(domainWhiteListService, never()).addDomainWhitelist(any(), any());
    }

    @Test
    void addDomainWhitelist_withNoDotInDomain_throwsBadRequest() {
        // Given
        testDomain.setDomain("nodotdomain");
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.addDomainWhitelist(securityContext, testDomain)
        );
        
        assertTrue(exception.getMessage().contains("Invalid Domain"));
        verify(domainWhiteListService, never()).addDomainWhitelist(any(), any());
    }

    @Test
    void addDomainWhitelist_withDomainStartingWithDot_throwsBadRequest() {
        // Given
        testDomain.setDomain(".example.com");
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.addDomainWhitelist(securityContext, testDomain)
        );
        
        assertTrue(exception.getMessage().contains("Invalid Domain"));
        verify(domainWhiteListService, never()).addDomainWhitelist(any(), any());
    }

    @Test
    void addDomainWhitelist_withDomainEndingWithDot_throwsBadRequest() {
        // Given
        testDomain.setDomain("example.com.");
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.addDomainWhitelist(securityContext, testDomain)
        );
        
        assertTrue(exception.getMessage().contains("Invalid Domain"));
        verify(domainWhiteListService, never()).addDomainWhitelist(any(), any());
    }

    @Test
    void addDomainWhitelist_withOnlyDots_throwsBadRequest() {
        // Given
        testDomain.setDomain("...");
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.addDomainWhitelist(securityContext, testDomain)
        );
        
        assertTrue(exception.getMessage().contains("Invalid Domain"));
        verify(domainWhiteListService, never()).addDomainWhitelist(any(), any());
    }

    @Test

    void addDomainWhitelist_withDuplicateEntry_throwsBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        SQLIntegrityConstraintViolationException sqlException = new SQLIntegrityConstraintViolationException("Duplicate entry");
        when(domainWhiteListService.addDomainWhitelist(testDomain, testPrincipal))
                .thenThrow(new RuntimeException("Duplicate entry 'example.com' for key", sqlException));

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.addDomainWhitelist(securityContext, testDomain)
        );
        
        assertTrue(exception.getMessage().contains("already whitelisted"));
        verify(domainWhiteListService, times(1)).addDomainWhitelist(testDomain, testPrincipal);
    }

    @Test
    void addDomainWhitelist_withInvalidCompanyId_throwsBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        SQLIntegrityConstraintViolationException sqlException = new SQLIntegrityConstraintViolationException("FK violation");
        when(domainWhiteListService.addDomainWhitelist(testDomain, testPrincipal))
                .thenThrow(new RuntimeException("foreign key constraint fails", sqlException));

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.addDomainWhitelist(securityContext, testDomain)
        );
        
        assertTrue(exception.getMessage().contains("Invalid Company ID"));
        verify(domainWhiteListService, times(1)).addDomainWhitelist(testDomain, testPrincipal);
    }

    @ParameterizedTest
    @ValueSource(strings = {"example.com", "subdomain.example.com", "test.co.uk", "long-domain-name.org"})
    void addDomainWhitelist_withValidDomains_succeeds(String domain) {
        // Given
        testDomain.setDomain(domain);
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.addDomainWhitelist(testDomain, testPrincipal)).thenReturn(testDomain);

        // When
        CompanyDomainWhitelist result = uut.addDomainWhitelist(securityContext, testDomain);

        // Then
        assertNotNull(result);
        verify(domainWhiteListService, times(1)).addDomainWhitelist(testDomain, testPrincipal);
    }

    // ========== Tests for getDomainsByInttraCompanyId ==========

    @Test
    void getDomainsByInttraCompanyId_withValidCompanyId_returnsList() {
        // Given
        int companyId = 1000;
        List<CompanyDomainWhitelist> expected = Arrays.asList(testDomain);
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.getDomainsByInttraCompanyId(companyId)).thenReturn(expected);

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(securityContext, companyId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(domainWhiteListService, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    @Test
    void getDomainsByInttraCompanyId_withNonIntraUser_throwsForbidden() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(nonInttraPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.getDomainsByInttraCompanyId(securityContext, 1000)
        );
        
        assertEquals(403, exception.getResponse().getStatus());
        verify(domainWhiteListService, never()).getDomainsByInttraCompanyId(anyInt());
    }

    @Test
    void getDomainsByInttraCompanyId_withNoResults_returnsEmptyList() {
        // Given
        int companyId = 9999;
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.getDomainsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(securityContext, companyId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(domainWhiteListService, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 1000, 9999})
    void getDomainsByInttraCompanyId_withVariousCompanyIds_callsService(int companyId) {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.getDomainsByInttraCompanyId(companyId)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByInttraCompanyId(securityContext, companyId);

        // Then
        assertNotNull(result);
        verify(domainWhiteListService, times(1)).getDomainsByInttraCompanyId(companyId);
    }

    // ========== Tests for getDomainsById ==========

    @Test
    void getDomainsById_withValidId_returnsDomain() {
        // Given
        int id = 1;
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.getDomainsById(id)).thenReturn(testDomain);

        // When
        CompanyDomainWhitelist result = uut.getDomainsById(securityContext, id);

        // Then
        assertNotNull(result);
        assertEquals(testDomain, result);
        verify(domainWhiteListService, times(1)).getDomainsById(id);
    }

    @Test
    void getDomainsById_withNonIntraUser_throwsForbidden() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(nonInttraPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.getDomainsById(securityContext, 1)
        );
        
        assertEquals(403, exception.getResponse().getStatus());
        verify(domainWhiteListService, never()).getDomainsById(anyInt());
    }

    @Test
    void getDomainsById_withInvalidId_returnsNull() {
        // Given
        int id = 9999;
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.getDomainsById(id)).thenReturn(null);

        // When
        CompanyDomainWhitelist result = uut.getDomainsById(securityContext, id);

        // Then
        assertNull(result);
        verify(domainWhiteListService, times(1)).getDomainsById(id);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 9999})
    void getDomainsById_withVariousIds_callsService(int id) {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.getDomainsById(id)).thenReturn(null);

        // When
        CompanyDomainWhitelist result = uut.getDomainsById(securityContext, id);

        // Then
        verify(domainWhiteListService, times(1)).getDomainsById(id);
    }

    // ========== Tests for getDomainsByDomainName ==========

    @Test
    void getDomainsByDomainName_withValidDomain_returnsList() {
        // Given
        String domain = "example.com";
        List<CompanyDomainWhitelist> expected = Arrays.asList(testDomain);
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.getDomainsByDomainName(domain)).thenReturn(expected);

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(securityContext, domain);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(domainWhiteListService, times(1)).getDomainsByDomainName(domain);
    }

    @Test
    void getDomainsByDomainName_withNonIntraUser_throwsForbidden() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(nonInttraPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.getDomainsByDomainName(securityContext, "example.com")
        );
        
        assertEquals(403, exception.getResponse().getStatus());
        verify(domainWhiteListService, never()).getDomainsByDomainName(anyString());
    }

    @Test
    void getDomainsByDomainName_withBlankDomain_throwsBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.getDomainsByDomainName(securityContext, "")
        );
        
        assertTrue(exception.getMessage().contains("Invalid Domain"));
        verify(domainWhiteListService, never()).getDomainsByDomainName(anyString());
    }

    @Test
    void getDomainsByDomainName_withNullDomain_throwsBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.getDomainsByDomainName(securityContext, null)
        );
        
        assertTrue(exception.getMessage().contains("Invalid Domain"));
        verify(domainWhiteListService, never()).getDomainsByDomainName(anyString());
    }

    @Test
    void getDomainsByDomainName_withWhitespaceDomain_throwsBadRequest() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.getDomainsByDomainName(securityContext, "   ")
        );
        
        assertTrue(exception.getMessage().contains("Invalid Domain"));
        verify(domainWhiteListService, never()).getDomainsByDomainName(anyString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"example.com", "test.org", "subdomain.example.com", "long-domain.co.uk"})
    void getDomainsByDomainName_withValidDomains_callsService(String domain) {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(domainWhiteListService.getDomainsByDomainName(domain)).thenReturn(Collections.emptyList());

        // When
        List<CompanyDomainWhitelist> result = uut.getDomainsByDomainName(securityContext, domain);

        // Then
        assertNotNull(result);
        verify(domainWhiteListService, times(1)).getDomainsByDomainName(domain);
    }

    // ========== Tests for deleteDomainById ==========

    @Test
    void deleteDomainById_withValidId_deletesSuccessfully() {
        // Given
        int id = 1;
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        doNothing().when(domainWhiteListService).deleteDomainById(id, testPrincipal);

        // When
        assertDoesNotThrow(() -> uut.deleteDomainById(securityContext, id));

        // Then
        verify(domainWhiteListService, times(1)).deleteDomainById(id, testPrincipal);
    }

    @Test
    void deleteDomainById_withNonIntraUser_throwsForbidden() {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(nonInttraPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.deleteDomainById(securityContext, 1)
        );
        
        assertEquals(403, exception.getResponse().getStatus());
        verify(domainWhiteListService, never()).deleteDomainById(anyInt(), any());
    }

    @Test
    void deleteDomainById_withInvalidId_throwsWebApplicationException() {
        // Given
        int id = 9999;
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        doThrow(new WebApplicationException("Invalid Domain id")).when(domainWhiteListService)
                .deleteDomainById(id, testPrincipal);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.deleteDomainById(securityContext, id)
        );
        
        assertTrue(exception.getMessage().contains("Invalid Domain id"));
        verify(domainWhiteListService, times(1)).deleteDomainById(id, testPrincipal);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 9999})
    void deleteDomainById_withVariousIds_callsService(int id) {
        // Given
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        doNothing().when(domainWhiteListService).deleteDomainById(id, testPrincipal);

        // When
        assertDoesNotThrow(() -> uut.deleteDomainById(securityContext, id));

        // Then
        verify(domainWhiteListService, times(1)).deleteDomainById(id, testPrincipal);
    }
}
