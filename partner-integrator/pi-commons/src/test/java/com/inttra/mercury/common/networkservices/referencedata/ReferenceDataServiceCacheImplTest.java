package com.inttra.mercury.common.networkservices.referencedata;

import com.inttra.mercury.common.networkservices.ServiceCache;
import com.inttra.mercury.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageTypeCodeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReferenceDataServiceCacheImplTest {

    @Mock
    private ServiceCache<String, ContainerType> containerTypeCache;

    @Mock
    private ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache;

    @Mock
    private ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache;

    private ReferenceDataServiceCacheImpl service;

    @BeforeEach
    void setUp() {
        service = new ReferenceDataServiceCacheImpl(containerTypeCache, containerTypeByCategoryCache, packageTypeCache);
    }

    @Test
    void testGetPackageType_Success() {
        PackageType packageType = PackageType.builder()
                .id(1)
                .standardName("Package")
                .build();

        PackageTypeCacheKey expectedKey = new PackageTypeCacheKey(PackageTypeCodeType.EDI, "PK");
        when(packageTypeCache.getValue(expectedKey)).thenReturn(Optional.of(packageType));

        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.EDI, "PK");

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("Package", result.get().getStandardName());
        verify(packageTypeCache).getValue(expectedKey);
    }

    @Test
    void testGetPackageType_NullCodeValue() {
        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.EDI, null);

        assertFalse(result.isPresent());
        verifyNoInteractions(packageTypeCache);
    }

    @Test
    void testGetPackageType_EmptyCodeValue() {
        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.EDI, "");

        assertFalse(result.isPresent());
        verifyNoInteractions(packageTypeCache);
    }

    @Test
    void testGetPackageType_WhitespaceCodeValue() {
        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.EDI, "   ");

        assertFalse(result.isPresent());
        verifyNoInteractions(packageTypeCache);
    }

    @Test
    void testGetPackageType_NotFoundInCache() {
        PackageTypeCacheKey expectedKey = new PackageTypeCacheKey(PackageTypeCodeType.X12, "BOX");
        when(packageTypeCache.getValue(expectedKey)).thenReturn(Optional.empty());

        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.X12, "BOX");

        assertFalse(result.isPresent());
        verify(packageTypeCache).getValue(expectedKey);
    }

    @Test
    void testGetPackageType_WithDifferentCodeTypes() {
        // Test with StandardName
        PackageType packageType1 = PackageType.builder().id(1).build();
        PackageTypeCacheKey key1 = new PackageTypeCacheKey(PackageTypeCodeType.StandardName, "Box");
        when(packageTypeCache.getValue(key1)).thenReturn(Optional.of(packageType1));

        Optional<PackageType> result1 = service.getPackageType(PackageTypeCodeType.StandardName, "Box");
        assertTrue(result1.isPresent());

        // Test with ShortName
        PackageType packageType2 = PackageType.builder().id(2).build();
        PackageTypeCacheKey key2 = new PackageTypeCacheKey(PackageTypeCodeType.ShortName, "BX");
        when(packageTypeCache.getValue(key2)).thenReturn(Optional.of(packageType2));

        Optional<PackageType> result2 = service.getPackageType(PackageTypeCodeType.ShortName, "BX");
        assertTrue(result2.isPresent());

        // Test with Xml
        PackageType packageType3 = PackageType.builder().id(3).build();
        PackageTypeCacheKey key3 = new PackageTypeCacheKey(PackageTypeCodeType.Xml, "PKG");
        when(packageTypeCache.getValue(key3)).thenReturn(Optional.of(packageType3));

        Optional<PackageType> result3 = service.getPackageType(PackageTypeCodeType.Xml, "PKG");
        assertTrue(result3.isPresent());
    }

    @Test
    void testGetContainerGroupType_Success() {
        ContainerType containerType = ContainerType.builder()
                .id(1)
                .typeCode("20GP")
                .build();

        when(containerTypeCache.getValue("20GP")).thenReturn(Optional.of(containerType));

        Optional<ContainerType> result = service.getContainerGroupType("20GP");

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("20GP", result.get().getTypeCode());
        verify(containerTypeCache).getValue("20GP");
    }

    @Test
    void testGetContainerGroupType_NullTypeCode() {
        Optional<ContainerType> result = service.getContainerGroupType(null);

        assertFalse(result.isPresent());
        verifyNoInteractions(containerTypeCache);
    }

    @Test
    void testGetContainerGroupType_EmptyTypeCode() {
        Optional<ContainerType> result = service.getContainerGroupType("");

        assertFalse(result.isPresent());
        verifyNoInteractions(containerTypeCache);
    }

    @Test
    void testGetContainerGroupType_WhitespaceTypeCode() {
        Optional<ContainerType> result = service.getContainerGroupType("   ");

        assertFalse(result.isPresent());
        verifyNoInteractions(containerTypeCache);
    }

    @Test
    void testGetContainerGroupType_NotFoundInCache() {
        when(containerTypeCache.getValue("40HC")).thenReturn(Optional.empty());

        Optional<ContainerType> result = service.getContainerGroupType("40HC");

        assertFalse(result.isPresent());
        verify(containerTypeCache).getValue("40HC");
    }

    @Test
    void testGetContainerGroupType_MultipleCalls() {
        ContainerType ct1 = ContainerType.builder().id(1).typeCode("20GP").build();
        ContainerType ct2 = ContainerType.builder().id(2).typeCode("40HC").build();
        ContainerType ct3 = ContainerType.builder().id(3).typeCode("20RF").build();

        when(containerTypeCache.getValue("20GP")).thenReturn(Optional.of(ct1));
        when(containerTypeCache.getValue("40HC")).thenReturn(Optional.of(ct2));
        when(containerTypeCache.getValue("20RF")).thenReturn(Optional.of(ct3));

        assertEquals(1, service.getContainerGroupType("20GP").get().getId());
        assertEquals(2, service.getContainerGroupType("40HC").get().getId());
        assertEquals(3, service.getContainerGroupType("20RF").get().getId());
    }

    @Test
    void testGetContainersByTypeCategory_Success() {
        Set<String> categories = new HashSet<>(Arrays.asList("DRY", "REEFER"));
        ContainerTypeCategoryCacheKey expectedKey = new ContainerTypeCategoryCacheKey(categories);

        ContainerType ct1 = ContainerType.builder().id(1).typeCode("20GP").build();
        ContainerType ct2 = ContainerType.builder().id(2).typeCode("40HC").build();
        ContainerType ct3 = ContainerType.builder().id(3).typeCode("20RF").build();
        List<ContainerType> containerTypes = Arrays.asList(ct1, ct2, ct3);

        when(containerTypeByCategoryCache.getValue(expectedKey)).thenReturn(Optional.of(containerTypes));

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
        assertEquals(3, result.get(2).getId());
        verify(containerTypeByCategoryCache).getValue(expectedKey);
    }

    @Test
    void testGetContainersByTypeCategory_NullCategories() {
        List<ContainerType> result = service.getContainersByTypeCategory(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verifyNoInteractions(containerTypeByCategoryCache);
    }

    @Test
    void testGetContainersByTypeCategory_EmptyCategories() {
        List<ContainerType> result = service.getContainersByTypeCategory(Collections.emptySet());

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verifyNoInteractions(containerTypeByCategoryCache);
    }

    @Test
    void testGetContainersByTypeCategory_NotFoundInCache() {
        Set<String> categories = new HashSet<>(Collections.singletonList("DRY"));
        ContainerTypeCategoryCacheKey expectedKey = new ContainerTypeCategoryCacheKey(categories);

        when(containerTypeByCategoryCache.getValue(expectedKey)).thenReturn(Optional.empty());

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(containerTypeByCategoryCache).getValue(expectedKey);
    }

    @Test
    void testGetContainersByTypeCategory_SingleCategory() {
        Set<String> categories = new HashSet<>(Collections.singletonList("REEFER"));
        ContainerTypeCategoryCacheKey expectedKey = new ContainerTypeCategoryCacheKey(categories);

        ContainerType ct = ContainerType.builder().id(1).typeCode("20RF").build();
        List<ContainerType> containerTypes = Collections.singletonList(ct);

        when(containerTypeByCategoryCache.getValue(expectedKey)).thenReturn(Optional.of(containerTypes));

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
    }

    @Test
    void testGetContainersByTypeCategory_EmptyResultFromCache() {
        Set<String> categories = new HashSet<>(Collections.singletonList("UNKNOWN"));
        ContainerTypeCategoryCacheKey expectedKey = new ContainerTypeCategoryCacheKey(categories);

        when(containerTypeByCategoryCache.getValue(expectedKey)).thenReturn(Optional.of(Collections.emptyList()));

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(containerTypeByCategoryCache).getValue(expectedKey);
    }

    @Test
    void testGetContainersByTypeCategory_MultipleCategories() {
        Set<String> categories = new HashSet<>(Arrays.asList("DRY", "REEFER", "TANK"));
        ContainerTypeCategoryCacheKey expectedKey = new ContainerTypeCategoryCacheKey(categories);

        List<ContainerType> containerTypes = Arrays.asList(
                ContainerType.builder().id(1).build(),
                ContainerType.builder().id(2).build(),
                ContainerType.builder().id(3).build(),
                ContainerType.builder().id(4).build(),
                ContainerType.builder().id(5).build()
        );

        when(containerTypeByCategoryCache.getValue(expectedKey)).thenReturn(Optional.of(containerTypes));

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertEquals(5, result.size());
    }

    @Test
    void testConstructor_AllCachesInjected() {
        // Verify the constructor properly assigns all caches
        ReferenceDataServiceCacheImpl newService = new ReferenceDataServiceCacheImpl(
                containerTypeCache,
                containerTypeByCategoryCache,
                packageTypeCache
        );

        assertNotNull(newService);

        // Verify we can call methods on the new instance
        when(containerTypeCache.getValue("TEST")).thenReturn(Optional.empty());
        Optional<ContainerType> result = newService.getContainerGroupType("TEST");
        assertFalse(result.isPresent());
    }
}

