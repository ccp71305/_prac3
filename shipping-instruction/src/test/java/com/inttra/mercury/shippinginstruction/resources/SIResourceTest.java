package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Reference;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransportDetail;
import com.inttra.mercury.shippinginstruction.model.Common.Cargo;
import com.inttra.mercury.shippinginstruction.model.Common.Party;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;
import com.inttra.mercury.shippinginstruction.service.SIInttraService;
import com.inttra.mercury.shippinginstruction.service.SIService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;

import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID_INTEGER;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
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

    @Before
    public void setUp() {
        request = new SIDraft();
        request.setCargo(Arrays.asList(cargo));
        request.setParties(Arrays.asList(party));
        request.setReferences(Arrays.asList(reference));
        request.setTransportDetail(transportDetail);
        siResource = new SIResource(siService);
    }

    @Test
    public void createDraft() {
        Cargo cargo1 = new Cargo();
        cargo1.setPackageTypeCode("ANS");
        request.setCargo(Arrays.asList(cargo1));
        SIService siService = mock(SIService.class);
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(request).build();
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description").edifactCode("ED").build();
        Response response = siResource.saveDraft(securityContext,request);
        assertNotNull(response);
    }

    @Test
    public void getSIDraft() {
        SIService siService = mock(SIService.class);
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(request).build();
        Response response = siResource.getSIDraft(securityContext,"1234");
        assertNotNull(response);
    }

    @Test(expected = WebApplicationException.class)
    public void updateSIIDWithInvalid() {
        SIService siService = mock(SIService.class);
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(request).siID("1234567").build();
        Response response = siResource.updateSIID(securityContext,"1234",request);
    }

    @Test
    public void updateSIID() {
        SIService siService = mock(SIService.class);
        request.setSiId("1234567");
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(request).siID("1234567").build();
        Response response = siResource.updateSIID(securityContext,"1234",request);
    }

    @Test
    public void getPackageType() {
        SIService siService = mock(SIService.class);
        Response response = siResource.getPackageTypeByCode(securityContext,"ANS");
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

    @Test(expected = WebApplicationException.class)
    public void testFindSIForBillOfLadingForbidden() {
        InttraPrincipal principal = mock(InttraPrincipal.class);
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(999); // Some other company ID

        siResource.findSIForBillOfLading(securityContext, 123, "BL123");
    }

    @Test
    public void testFindSIForBillOfLadingValidParameters() throws NoSuchMethodException {
        Method method = SIResource.class.getMethod("findSIForBillOfLading", SecurityContext.class, Integer.class, String.class);
        Object[] parameterValues = { mock(SecurityContext.class), 123, "BL123" };
        Set<ConstraintViolation<SIResource>> violations = Validation.buildDefaultValidatorFactory().getValidator().forExecutables().validateParameters(siResource, method, parameterValues);
        assertTrue(violations.isEmpty());
    }

    @Test
    public void testFindSIForBillOfLadingBadParamter_CarrierId() throws NoSuchMethodException {
        Method method = SIResource.class.getMethod("findSIForBillOfLading", SecurityContext.class, Integer.class, String.class);
        Object[] parameterValues = { mock(SecurityContext.class), null, "BL123" }; // Invalid carrierId
        Set<ConstraintViolation<SIResource>> violations = Validation.buildDefaultValidatorFactory().getValidator().forExecutables().validateParameters(siResource, method, parameterValues);
        assertTrue(!violations.isEmpty());
    }

    @Test
    public void testFindSIForBillOfLadingBadParameter_BLNumber() throws NoSuchMethodException {
        Method method = SIResource.class.getMethod("findSIForBillOfLading", SecurityContext.class, Integer.class, String.class);
        Object[] parameterValues = { mock(SecurityContext.class), 123, null }; // Invalid BLNumber
        Set<ConstraintViolation<SIResource>> violations = Validation.buildDefaultValidatorFactory().getValidator().forExecutables().validateParameters(siResource, method, parameterValues);
        assertTrue(!violations.isEmpty());
    }
}
