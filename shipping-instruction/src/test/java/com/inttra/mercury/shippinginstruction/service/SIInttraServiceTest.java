package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.shippinginstruction.dao.EDIReconcile;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Reference;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransportDetail;
import com.inttra.mercury.shippinginstruction.model.Common.Cargo;
import com.inttra.mercury.shippinginstruction.model.Common.Party;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.persistence.SIInttraRepository;
import com.inttra.mercury.shippinginstruction.resources.SummaryResponse;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SIInttraServiceTest {

    private SIInttraService siInttraService;
    @Mock
    private SIInttraRepository siInttraRepository;

    @Before
    public void setUp() {
        siInttraService = new SIInttraService(siInttraRepository);
    }

    @Test
    public void getPackageTypesByCodes() {
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description").edifactCode("ED").build();
        when(siInttraRepository.getPackageTypesByCodes(any())).thenReturn(Arrays.asList(packageType));
        Set<String> packageTypeCodes = new HashSet<String>();
        packageTypeCodes.add("ANS");
        packageTypeCodes.add("ED");
        Map<String,PackageType>  packageTypeMap = siInttraService.getPackageTypesByCodes(packageTypeCodes);
        assertEquals(2,packageTypeMap.size());
    }

    @Test
    public void getPackageTypeByCodes() {
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description").edifactCode("ED").build();
        when(siInttraRepository.getPackageType(any())).thenReturn(packageType);
        PackageType packageTypeResponse = siInttraService.getPackageType("ANS");
        assertEquals("ANS",packageTypeResponse.getAnsiCode());
    }
}
