package com.inttra.mercury.shippinginstruction.repository;

import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.persistence.InttraSIMapper;
import com.inttra.mercury.shippinginstruction.persistence.SIInttraRepository;
import com.inttra.mercury.shippinginstruction.service.SIService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SIInttraRepositoryTest {
    private SIService siService;

    private SIDraftDao siDraftDao;

    private SIDraft siDraft;

    private SIDraftResponse siDraftResponse;

    @Mock
    private InttraSIMapper inttraSIMapper;

    private SIInttraRepository siInttraRepository;

    @Before
    public void setUp() {
        siDraftResponse = SIDraftResponse.builder().siDraft(siDraft).build();
        siInttraRepository = new SIInttraRepository(inttraSIMapper);
    }

    @Test
    public void getPackageType() {
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description").edifactCode("ED").build();
        when(inttraSIMapper.getPackageTypeByCode("ANS")).thenReturn(packageType);
        PackageType packageTypeResponse = siInttraRepository.getPackageType("ANS");
        assertEquals("ANS",packageTypeResponse.getAnsiCode());
        assertNotNull(packageTypeResponse.getPackageTypeId());
    }

    @Test
    public void getPackageTypeByCode() {
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description").edifactCode("ED").build();
        when(inttraSIMapper.getPackageTypes(any())).thenReturn(Arrays.asList(packageType));
        Set<String> packageTypeSet = new HashSet<String>();
        packageTypeSet.add("ANS");
        List<PackageType> packageTypeResponse = siInttraRepository.getPackageTypesByCodes(packageTypeSet);
        assertEquals(true,packageTypeResponse.size() > 0);
    }
}
