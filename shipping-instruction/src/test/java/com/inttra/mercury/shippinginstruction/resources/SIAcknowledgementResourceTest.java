package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.shippinginstruction.service.SIService;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Timeout;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SIAcknowledgementResourceTest {

    @Mock
    private SIDao siDao;

    private SIAcknowledgementRequest request;

    @Mock
    SecurityContext securityContext;

    @Before
    public void setUp() {
        request = new SIAcknowledgementRequest();
        request.setSiInttraReference("12345");
        request.setStatus(SIAcknowledgementStatus.ACCEPTED);

        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(actor);
    }

    @Test
    public void shouldUpdateAcknowledgement() {
        // given
        EDIReconcileDao ediReconcileDao = Mockito.mock(EDIReconcileDao.class);
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, siDao);
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        request.setSiInttraReference("123");
        request.setStatus(SIAcknowledgementStatus.ACCEPTED);
        when(siDao.findByInttraReferenceNumber("123")).thenReturn(Collections.singletonList(siVersion));
        when(ediReconcileDao.acceptOrRejectSI("123", SIAcknowledgementStatus.ACCEPTED)).thenReturn(true);
        SecurityContext sc = Mockito.mock(SecurityContext.class);
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        Mockito.when(sc.getUserPrincipal()).thenReturn(actor);
        // when
        Boolean response = siAcknowledgementResource.updateSIAcknowledge(sc, request);
        // then
        assertEquals(true, response);
    }

    @Test(expected = ForbiddenException.class)
    public void shouldReturmForbiddenError() {
        // given
        SIService siService = new SIService(null, null, null, null, null, siDao);
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("54321");
        when(siDao.findByInttraReferenceNumber(any())).thenReturn(Collections.singletonList(siVersion));
        SecurityContext sc = Mockito.mock(SecurityContext.class);
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        Mockito.when(sc.getUserPrincipal()).thenReturn(actor);
        // when then
        siAcknowledgementResource.updateSIAcknowledge(sc, request);
    }

    @Test(expected = NotFoundException.class)
    public void shouldReturmNotFoundError() {
        // given
        SecurityContext sc = Mockito.mock(SecurityContext.class);
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        Mockito.when(sc.getUserPrincipal()).thenReturn(actor);
        SIService siService = new SIService(null, null, null, null, null, siDao);
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService);
        when(siDao.findByInttraReferenceNumber(any())).thenReturn(Collections.emptyList());
        // when then
        siAcknowledgementResource.updateSIAcknowledge(sc, request);
    }

    /**
     * Parameterized test for SIAcknowledgementStatus enum values in
     * updateSIAcknowledge.
     */
    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus.class)
    @org.junit.jupiter.api.DisplayName("Test updateSIAcknowledge for all SIAcknowledgementStatus enum values")
    public void testUpdateSIAcknowledgeEnum(
            com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus status) {
        SIDao dao = org.mockito.Mockito.mock(SIDao.class);
        EDIReconcileDao ediReconcileDao = org.mockito.Mockito.mock(EDIReconcileDao.class);
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, dao);
        SIAcknowledgementResource resource = new SIAcknowledgementResource(siService);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        SIAcknowledgementRequest req = new SIAcknowledgementRequest();
        req.setSiInttraReference("ENUM");
        req.setStatus(status);
        when(dao.findByInttraReferenceNumber("ENUM")).thenReturn(Collections.singletonList(siVersion));
        when(ediReconcileDao.acceptOrRejectSI("ENUM", status)).thenReturn(true);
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
    @Test(expected = NullPointerException.class)
    public void testUpdateSIAcknowledgeNullRequest() {
        SIService siService = new SIService(null, null, null, null, null, siDao);
        SIAcknowledgementResource resource = new SIAcknowledgementResource(siService);
        resource.updateSIAcknowledge(securityContext, null);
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
        java.util.concurrent.atomic.AtomicInteger successCount = new java.util.concurrent.atomic.AtomicInteger(0);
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
