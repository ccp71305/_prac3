package com.inttra.mercury.shippinginstruction.repository;

import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.persistence.InttraSIMapper;
import com.inttra.mercury.shippinginstruction.persistence.SIInttraRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;

public class SIInttraRepositoryTest {
    @Mock
    private InttraSIMapper inttraSIMapper;

    private SIInttraRepository siInttraRepository;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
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
