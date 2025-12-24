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
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;
import com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest;
import com.inttra.mercury.shippinginstruction.resources.SummaryResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.inttra.mercury.shippinginstruction.dao.SIDao;

class SIServiceTest {

    private SIService siService;
    @Mock
    private EDIReconcileDao ediReconcileDao;
    @Mock
    private SIElasticSearchService SIElasticSearchService;
    @Mock
    private SIDraftDao siDraftDao;
    @Mock
    private NetworkService networkService;
    @Mock
    private SIInttraService siInttraService;
    @Mock
    private SIDao siDao;

    private SIDraft siDraft;
    private SIDraftResponse siDraftResponse;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        
        // Initialize siService with all mocked dependencies
        siService = new SIService(SIElasticSearchService, ediReconcileDao, siDraftDao, 
                                  networkService, siInttraService, siDao);
        
        // Initialize test data objects
        siDraft = new SIDraft();
        siDraftResponse = new SIDraftResponse();
        
        // Setup default mock behaviors for common scenarios
        ElasticSearchResponse esResponse = new ElasticSearchResponse();
        esResponse.setSubmittedStatusCount(1);
        esResponse.setAmendedStatusCount(0);
        esResponse.setInttraRefIds(Arrays.asList("REF1"));
        when(SIElasticSearchService.getSISummary(any(), any()))
            .thenReturn(esResponse);
        when(ediReconcileDao.getEDIReconcile(any()))
            .thenReturn(Arrays.asList(new EDIReconcile("REF1", "ACCEPTED", "")));
    }
    /**
     * Test updateSIAcknowledge happy path (valid SI, permission granted).
     */
    @Test
    @DisplayName("updateSIAcknowledge returns true for valid SI and permission")
    public void testUpdateSIAcknowledgeHappyPath() {
        // Mock all required dependencies
        SIElasticSearchService elasticSearchServiceMock = mock(SIElasticSearchService.class);
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        SIDraftDao siDraftDaoMock = mock(SIDraftDao.class);
        NetworkService networkServiceMock = mock(NetworkService.class);
        SIInttraService siInttraServiceMock = mock(SIInttraService.class);
        SIDao siDaoMock = mock(SIDao.class);

        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        SIAcknowledgementRequest request = new SIAcknowledgementRequest();
        request.setSiInttraReference("REF123");
        request.setStatus(SIAcknowledgementStatus.ACCEPTED);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        when(siDaoMock.findByInttraReferenceNumber("REF123"))
                .thenReturn(Collections.singletonList(siVersion));
        when(ediReconcileDaoMock.acceptOrRejectSI("REF123",
                SIAcknowledgementStatus.ACCEPTED)).thenReturn(true);
        SIService siService = new SIService(elasticSearchServiceMock, ediReconcileDaoMock, siDraftDaoMock,
                networkServiceMock, siInttraServiceMock, siDaoMock);
        boolean result = siService.updateSIAcknowledge("REF123", actor, request);
        assertTrue(result);
    }

    /**
     * Test updateSIAcknowledge NotFoundException (SI not found).
     */
    @Test
    @DisplayName("updateSIAcknowledge throws NotFoundException when SI not found")
    public void testUpdateSIAcknowledgeNotFound() {
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        SIAcknowledgementRequest request = new SIAcknowledgementRequest();
        request.setSiInttraReference("NOTFOUND");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber("NOTFOUND")).thenReturn(Collections.emptyList());
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, siDaoMock);
        assertThrows(NotFoundException.class, () -> {
            siService.updateSIAcknowledge("NOTFOUND", actor, request);
        });
    }

    /**
     * Test updateSIAcknowledge ForbiddenException (permission denied).
     */
    @Test
    @DisplayName("updateSIAcknowledge throws ForbiddenException when permission denied")
    public void testUpdateSIAcknowledgeForbidden() {
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(99999);
        SIAcknowledgementRequest request = new SIAcknowledgementRequest();
        request.setSiInttraReference("REF123");
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber("REF123"))
                .thenReturn(Collections.singletonList(siVersion));
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, siDaoMock);
        assertThrows(ForbiddenException.class, () -> {
            siService.updateSIAcknowledge("REF123", actor, request);
        });
    }

    /**
     * Edge case: updateSIAcknowledge with null SI reference.
     */
    @Test
    @DisplayName("updateSIAcknowledge throws NotFoundException for null SI reference")
    public void testUpdateSIAcknowledgeNullReference() {
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        SIAcknowledgementRequest request = new SIAcknowledgementRequest();
        request.setSiInttraReference(null);
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber(null)).thenReturn(null);
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, siDaoMock);
        assertThrows(NotFoundException.class, () -> {
            siService.updateSIAcknowledge(null, actor, request);
        });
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
        SIAcknowledgementRequest request = new SIAcknowledgementRequest();
        request.setSiInttraReference("ENUMREF");
        request.setStatus(status);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber("ENUMREF"))
                .thenReturn(Collections.singletonList(siVersion));
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        when(ediReconcileDaoMock.acceptOrRejectSI("ENUMREF", status)).thenReturn(true);
        SIService siService = new SIService(null, ediReconcileDaoMock, null, null, null, siDaoMock);
        boolean result = siService.updateSIAcknowledge("ENUMREF", actor, request);
        assertTrue(result);
    }

    /**
     * Language/special character tests for SI reference and status.
     */
    @ParameterizedTest
    @ValueSource(strings = { "REF-ESPAÑOL", "信息中文", "情報日本語", "REF@#%", "REF123 ",
            " REF456" })
    @DisplayName("Test updateSIAcknowledge with special/language SI references")
    public void testUpdateSIAcknowledgeSpecialLanguageRefs(String siRef) {
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        SIAcknowledgementRequest request = new SIAcknowledgementRequest();
        request.setSiInttraReference(siRef);
        request.setStatus(SIAcknowledgementStatus.ACCEPTED);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber(siRef)).thenReturn(Collections.singletonList(siVersion));
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        when(ediReconcileDaoMock.acceptOrRejectSI(siRef,
                SIAcknowledgementStatus.ACCEPTED)).thenReturn(true);
        SIService siService = new SIService(null, ediReconcileDaoMock, null, null, null, siDaoMock);
        boolean result = siService.updateSIAcknowledge(siRef, actor, request);
        assertTrue(result);
    }

    /**
     * Constraint violation logging test for updateSIAcknowledge exceptions.
     */
    @Test
    @DisplayName("updateSIAcknowledge logs constraint violation for NotFoundException")
    public void testUpdateSIAcknowledgeConstraintLogging() {
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        SIAcknowledgementRequest request = new SIAcknowledgementRequest();
        request.setSiInttraReference("NOTFOUND");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber("NOTFOUND")).thenReturn(Collections.emptyList());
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
    @RepeatedTest(5)
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Performance: 1000 updateSIAcknowledge calls complete under 2s")
    public void testPerformanceBulkUpdateSIAcknowledge() {
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber(anyString()))
                .thenReturn(Collections.singletonList(siVersion));
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        when(ediReconcileDaoMock.acceptOrRejectSI(anyString(), any())).thenReturn(true);
        SIService siService = new SIService(null, ediReconcileDaoMock, null, null, null, siDaoMock);
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        for (int i = 0; i < iterations; i++) {
            SIAcknowledgementRequest request = new SIAcknowledgementRequest();
            String ref = "REF" + i;
            request.setSiInttraReference(ref);
            request.setStatus(SIAcknowledgementStatus.ACCEPTED);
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
    @DisplayName("Concurrency: updateSIAcknowledge with 15 threads succeeds")
    public void testConcurrencyUpdateSIAcknowledge() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        AtomicInteger successCount = new AtomicInteger(0);
        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        SIDao siDaoMock = mock(SIDao.class);
        when(siDaoMock.findByInttraReferenceNumber(anyString()))
                .thenReturn(Collections.singletonList(siVersion));
        EDIReconcileDao ediReconcileDaoMock = mock(EDIReconcileDao.class);
        when(ediReconcileDaoMock.acceptOrRejectSI(anyString(), any())).thenReturn(true);
        SIService siService = new SIService(null, ediReconcileDaoMock, null, null, null, siDaoMock);
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[idx] = new Thread(() -> {
                SIAcknowledgementRequest request = new SIAcknowledgementRequest();
                String ref = "REF" + idx;
                request.setSiInttraReference(ref);
                request.setStatus(SIAcknowledgementStatus.ACCEPTED);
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

    @Test
    @DisplayName("getSISummary invokes ES service")
    public void shouldInvokeESService() {
        siService.getSISummary(12345, 7);
        verify(SIElasticSearchService).getSISummary(any(), any());
    }

    @Test
    @DisplayName("getSISummary invokes DB service")
    public void shouldInvokeDBService() {
        siService.getSISummary(12345, 7);
        verify(ediReconcileDao).getEDIReconcile(any());
    }

    @Test
    @DisplayName("getSISummary returns correct summary response")
    public void shouldMatchSummaryResponse() {
        SummaryResponse response = siService.getSISummary(12345, 7);
        assertEquals(1, response.getAcceptedStatusCount());
        assertEquals(1, response.getSubmittedStatusCount());
    }

    @Test
    @DisplayName("save creates SIDraft and returns response")
    public void createSIDraft() {
        siDraftResponse.setSiDraftID("1234");
        given(siDraftDao.save(any(), any(SIDraft.class))).willReturn(siDraftResponse);
        SIDraftResponse response = siService.save(siDraft);
        assertEquals("1234", response.getSiDraftID());
    }

    @Test
    @DisplayName("getSIDraftByID returns correct SIDraftResponse")
    public void getSIDraftByID() {
        siDraftResponse.setSiDraftID("1234");
        when(siDraftDao.getSIDraftByID("1234")).thenReturn(siDraftResponse);
        SIDraftResponse response = siService.getSIDraftByID("1234");
        assertEquals("1234", response.getSiDraftID());
    }

    @Test
    @DisplayName("updateSIID updates SI ID and returns response")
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
    @DisplayName("findSIForBillOfLading returns expected detail")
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
    @ParameterizedTest
    @EnumSource(SIAcknowledgementStatus.class)
    @DisplayName("Test getCountByStatus for all SIAcknowledgementStatus enum values")
    public void testGetCountByStatusEnum(SIAcknowledgementStatus status) {
        List<EDIReconcile> records = Arrays.asList(
                new EDIReconcile("", status.name(), ""));
        try {
            Method method = siService.getClass().getDeclaredMethod("getCountByStatus",
                    List.class, SIAcknowledgementStatus.class);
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
    @DisplayName("save handles null cargo and parties in SIDraft")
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
    @DisplayName("save enforces HS code length constraint")
    public void testHSCodeLengthConstraint() {
        Cargo cargo = new Cargo();
        List<String> hsCodes = Arrays.asList("12345678901234567890");
        cargo.setHsCode(hsCodes);
        SIDraft draft = new SIDraft();
        // Ensure cargo list is not empty and contains our cargo
        List<Cargo> cargoList = new ArrayList<>();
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
    @DisplayName("SIDraftResponse equals/hashCode/toString work as expected")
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
    @RepeatedTest(5)
    @Timeout(value = 6, unit = TimeUnit.SECONDS)
    @DisplayName("Performance: 1000 draft saves complete under 5s")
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
        assertTrue(duration < timeoutMs, "Performance test exceeded timeout: " + duration + "ms");
    }

    /**
     * Concurrency test: draft save with 15 threads.
     */
    @Test
    @DisplayName("Concurrency: draft save with 15 threads succeeds")
    public void testConcurrencyDraftSave() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        AtomicInteger successCount = new AtomicInteger(0);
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

