package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Reference;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransportDetail;
import com.inttra.mercury.shippinginstruction.model.Common.Cargo;
import com.inttra.mercury.shippinginstruction.model.Common.Party;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.service.SIInttraService;
import com.inttra.mercury.shippinginstruction.service.SIService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import javax.ws.rs.ForbiddenException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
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
        siResource = new SIResource(siService,siInttraService);
    }

    @Test
    public void createDraft() {
        Cargo cargo1 = new Cargo();
        cargo1.setPackageTypeCode("ANS");
        request.setCargo(Arrays.asList(cargo1));
        SIService siService = mock(SIService.class);
        SIDraftResponse siDraftResponse = SIDraftResponse.builder().siDraft(request).build();
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description").edifactCode("ED").build();
        Map<String,PackageType> packageTypeMap = new HashMap<String,PackageType>();
        packageTypeMap.put("ANS",packageType);
        packageTypeMap.put("ED",packageType);
        when(siInttraService.getPackageTypesByCodes(any())).thenReturn(packageTypeMap);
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
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description").edifactCode("ED").build();
        when(siInttraService.getPackageType("ANS")).thenReturn(packageType);
        Response response = siResource.getPackageTypeByCode(securityContext,"ANS");
        assertNotNull(response);
    }
}
