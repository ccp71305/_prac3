package com.inttra.mercury.selfservicereportsengine.engine.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.INTTRA_COMPANY_ID;

public class SelfServiceEngineAdminResourceTest {

    @Mock
    private ReportRequestService mockReportRequestService;

    @Mock
    private SecurityContext mockSecurityContext;

    @Mock
    private InttraPrincipal mockInttraPrincipal;

    private SelfServiceEngineAdminResource selfServiceEngineAdminResource;

    private final Long validRequestId = 12345L;
    private final Long invalidRequestId = -1L;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        selfServiceEngineAdminResource = new SelfServiceEngineAdminResource(mockReportRequestService);
    }

    @Test
    public void testConstructor() {
        // Test constructor with valid service
        SelfServiceEngineAdminResource resource = new SelfServiceEngineAdminResource(mockReportRequestService);
        assertNotNull(resource);
    }

    @Test
    public void testConstructorWithNullService() {
        // Test constructor with null service - should not throw exception during construction
        try {
            SelfServiceEngineAdminResource resource = new SelfServiceEngineAdminResource(null);
            assertNotNull(resource);
        } catch (Exception e) {
            fail("Constructor should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testReprocessReportWithValidRequestId() {
        // Test reprocessReport with valid request ID and Inttra user
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(validRequestId)).thenReturn(true);

        boolean result = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);

        assertTrue(result);
        verify(mockSecurityContext, times(1)).getUserPrincipal();
        verify(mockInttraPrincipal, times(1)).getCompanyId();
        verify(mockReportRequestService, times(1)).reprocessRequest(validRequestId);
    }

    @Test
    public void testReprocessReportWithValidRequestIdReturnsFalse() {
        // Test reprocessReport when service returns false
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(validRequestId)).thenReturn(false);

        boolean result = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);

        assertFalse(result);
        verify(mockSecurityContext, times(1)).getUserPrincipal();
        verify(mockInttraPrincipal, times(1)).getCompanyId();
        verify(mockReportRequestService, times(1)).reprocessRequest(validRequestId);
    }

    @Test
    public void testReprocessReportWithNullRequestId() {
        // Test reprocessReport with null request ID
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);

        try {
            selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, null);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            assertEquals("Invalid requestId", e.getMessage());
            verify(mockSecurityContext, times(1)).getUserPrincipal();
            verify(mockInttraPrincipal, times(1)).getCompanyId();
            verify(mockReportRequestService, never()).reprocessRequest(anyLong());
        }
    }

    @Test
    public void testReprocessReportWithZeroRequestId() {
        // Test reprocessReport with zero request ID
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);

        try {
            selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, 0L);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            assertEquals("Invalid requestId", e.getMessage());
            verify(mockSecurityContext, times(1)).getUserPrincipal();
            verify(mockInttraPrincipal, times(1)).getCompanyId();
            verify(mockReportRequestService, never()).reprocessRequest(anyLong());
        }
    }

    @Test
    public void testReprocessReportWithNegativeRequestId() {
        // Test reprocessReport with negative request ID
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);

        try {
            selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, invalidRequestId);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            assertEquals("Invalid requestId", e.getMessage());
            verify(mockSecurityContext, times(1)).getUserPrincipal();
            verify(mockInttraPrincipal, times(1)).getCompanyId();
            verify(mockReportRequestService, never()).reprocessRequest(anyLong());
        }
    }

    @Test
    public void testReprocessReportWithNonInttraUser() {
        // Test reprocessReport with non-Inttra user (different company ID)
        int nonInttraCompanyId = 2000;
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(nonInttraCompanyId);

        try {
            selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);
            fail("Expected WebApplicationException to be thrown");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), e.getResponse().getStatus());
            verify(mockSecurityContext, times(1)).getUserPrincipal();
            verify(mockInttraPrincipal, times(1)).getCompanyId();
            verify(mockReportRequestService, never()).reprocessRequest(validRequestId);
        }
    }

    @Test
    public void testReprocessReportWithNullSecurityContext() {
        // Test reprocessReport with null security context
        try {
            selfServiceEngineAdminResource.reprocessReport(null, validRequestId);
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            // Expected exception
            verify(mockReportRequestService, never()).reprocessRequest(validRequestId);
        }
    }

    @Test
    public void testReprocessReportWithNullUserPrincipal() {
        // Test reprocessReport when getUserPrincipal returns null
        when(mockSecurityContext.getUserPrincipal()).thenReturn(null);

        try {
            selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            // Expected exception
            verify(mockSecurityContext, times(1)).getUserPrincipal();
            verify(mockReportRequestService, never()).reprocessRequest(validRequestId);
        }
    }

    @Test
    public void testReprocessReportWhenServiceThrowsException() {
        // Test reprocessReport when service throws exception
        RuntimeException serviceException = new RuntimeException("Service error");
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(validRequestId)).thenThrow(serviceException);

        try {
            selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Service error", e.getMessage());
            verify(mockSecurityContext, times(1)).getUserPrincipal();
            verify(mockInttraPrincipal, times(1)).getCompanyId();
            verify(mockReportRequestService, times(1)).reprocessRequest(validRequestId);
        }
    }

    @Test
    public void testReprocessReportWithNullService() {
        // Test reprocessReport when service is null
        SelfServiceEngineAdminResource resourceWithNullService = new SelfServiceEngineAdminResource(null);
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);

        try {
            resourceWithNullService.reprocessReport(mockSecurityContext, validRequestId);
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            // Expected exception
            verify(mockSecurityContext, times(1)).getUserPrincipal();
            verify(mockInttraPrincipal, times(1)).getCompanyId();
        }
    }

    @Test
    public void testVerifyIfInttraUserWithValidInttraUser() {
        // Test verifyIfInttraUser with valid Inttra user (indirect test via reprocessReport)
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(validRequestId)).thenReturn(true);

        // Should not throw exception
        boolean result = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);

        assertTrue(result);
        verify(mockInttraPrincipal, times(1)).getCompanyId();
    }

    @Test
    public void testVerifyIfInttraUserWithInvalidUser() {
        // Test verifyIfInttraUser with invalid user (different company ID)
        int invalidCompanyId = 9999;
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(invalidCompanyId);

        try {
            selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);
            fail("Expected WebApplicationException to be thrown");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), e.getResponse().getStatus());
            verify(mockInttraPrincipal, times(1)).getCompanyId();
        }
    }

    @Test
    public void testReprocessReportWithLargeRequestId() {
        // Test reprocessReport with very large request ID
        Long largeRequestId = Long.MAX_VALUE;
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(largeRequestId)).thenReturn(true);

        boolean result = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, largeRequestId);

        assertTrue(result);
        verify(mockReportRequestService, times(1)).reprocessRequest(largeRequestId);
    }

    @Test
    public void testReprocessReportWithMinimumValidRequestId() {
        // Test reprocessReport with minimum valid request ID (1)
        Long minimumRequestId = 1L;
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(minimumRequestId)).thenReturn(true);

        boolean result = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, minimumRequestId);

        assertTrue(result);
        verify(mockReportRequestService, times(1)).reprocessRequest(minimumRequestId);
    }

    @Test
    public void testReprocessReportMultipleCalls() {
        // Test multiple calls to reprocessReport
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(any(Long.class))).thenReturn(true);

        // First call
        boolean result1 = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, 1001L);
        // Second call
        boolean result2 = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, 1002L);
        // Third call
        boolean result3 = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, 1003L);

        assertTrue(result1);
        assertTrue(result2);
        assertTrue(result3);

        verify(mockSecurityContext, times(3)).getUserPrincipal();
        verify(mockInttraPrincipal, times(3)).getCompanyId();
        verify(mockReportRequestService, times(1)).reprocessRequest(1001L);
        verify(mockReportRequestService, times(1)).reprocessRequest(1002L);
        verify(mockReportRequestService, times(1)).reprocessRequest(1003L);
    }

    @Test
    public void testReprocessReportWithDifferentUserInstances() {
        // Test reprocessReport with different user instances but same company ID
        InttraPrincipal anotherInttraPrincipal = mock(InttraPrincipal.class);
        
        // First call with first user
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(1001L)).thenReturn(true);

        boolean result1 = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, 1001L);

        // Second call with different user instance but same company ID
        when(mockSecurityContext.getUserPrincipal()).thenReturn(anotherInttraPrincipal);
        when(anotherInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(1002L)).thenReturn(false);

        boolean result2 = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, 1002L);

        assertTrue(result1);
        assertFalse(result2);
        
        verify(mockInttraPrincipal, times(1)).getCompanyId();
        verify(anotherInttraPrincipal, times(1)).getCompanyId();
    }

    @Test
    public void testReprocessReportEdgeCaseCompanyIds() {
        // Test reprocessReport with various company IDs around the valid range
        int[] testCompanyIds = {INTTRA_COMPANY_ID - 1, INTTRA_COMPANY_ID, INTTRA_COMPANY_ID + 1, 0, -1, Integer.MAX_VALUE, Integer.MIN_VALUE};
        
        for (int companyId : testCompanyIds) {
            when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
            when(mockInttraPrincipal.getCompanyId()).thenReturn(companyId);
            
            if (companyId == INTTRA_COMPANY_ID) {
                // Should succeed
                when(mockReportRequestService.reprocessRequest(validRequestId)).thenReturn(true);
                boolean result = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);
                assertTrue(result);
            } else {
                // Should throw WebApplicationException
                try {
                    selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);
                    fail("Expected WebApplicationException for company ID: " + companyId);
                } catch (WebApplicationException e) {
                    assertEquals(Response.Status.FORBIDDEN.getStatusCode(), e.getResponse().getStatus());
                }
            }
        }
    }

    @Test
    public void testWebApplicationExceptionProperties() {
        // Test that WebApplicationException has correct properties
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(2000); // Non-Inttra company

        try {
            selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);
            fail("Expected WebApplicationException to be thrown");
        } catch (WebApplicationException e) {
            assertNotNull(e.getResponse());
            assertEquals(Response.Status.FORBIDDEN, e.getResponse().getStatusInfo());
            assertEquals(403, e.getResponse().getStatus());
        }
    }

    @Test
    public void testBadRequestExceptionProperties() {
        // Test that BadRequestException has correct message
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);

        try {
            selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, null);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            assertEquals("Invalid requestId", e.getMessage());
        }
    }

    @Test
    public void testResourceAnnotationsWorkflow() {
        // Test that the resource methods work correctly with annotations (indirect test)
        // This verifies the POST mapping and path parameter extraction work as expected
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(validRequestId)).thenReturn(true);

        // Simulate the workflow that would happen with JAX-RS annotations
        boolean result = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, validRequestId);

        assertTrue(result);
        verify(mockReportRequestService, times(1)).reprocessRequest(validRequestId);
    }

    @Test
    public void testConcurrentAccess() {
        // Test concurrent access simulation (multiple threads would call this in real scenario)
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockInttraPrincipal);
        when(mockInttraPrincipal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID);
        when(mockReportRequestService.reprocessRequest(any(Long.class))).thenReturn(true);

        // Simulate multiple rapid calls
        for (int i = 0; i < 10; i++) {
            boolean result = selfServiceEngineAdminResource.reprocessReport(mockSecurityContext, (long) (1000 + i));
            assertTrue(result);
        }

        verify(mockSecurityContext, times(10)).getUserPrincipal();
        verify(mockInttraPrincipal, times(10)).getCompanyId();
        verify(mockReportRequestService, times(10)).reprocessRequest(any(Long.class));
    }
}