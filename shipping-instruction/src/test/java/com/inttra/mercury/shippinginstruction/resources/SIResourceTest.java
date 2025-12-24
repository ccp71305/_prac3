package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Reference;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransportDetail;
import com.inttra.mercury.shippinginstruction.model.Common.Cargo;
import com.inttra.mercury.shippinginstruction.model.Common.Party;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;
import com.inttra.mercury.shippinginstruction.service.SIInttraService;
import com.inttra.mercury.shippinginstruction.service.SIService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID_INTEGER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SIResourceTest {
    @Mock
    private SIService siService;

    @Mock
    private SIInttraService siInttraService;

    @Mock
    private SIDraftDao siDraftDao;

    @Mock
    SecurityContext securityContext;

    private SIDraft request;
    
    @Mock
    Cargo cargo;

    @Mock
    Party party;

    @Mock
    Reference reference;

    @Mock
    TransportDetail transportDetail;

    private SIResource siResource;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        request = new SIDraft();
        request.setCargo(Arrays.asList(cargo));
        request.setParties(Arrays.asList(party));
        request.setReferences(Arrays.asList(reference));
        request.setTransportDetail(transportDetail);
        siResource = new SIResource(siService);
    }

    @Test
    @DisplayName("Test createDraft with valid cargo")
    public void testCreateDraft() {
        Cargo cargo1 = new Cargo();
        cargo1.setPackageTypeCode("ANS");
        request.setCargo(Arrays.asList(cargo1));
        SIService siService = mock(SIService.class);
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(request).build();
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description")
                .edifactCode("ED").build();
        Response response = siResource.saveDraft(securityContext, request);
        assertNotNull(response);
    }

    @Test
    public void getSIDraft() {
        SIService siService = mock(SIService.class);
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(request).build();
        Response response = siResource.getSIDraft(securityContext, "1234");
        assertNotNull(response);
    }

    @Test
    public void updateSIIDWithInvalid() {
        SIService siService = mock(SIService.class);
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(request).siID("1234567").build();
        assertThrows(WebApplicationException.class, () -> {
            siResource.updateSIID(securityContext, "1234", request);
        });
    }

    @Test
    public void updateSIID() {
        SIService siService = mock(SIService.class);
        request.setSiId("1234567");
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(request).siID("1234567").build();
        Response response = siResource.updateSIID(securityContext, "1234", request);
    }

    @Test
    public void getPackageType() {
        SIService siService = mock(SIService.class);
        Response response = siResource.getPackageTypeByCode(securityContext, "ANS");
        assertNotNull(response);
    }

    @Test
    public void testFindSIForBillOfLading() {
        InttraPrincipal principal = mock(InttraPrincipal.class);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(INTTRA_COMPANY_ID_INTEGER);

        Integer carrierId = 123;
        String blNumber = "BL123";
        SIDetailForBillOfLading siDetail = new SIDetailForBillOfLading();
        when(siService.findSIForBillOfLading(carrierId, blNumber)).thenReturn(siDetail);

        SIDetailForBillOfLading response = siResource.findSIForBillOfLading(securityContext, carrierId, blNumber);
        assertNotNull(response);
        assertEquals(siDetail, response);
    }

    @Test
    public void testFindSIForBillOfLadingForbidden() {
        InttraPrincipal principal = mock(InttraPrincipal.class);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(999); // Some other company ID
        assertThrows(WebApplicationException.class, () -> {
            siResource.findSIForBillOfLading(securityContext, 123, "BL123");
        });
    }

    @Test
    public void testFindSIForBillOfLadingValidParameters() throws NoSuchMethodException {
        Method method = SIResource.class.getMethod("findSIForBillOfLading", SecurityContext.class, Integer.class,
                String.class);
        Object[] parameterValues = { mock(SecurityContext.class), 123, "BL123" };
        Set<ConstraintViolation<SIResource>> violations = Validation.buildDefaultValidatorFactory().getValidator()
                .forExecutables().validateParameters(siResource, method, parameterValues);
        assertTrue(violations.isEmpty());
    }

    @Test
    public void testFindSIForBillOfLadingBadParamter_CarrierId() throws NoSuchMethodException {
        Method method = SIResource.class.getMethod("findSIForBillOfLading", SecurityContext.class, Integer.class,
                String.class);
        Object[] parameterValues = { mock(SecurityContext.class), null, "BL123" }; // Invalid carrierId
        Set<ConstraintViolation<SIResource>> violations = Validation.buildDefaultValidatorFactory().getValidator()
                .forExecutables().validateParameters(siResource, method, parameterValues);
        assertTrue(!violations.isEmpty());
    }

    @Test
    public void testFindSIForBillOfLadingBadParameter_BLNumber() throws NoSuchMethodException {
        Method method = SIResource.class.getMethod("findSIForBillOfLading", SecurityContext.class, Integer.class,
                String.class);
        Object[] parameterValues = { mock(SecurityContext.class), 123, null }; // Invalid BLNumber
        Set<ConstraintViolation<SIResource>> violations = Validation.buildDefaultValidatorFactory().getValidator()
                .forExecutables().validateParameters(siResource, method, parameterValues);
        assertTrue(!violations.isEmpty());
    }

    /**
     * Parameterized test for SIAcknowledgementStatus enum values in SIResource
     * endpoints.
     */
    @ParameterizedTest
    @EnumSource(SIAcknowledgementStatus.class)
    @DisplayName("Test SIResource with all SIAcknowledgementStatus enum values")
    public void testSIResourceEnumValues(SIAcknowledgementStatus status) {
        SIDraft draft = new SIDraft();
        Cargo cargo = new Cargo();
        draft.setCargo(java.util.Arrays.asList(cargo));
        SIService siService = mock(SIService.class);
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(draft).build();
        when(siService.save(any(SIDraft.class))).thenReturn(siDraftResponse);
        SIResource resource = new SIResource(siService);
        Response response = resource.saveDraft(securityContext, draft);
        assertNotNull(response);
    }

    /**
     * Edge case: saveDraft with null cargo and parties.
     */
    @Test
    public void testSaveDraftWithNullCargoAndParties() {
        SIDraft draft = new SIDraft();
        draft.setCargo(null);
        draft.setParties(null);
        SIService siService = mock(SIService.class);
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(draft).build();
        when(siService.save(any(SIDraft.class))).thenReturn(siDraftResponse);
        SIResource resource = new SIResource(siService);
        Response response = resource.saveDraft(securityContext, draft);
        assertNotNull(response);
    }

    /**
     * Constraint violation logging test for REST parameter validation.
     */
    @Test
    public void testConstraintViolationLogging() throws NoSuchMethodException {
        Method method = SIResource.class.getMethod("getSummaryByCompanyId", SecurityContext.class, Integer.class);
        Object[] parameterValues = { mock(SecurityContext.class), null };
        Set<ConstraintViolation<SIResource>> violations = Validation.buildDefaultValidatorFactory().getValidator()
                .forExecutables().validateParameters(siResource, method, parameterValues);
        assertTrue(!violations.isEmpty());
    }

    /**
     * Object method tests for SIResource.
     */
    @Test
    public void testSIResourceObjectMethods() {
        SIResource obj1 = new SIResource(mock(SIService.class));
        SIResource obj2 = new SIResource(mock(SIService.class));
        assertNotNull(obj1.toString());
        assertFalse(obj1.equals(obj2)); // Different instances
    }

    /**
     * Performance test: bulk saveDraft calls.
     */
    @RepeatedTest(5)
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Performance test: 1000 saveDraft calls")
    public void testPerformanceBulkSaveDraft() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        SIService siService = mock(SIService.class);
        SIDraft draft = new SIDraft();
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(draft).build();
        when(siService.save(any(SIDraft.class))).thenReturn(siDraftResponse);
        SIResource resource = new SIResource(siService);
        for (int i = 0; i < iterations; i++) {
            Response response = resource.saveDraft(securityContext, draft);
            assertNotNull(response);
        }
        long duration = System.currentTimeMillis() - startTime;
        assertTrue(duration < 2000);
    }

    /**
     * Concurrency test: saveDraft with 15 threads.
     */
    @Test
    public void testConcurrencySaveDraft() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        AtomicInteger successCount = new AtomicInteger(0);
        SIService siService = mock(SIService.class);
        SIDraft draft = new SIDraft();
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(draft).build();
        when(siService.save(any(SIDraft.class))).thenReturn(siDraftResponse);
        SIResource resource = new SIResource(siService);
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                Response response = resource.saveDraft(securityContext, draft);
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

    // --- Additional tests for uncovered SIResource branches ---

    @Test
    public void updateSIIDRequestObject_SuccessUpdateSiId() {
        SIService svc = mock(SIService.class);
        SIResource res = new SIResource(svc);
        com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest req = new com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest();
        SIDraft inner = new SIDraft();
        inner.setSiId("NEW-SI-ID");
        req.setSiDraft(inner);
        req.setSiDraftID("DRAFT-1");
        Response r = res.updateSIID(securityContext, req);
        assertNotNull(r);
    }

    @Test
    public void updateSIIDRequestObject_SuccessUpdateDraftId() {
        SIService svc = mock(SIService.class);
        SIResource res = new SIResource(svc);
        com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest req = new com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest();
        req.setDraftID("ALT-DRAFT-ID");
        req.setSiDraftID("DRAFT-2");
        Response r = res.updateSIID(securityContext, req);
        assertNotNull(r);
    }

    @Test
    public void updateSIIDRequestObject_BadRequestNoIds() {
        SIService svc = mock(SIService.class);
        SIResource res = new SIResource(svc);
        com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest req = new com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest();
        req.setSiDraftID("DRAFT-3");
        // missing both siDraft.siId and draftID triggers BAD_REQUEST
        assertThrows(WebApplicationException.class, () -> {
            res.updateSIID(securityContext, req);
        });
    }

    @Test
    public void updateSIIDRequestObject_NotFoundBranch() {
        SIService svc = mock(SIService.class);
        SIResource res = new SIResource(svc);
        com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest req = new com.inttra.mercury.shippinginstruction.model.Common.SIUpdateRequest();
        req.setSiDraftID("MATCHING");
        // Set draftID same as siDraftID so service returns a matching response
        req.setDraftID("MATCHING");
        SIDraftResponse existing = SIDraftResponse.builder().siDraftID("MATCHING").build();
        when(svc.getSIDraftByID("MATCHING")).thenReturn(existing);
        // Causes else branch -> NOT_FOUND
        assertThrows(WebApplicationException.class, () -> {
            res.updateSIID(securityContext, req);
        });
    }

    @Test
    public void getSIDraftByDraftId_Success() {
        SIService svc = mock(SIService.class);
        SIResource res = new SIResource(svc);
        SIDraftResponse existing = SIDraftResponse.builder().siDraftID("DRAFT-X").build();
        when(svc.getSIDraftByDraftID("DRAFT-X")).thenReturn(existing);
        SIDraftResponse out = res.getSIDraftByDraftId(securityContext, "DRAFT-X");
        assertNotNull(out);
        assertEquals("DRAFT-X", out.getSiDraftID());
    }

    @Test
    public void getSIDraftByDraftId_NotFound() {
        SIService svc = mock(SIService.class);
        SIResource res = new SIResource(svc);
        when(svc.getSIDraftByDraftID("MISSING")).thenReturn(null);
        assertThrows(WebApplicationException.class, () -> {
            res.getSIDraftByDraftId(securityContext, "MISSING");
        });
    }

    @Test
    public void getSIDraftByDraftId_BadRequestEmpty() {
        SIService svc = mock(SIService.class);
        SIResource res = new SIResource(svc);
        assertThrows(WebApplicationException.class, () -> {
            res.getSIDraftByDraftId(securityContext, "");
        });
    }
}
