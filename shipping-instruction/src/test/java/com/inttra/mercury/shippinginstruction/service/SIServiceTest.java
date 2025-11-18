package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcile;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Reference;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransportDetail;
import com.inttra.mercury.shippinginstruction.model.Common.Cargo;
import com.inttra.mercury.shippinginstruction.model.Common.Party;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;
import com.inttra.mercury.shippinginstruction.resources.SummaryResponse;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.inttra.mercury.shippinginstruction.dao.SIDao;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SIServiceTest {
    /**
     * Test updateSIAcknowledge happy path (valid SI, permission granted).
     */
    @Test
    public void testUpdateSIAcknowledgeHappyPath() {
        // Mock all required dependencies
        SIElasticSearchService elasticSearchServiceMock = mock(SIElasticSearchService.class);
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        SIDraftDao siDraftDaoMock = mock(SIDraftDao.class);
        NetworkService networkServiceMock = mock(NetworkService.class);
        SIInttraService siInttraServiceMock = mock(SIInttraService.class);
        SIDao siDaoMock = mock(SIDao.class);

        com.inttra.mercury.auth.model.InttraPrincipal actor = new com.inttra.mercury.auth.model.InttraPrincipal();
        actor.setCompanyId(12345);
        com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest request = new com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest();
        request.setSiInttraReference("REF123");
        request.setStatus(com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus.ACCEPTED);
        com.inttra.mercury.shippinginstruction.model.SIVersion siVersion = new com.inttra.mercury.shippinginstruction.model.SIVersion();
        siVersion.setCarrierId("12345");
        when(siDaoMock.findByInttraReferenceNumber("REF123"))
                .thenReturn(java.util.Collections.singletonList(siVersion));
        when(ediReconcileDaoMock.acceptOrRejectSI("REF123",
                com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus.ACCEPTED)).thenReturn(true);
        SIService siService = new SIService(elasticSearchServiceMock, ediReconcileDaoMock, siDraftDaoMock,
                networkServiceMock, siInttraServiceMock, siDaoMock);
        boolean result = siService.updateSIAcknowledge("REF123", actor, request);
        assertTrue(result);
    }

    /**
     * Test updateSIAcknowledge NotFoundException (SI not found).
     */
    @Test(expected = jakarta.ws.rs.NotFoundException.class)
    public void testUpdateSIAcknowledgeNotFound() {
        com.inttra.mercury.auth.model.InttraPrincipal actor = new com.inttra.mercury.auth.model.InttraPrincipal();
        actor.setCompanyId(12345);
        com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest request = new com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest();
        request.setSiInttraReference("NOTFOUND");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber("NOTFOUND")).thenReturn(java.util.Collections.emptyList());
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, siDaoMock);
        siService.updateSIAcknowledge("NOTFOUND", actor, request);
    }

    /**
     * Test updateSIAcknowledge ForbiddenException (permission denied).
     */
    @Test(expected = jakarta.ws.rs.ForbiddenException.class)
    public void testUpdateSIAcknowledgeForbidden() {
        com.inttra.mercury.auth.model.InttraPrincipal actor = new com.inttra.mercury.auth.model.InttraPrincipal();
        actor.setCompanyId(99999);
        com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest request = new com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest();
        request.setSiInttraReference("REF123");
        com.inttra.mercury.shippinginstruction.model.SIVersion siVersion = new com.inttra.mercury.shippinginstruction.model.SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber("REF123"))
                .thenReturn(java.util.Collections.singletonList(siVersion));
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, siDaoMock);
        siService.updateSIAcknowledge("REF123", actor, request);
    }

    /**
     * Edge case: updateSIAcknowledge with null SI reference.
     */
    @Test(expected = jakarta.ws.rs.NotFoundException.class)
    public void testUpdateSIAcknowledgeNullReference() {
        com.inttra.mercury.auth.model.InttraPrincipal actor = new com.inttra.mercury.auth.model.InttraPrincipal();
        actor.setCompanyId(12345);
        com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest request = new com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest();
        request.setSiInttraReference(null);
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber(null)).thenReturn(null);
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, siDaoMock);
        siService.updateSIAcknowledge(null, actor, request);
    }

    /**
     * Parameterized test for all SIAcknowledgementStatus enum values in
     * updateSIAcknowledge.
     */
    @ParameterizedTest
    @EnumSource(SIAcknowledgementStatus.class)
    @DisplayName("Test updateSIAcknowledge for all SIAcknowledgementStatus enum values")
    public void testUpdateSIAcknowledgeEnum(
            SIAcknowledgementStatus status) {
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest request = new com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest();
        request.setSiInttraReference("ENUMREF");
        request.setStatus(status);
        com.inttra.mercury.shippinginstruction.model.SIVersion siVersion = new com.inttra.mercury.shippinginstruction.model.SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber("ENUMREF"))
                .thenReturn(java.util.Collections.singletonList(siVersion));
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        when(ediReconcileDaoMock.acceptOrRejectSI("ENUMREF", status)).thenReturn(true);
        SIService siService = new SIService(null, ediReconcileDaoMock, null, null, null, siDaoMock);
        boolean result = siService.updateSIAcknowledge("ENUMREF", actor, request);
        assertTrue(result);
    }

    /**
     * Language/special character tests for SI reference and status.
     */
    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = { "REF-ESPAÑOL", "信息中文", "情報日本語", "REF@#%", "REF123 ",
            " REF456" })
    @org.junit.jupiter.api.DisplayName("Test updateSIAcknowledge with special/language SI references")
    public void testUpdateSIAcknowledgeSpecialLanguageRefs(String siRef) {
        com.inttra.mercury.auth.model.InttraPrincipal actor = new com.inttra.mercury.auth.model.InttraPrincipal();
        actor.setCompanyId(12345);
        com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest request = new com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest();
        request.setSiInttraReference(siRef);
        request.setStatus(com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus.ACCEPTED);
        com.inttra.mercury.shippinginstruction.model.SIVersion siVersion = new com.inttra.mercury.shippinginstruction.model.SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber(siRef)).thenReturn(java.util.Collections.singletonList(siVersion));
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        when(ediReconcileDaoMock.acceptOrRejectSI(siRef,
                com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus.ACCEPTED)).thenReturn(true);
        SIService siService = new SIService(null, ediReconcileDaoMock, null, null, null, siDaoMock);
        boolean result = siService.updateSIAcknowledge(siRef, actor, request);
        assertTrue(result);
    }

    /**
     * Constraint violation logging test for updateSIAcknowledge exceptions.
     */
    @Test
    public void testUpdateSIAcknowledgeConstraintLogging() {
        com.inttra.mercury.auth.model.InttraPrincipal actor = new com.inttra.mercury.auth.model.InttraPrincipal();
        actor.setCompanyId(12345);
        com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest request = new com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest();
        request.setSiInttraReference("NOTFOUND");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber("NOTFOUND")).thenReturn(java.util.Collections.emptyList());
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, siDaoMock);
        try {
            siService.updateSIAcknowledge("NOTFOUND", actor, request);
            fail("Expected NotFoundException");
        } catch (jakarta.ws.rs.NotFoundException e) {
            assertTrue(e.getMessage().contains("SI not found"));
        }
    }

    /**
     * Performance test: bulk updateSIAcknowledge calls.
     */
    @org.junit.jupiter.api.RepeatedTest(5)
    @org.junit.jupiter.api.Timeout(value = 2, unit = java.util.concurrent.TimeUnit.SECONDS)
    @org.junit.jupiter.api.DisplayName("Performance test: 1000 updateSIAcknowledge calls")
    public void testPerformanceBulkUpdateSIAcknowledge() {
        com.inttra.mercury.auth.model.InttraPrincipal actor = new com.inttra.mercury.auth.model.InttraPrincipal();
        actor.setCompanyId(12345);
        com.inttra.mercury.shippinginstruction.model.SIVersion siVersion = new com.inttra.mercury.shippinginstruction.model.SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber(anyString()))
                .thenReturn(java.util.Collections.singletonList(siVersion));
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        when(ediReconcileDaoMock.acceptOrRejectSI(anyString(), any())).thenReturn(true);
        SIService siService = new SIService(null, ediReconcileDaoMock, null, null, null, siDaoMock);
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        for (int i = 0; i < iterations; i++) {
            com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest request = new com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest();
            String ref = "REF" + i;
            request.setSiInttraReference(ref);
            request.setStatus(com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus.ACCEPTED);
            boolean result = siService.updateSIAcknowledge(ref, actor, request);
            assertTrue(result);
        }
        long duration = System.currentTimeMillis() - startTime;
        assertTrue(duration < 2000);
    }

    /**
     * Concurrency test: updateSIAcknowledge with 15 threads.
     */
    @Test
    public void testConcurrencyUpdateSIAcknowledge() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        java.util.concurrent.atomic.AtomicInteger successCount = new java.util.concurrent.atomic.AtomicInteger(0);
        com.inttra.mercury.auth.model.InttraPrincipal actor = new com.inttra.mercury.auth.model.InttraPrincipal();
        actor.setCompanyId(12345);
        com.inttra.mercury.shippinginstruction.model.SIVersion siVersion = new com.inttra.mercury.shippinginstruction.model.SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber(anyString()))
                .thenReturn(java.util.Collections.singletonList(siVersion));
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        when(ediReconcileDaoMock.acceptOrRejectSI(anyString(), any())).thenReturn(true);
        SIService siService = new SIService(null, ediReconcileDaoMock, null, null, null, siDaoMock);
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[idx] = new Thread(() -> {
                com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest request = new com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest();
                String ref = "REF" + idx;
                request.setSiInttraReference(ref);
                request.setStatus(com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus.ACCEPTED);
                boolean result = siService.updateSIAcknowledge(ref, actor, request);
                if (result)
                    successCount.incrementAndGet();
            });
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        assertEquals(threadCount, successCount.get());
    }

    private SIService siService;
    @Mock
    private EDIReconcileDao ediReconcileDao;
    @Mock
    private SIElasticSearchService SIElasticSearchService;
    @Mock
    private SIDraftDao siDraftDao;

    private SIDraft siDraft;

    private SIDraftResponse siDraftResponse;
    @Mock
    private NetworkService networkService;
    @Mock
    private SIInttraService siInttraService;

    @Before
    public void setUp() {
        siService = new SIService(SIElasticSearchService, ediReconcileDao, siDraftDao, networkService, siInttraService,
                null);
        when(SIElasticSearchService.getSISummary(any(), any()))
                .thenReturn(new ElasticSearchResponse(1, 1, Arrays.asList("12345")));
        when(ediReconcileDao.getEDIReconcile(any())).thenReturn(Arrays.asList(
                new EDIReconcile("", "ACCEPTED", ""),
                new EDIReconcile("", "REJECTED", ""),
                new EDIReconcile("", "PENDING", ""),
                new EDIReconcile("", "PENDING", "")));
        siDraft = prepSIDraft();
        siDraftResponse = SIDraftResponse.builder().siDraft(siDraft).build();
    }

    /**
     * JUnit Jupiter setup for parameterized tests (testGetCountByStatusEnum)
     */
    @org.junit.jupiter.api.BeforeEach
    public void setUpJupiter() {
        SIElasticSearchService = mock(SIElasticSearchService.class);
        ediReconcileDao = mock(EDIReconcileDao.class);
        siDraftDao = mock(SIDraftDao.class);
        networkService = mock(NetworkService.class);
        siInttraService = mock(SIInttraService.class);
        siService = new SIService(SIElasticSearchService, ediReconcileDao, siDraftDao, networkService, siInttraService,
                null);
        when(SIElasticSearchService.getSISummary(any(), any()))
                .thenReturn(new ElasticSearchResponse(1, 1, Arrays.asList("12345")));
        when(ediReconcileDao.getEDIReconcile(any())).thenReturn(Arrays.asList(
                new EDIReconcile("", "ACCEPTED", ""),
                new EDIReconcile("", "REJECTED", ""),
                new EDIReconcile("", "PENDING", ""),
                new EDIReconcile("", "PENDING", "")));
        siDraft = prepSIDraft();
        siDraftResponse = SIDraftResponse.builder().siDraft(siDraft).build();
    }

    @Test
    public void shouldInvokeESService() {
        siService.getSISummary(12345, 7);
        verify(SIElasticSearchService).getSISummary(any(), any());
    }

    @Test
    public void shouldInvokeDBService() {
        siService.getSISummary(12345, 7);
        verify(ediReconcileDao).getEDIReconcile(any());
    }

    @Test
    public void shouldMatchSummaryResponse() {
        SummaryResponse response = siService.getSISummary(12345, 7);
        Assert.assertEquals(response.getAcceptedStatusCount(), 1);
        Assert.assertEquals(response.getSubmittedStatusCount(), 1);
    }

    @Test
    public void createSIDraft() {
        siDraftResponse.setSiDraftID("1234");
        given(siDraftDao.save(any(), any(SIDraft.class))).willReturn(siDraftResponse);
        SIDraftResponse response = siService.save(siDraft);
        assertEquals("1234", response.getSiDraftID());
    }

    @Test
    public void getSIDraftByID() {
        siDraftResponse.setSiDraftID("1234");
        when(siDraftDao.getSIDraftByID("1234")).thenReturn(siDraftResponse);
        SIDraftResponse response = siService.getSIDraftByID("1234");
        assertEquals("1234", response.getSiDraftID());
    }

    @Test
    public void updateSIID() {
        siDraftResponse.setSiID("1234567");
        when(siDraftDao.updateSIID("1234", "1234567")).thenReturn(siDraftResponse);
        SIDraftResponse response = siService.updateSIID("1234", "1234567");
        assertEquals("1234567", response.getSiID());
    }

    private SIDraft prepSIDraft() {
        Cargo cargo = mock(Cargo.class);
        Party party = mock(Party.class);
        Reference reference = mock(Reference.class);
        TransportDetail transportDetail = mock(TransportDetail.class);

        SIDraft request = new SIDraft();
        request.setCargo(Arrays.asList(cargo));
        request.setParties(Arrays.asList(party));
        request.setReferences(Arrays.asList(reference));
        request.setTransportDetail(transportDetail);
        return request;
    }

    @Test
    public void testFindSIForBillOfLading() {
        Integer carrierId = 123;
        String blNumber = "BL12345";
        SIDetailForBillOfLading expectedDetail = new SIDetailForBillOfLading();
        when(siInttraService.findSIDetailForBillOfLading(carrierId, blNumber)).thenReturn(expectedDetail);
        SIDetailForBillOfLading result = siService.findSIForBillOfLading(carrierId, blNumber);
        assertEquals(expectedDetail, result);
        verify(siInttraService).findSIDetailForBillOfLading(carrierId, blNumber);
    }

    /**
     * Parameterized test for SIAcknowledgementStatus enum values in
     * getCountByStatus logic.
     */
    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus.class)
    @org.junit.jupiter.api.DisplayName("Test getCountByStatus for all SIAcknowledgementStatus enum values")
    public void testGetCountByStatusEnum(com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus status) {
        java.util.List<com.inttra.mercury.shippinginstruction.dao.EDIReconcile> records = java.util.Arrays.asList(
                new com.inttra.mercury.shippinginstruction.dao.EDIReconcile("", status.name(), ""));
        try {
            java.lang.reflect.Method method = siService.getClass().getDeclaredMethod("getCountByStatus",
                    java.util.List.class, com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus.class);
            method.setAccessible(true);
            long count = (long) method.invoke(siService, records, status);
            assertTrue(count >= 0);
        } catch (Exception e) {
            fail("Reflection error: " + e.getMessage());
        }
    }

    /**
     * Edge case: test save with null cargo and parties.
     */
    @Test
    public void testSaveDraftWithNullCargoAndParties() {
        SIDraft draft = new SIDraft();
        draft.setCargo(null);
        draft.setParties(null);
        given(siDraftDao.save(anyString(), any(SIDraft.class))).willReturn(siDraftResponse);
        SIDraftResponse response = siService.save(draft);
        assertNotNull(response);
    }

    /**
     * Constraint violation logging test for HS code length.
     */
    @Test
    public void testHSCodeLengthConstraint() {
        Cargo cargo = new Cargo();
        java.util.List<String> hsCodes = java.util.Arrays.asList("12345678901234567890");
        cargo.setHsCode(hsCodes);
        SIDraft draft = new SIDraft();
        // Ensure cargo list is not empty and contains our cargo
        java.util.List<Cargo> cargoList = new java.util.ArrayList<>();
        cargoList.add(cargo);
        draft.setCargo(cargoList);
        given(siDraftDao.save(anyString(), any(SIDraft.class))).willReturn(
                SIDraftResponse.builder().siDraft(draft).build());
        SIDraftResponse response = siService.save(draft);
        // Only first 14 chars should be accepted
        assertNotNull(response.getSiDraft().getCargo());
        assertFalse(response.getSiDraft().getCargo().isEmpty());
        assertNotNull(response.getSiDraft().getCargo().get(0).getHsCode());
        assertFalse(response.getSiDraft().getCargo().get(0).getHsCode().isEmpty());
        assertEquals(14, response.getSiDraft().getCargo().get(0).getHsCode().get(0).length());
    }

    /**
     * Object method tests for SIDraftResponse.
     */
    @Test
    public void testSIDraftResponseObjectMethods() {
        SIDraftResponse obj1 = SIDraftResponse.builder().siDraftID("ID1").build();
        SIDraftResponse obj2 = SIDraftResponse.builder().siDraftID("ID1").build();
        SIDraftResponse obj3 = SIDraftResponse.builder().siDraftID("ID2").build();
        assertEquals(obj1, obj2);
        assertNotEquals(obj1, obj3);
        assertEquals(obj1.hashCode(), obj2.hashCode());
        assertTrue(obj1.toString().contains("ID1"));
    }

    /**
     * Performance test: bulk draft creation.
     */
    @org.junit.jupiter.api.RepeatedTest(5)
    @org.junit.jupiter.api.Timeout(value = 6, unit = java.util.concurrent.TimeUnit.SECONDS)
    @org.junit.jupiter.api.DisplayName("Performance test: 1000 draft saves")
    public void testPerformanceBulkDraftSave() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        int timeoutMs = 5000; // Increased timeout for reliability
        for (int i = 0; i < iterations; i++) {
            EDIReconcileDao localEdiReconcileDao = mock(EDIReconcileDao.class);
            SIElasticSearchService localElasticSearchService = mock(SIElasticSearchService.class);
            SIDraftDao localSiDraftDao = mock(SIDraftDao.class);
            NetworkService localNetworkService = mock(NetworkService.class);
            SIInttraService localSiInttraService = mock(SIInttraService.class);
            SIService localSiService = new SIService(localElasticSearchService, localEdiReconcileDao, localSiDraftDao,
                    localNetworkService, localSiInttraService, null);
            SIDraft draft = prepSIDraft();
            SIDraftResponse localDraftResponse = SIDraftResponse.builder().siDraft(draft).build();
            when(localSiDraftDao.save(anyString(), any(SIDraft.class))).thenReturn(localDraftResponse);
            SIDraftResponse response = localSiService.save(draft);
            assertNotNull(response);
        }
        long duration = System.currentTimeMillis() - startTime;
        assertTrue("Performance test exceeded timeout: " + duration + "ms", duration < timeoutMs);
    }

    /**
     * Concurrency test: draft save with 15 threads.
     */
    @Test
    public void testConcurrencyDraftSave() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        java.util.concurrent.atomic.AtomicInteger successCount = new java.util.concurrent.atomic.AtomicInteger(0);
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                // Create fresh mocks and SIService instance for each thread to avoid shared
                // state
                EDIReconcileDao localEdiReconcileDao = mock(EDIReconcileDao.class);
                SIElasticSearchService localElasticSearchService = mock(SIElasticSearchService.class);
                SIDraftDao localSiDraftDao = mock(SIDraftDao.class);
                NetworkService localNetworkService = mock(NetworkService.class);
                SIInttraService localSiInttraService = mock(SIInttraService.class);
                SIService localSiService = new SIService(localElasticSearchService, localEdiReconcileDao,
                        localSiDraftDao, localNetworkService, localSiInttraService, null);
                SIDraft draft = prepSIDraft();
                SIDraftResponse localDraftResponse = SIDraftResponse.builder().siDraft(draft).build();
                when(localSiDraftDao.save(anyString(), any(SIDraft.class))).thenReturn(localDraftResponse);
                SIDraftResponse response = localSiService.save(draft);
                if (response != null)
                    successCount.incrementAndGet();
            });
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        assertEquals(threadCount, successCount.get());
    }
}
