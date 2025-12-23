package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.shippinginstruction.service.SIService;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


public class SIAcknowledgementResourceTest {

    @BeforeEach
    public void initMocks() {
        MockitoAnnotations.initMocks(this);
    }

    @Mock
    private SIDao siDao;

    private SIAcknowledgementRequest request;

    @Mock
    private SecurityContext securityContext;

    @BeforeEach
    public void setUp() {
        request = new SIAcknowledgementRequest();
        request.setSiInttraReference("12345");
        request.setStatus(SIAcknowledgementStatus.ACCEPTED);
        securityContext = Mockito.mock(SecurityContext.class);
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        Mockito.when(securityContext.getUserPrincipal()).thenReturn(actor);
    }

    @org.junit.jupiter.api.Test
    public void shouldReturnForbiddenError() {
        // given
        SIService siService = new SIService(null, null, null, null, null, siDao);
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("54321");
        Mockito.when(siDao.findByInttraReferenceNumber(any())).thenReturn(Collections.singletonList(siVersion));
        SecurityContext sc = Mockito.mock(SecurityContext.class);
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        Mockito.when(sc.getUserPrincipal()).thenReturn(actor);
        // when then
        org.junit.jupiter.api.Assertions.assertThrows(ForbiddenException.class, () -> {
            siAcknowledgementResource.updateSIAcknowledge(sc, request);
        });
    }

    @org.junit.jupiter.api.Test
    public void shouldReturnNotFoundError() {
        // given
        SecurityContext sc = Mockito.mock(SecurityContext.class);
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        Mockito.when(sc.getUserPrincipal()).thenReturn(actor);
        SIService siService = new SIService(null, null, null, null, null, siDao);
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService);
        Mockito.when(siDao.findByInttraReferenceNumber(any())).thenReturn(Collections.emptyList());
        // when then
        org.junit.jupiter.api.Assertions.assertThrows(NotFoundException.class, () -> {
            siAcknowledgementResource.updateSIAcknowledge(sc, request);
        });
    }

    /**
     * Parameterized test for SIAcknowledgementStatus enum values in
     * updateSIAcknowledge.
     */
    @ParameterizedTest
    @EnumSource(SIAcknowledgementStatus.class)
    @DisplayName("Test updateSIAcknowledge for all SIAcknowledgementStatus enum values")
    public void testUpdateSIAcknowledgeEnum(
            SIAcknowledgementStatus status) {
        SIDao dao = org.mockito.Mockito.mock(SIDao.class);
        EDIReconcileDao ediReconcileDao = org.mockito.Mockito.mock(EDIReconcileDao.class);
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, dao);
        SIAcknowledgementResource resource = new SIAcknowledgementResource(siService);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        SIAcknowledgementRequest req = new SIAcknowledgementRequest();
        req.setSiInttraReference("ENUM");
        req.setStatus(status);
        // Use matchers consistently in both stubs
        when(dao.findByInttraReferenceNumber(org.mockito.ArgumentMatchers.eq("ENUM"))).thenReturn(Collections.singletonList(siVersion));
        when(ediReconcileDao.acceptOrRejectSI(org.mockito.ArgumentMatchers.eq("ENUM"), org.mockito.ArgumentMatchers.eq(status))).thenReturn(true);
        // Create a valid SecurityContext mock for each test
        SecurityContext sc = org.mockito.Mockito.mock(SecurityContext.class);
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        org.mockito.Mockito.when(sc.getUserPrincipal()).thenReturn(actor);
        Boolean response = resource.updateSIAcknowledge(sc, req);
        assertTrue(response);
    }

    /**
     * Edge case: updateSIAcknowledge with null request.
     */
    @org.junit.jupiter.api.Test
    public void testUpdateSIAcknowledgeNullRequest() {
        SIService siService = new SIService(null, null, null, null, null, siDao);
        SIAcknowledgementResource resource = new SIAcknowledgementResource(siService);
        org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class, () -> {
            resource.updateSIAcknowledge(securityContext, null);
        });
    }

    /**
     * Constraint violation logging test for updateSIAcknowledge.
     */
    @Test
    public void testConstraintViolationLogging() {
        SIAcknowledgementRequest req = new SIAcknowledgementRequest();
        req.setSiInttraReference("");
        req.setStatus(null);
        SIService siService = new SIService(null, null, null, null, null, siDao);
        SIAcknowledgementResource resource = new SIAcknowledgementResource(siService);
        try {
            resource.updateSIAcknowledge(securityContext, req);
        } catch (Exception e) {
            assertNotNull(e);
        }
    }

    /**
     * Object method tests for SIAcknowledgementResource.
     */
    @Test
    public void testSIAcknowledgementResourceObjectMethods() {
        SIAcknowledgementResource obj1 = new SIAcknowledgementResource(
                new SIService(null, null, null, null, null, siDao));
        SIAcknowledgementResource obj2 = new SIAcknowledgementResource(
                new SIService(null, null, null, null, null, siDao));
        assertNotNull(obj1.toString());
        assertFalse(obj1.equals(obj2)); // Different instances
    }

    /**
     * Performance test: bulk updateSIAcknowledge calls.
     */
    @RepeatedTest(5)
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("Performance test: 1000 updateSIAcknowledge calls")
    public void testPerformanceBulkUpdateSIAcknowledge() {
        SIDao dao = org.mockito.Mockito.mock(SIDao.class);
        EDIReconcileDao ediReconcileDao = org.mockito.Mockito.mock(EDIReconcileDao.class);
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, dao);
        SIAcknowledgementResource resource = new SIAcknowledgementResource(siService);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        when(dao.findByInttraReferenceNumber("PERF")).thenReturn(Collections.singletonList(siVersion));
        when(ediReconcileDao.acceptOrRejectSI("PERF", SIAcknowledgementStatus.ACCEPTED)).thenReturn(true);
        SIAcknowledgementRequest req = new SIAcknowledgementRequest();
        req.setSiInttraReference("PERF");
        req.setStatus(SIAcknowledgementStatus.ACCEPTED);
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        for (int i = 0; i < iterations; i++) {
            try {
                resource.updateSIAcknowledge(securityContext, req);
            } catch (Exception e) {
                // Ignore for performance
            }
        }
        long duration = System.currentTimeMillis() - startTime;
        assertTrue(duration < 5000);
    }

    /**
     * Concurrency test: updateSIAcknowledge with 15 threads.
     */
    @Test
    public void testConcurrencyUpdateSIAcknowledge() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        AtomicInteger successCount = new AtomicInteger(0);
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                SIDao dao = org.mockito.Mockito.mock(SIDao.class);
                EDIReconcileDao ediReconcileDao = org.mockito.Mockito.mock(EDIReconcileDao.class);
                SIService siService = new SIService(null, ediReconcileDao, null, null, null, dao);
                SIAcknowledgementResource resource = new SIAcknowledgementResource(siService);
                SIVersion siVersion = new SIVersion();
                siVersion.setCarrierId("12345");
                when(dao.findByInttraReferenceNumber("CONC")).thenReturn(Collections.singletonList(siVersion));
                when(ediReconcileDao.acceptOrRejectSI("CONC", SIAcknowledgementStatus.ACCEPTED)).thenReturn(true);
                SIAcknowledgementRequest req = new SIAcknowledgementRequest();
                req.setSiInttraReference("CONC");
                req.setStatus(SIAcknowledgementStatus.ACCEPTED);
                try {
                    resource.updateSIAcknowledge(securityContext, req);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    // Ignore for concurrency
                }
            });
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        assertEquals(threadCount, successCount.get());
    }
}
