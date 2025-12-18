package com.inttra.mercury.common.networkservices.referencedata;

import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageTypeCodeType;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReferenceDataServiceImplTest {

    @Mock
    private NetworkServiceClient client;

    @Mock
    private ServiceDefinition packageTypeDefinition;

    @Mock
    private ServiceDefinition containerTypeDefinition;

    private ReferenceDataServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReferenceDataServiceImpl(packageTypeDefinition, containerTypeDefinition, client);
    }

    @Test
    void testGetPackageType_Success() {
        PackageType packageType = PackageType.builder()
                .id(1)
                .standardName("Package")
                .build();

        when(packageTypeDefinition.getUri()).thenReturn("http://refdata-service/packagetype");
        when(client.get(eq("http://refdata-service/packagetype"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.singletonList(packageType)));

        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.EDI, "PK");

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("Package", result.get().getStandardName());

        verify(client).get(eq("http://refdata-service/packagetype"), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    void testGetPackageType_NullCodeType() {
        Optional<PackageType> result = service.getPackageType(null, "PK");

        assertFalse(result.isPresent());
        verifyNoInteractions(client);
    }

    @Test
    void testGetPackageType_NullCodeValue() {
        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.EDI, null);

        assertFalse(result.isPresent());
        verifyNoInteractions(client);
    }

    @Test
    void testGetPackageType_EmptyCodeValue() {
        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.EDI, "");

        assertFalse(result.isPresent());
        verifyNoInteractions(client);
    }

    @Test
    void testGetPackageType_EmptyList() {
        when(packageTypeDefinition.getUri()).thenReturn("http://refdata-service/packagetype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.StandardName, "Box");

        assertFalse(result.isPresent());
    }

    @Test
    void testGetPackageType_NullInList() {
        when(packageTypeDefinition.getUri()).thenReturn("http://refdata-service/packagetype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList((PackageType) null)));

        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.ShortName, "BX");

        assertFalse(result.isPresent());
    }

    @Test
    void testGetPackageType_NoResult() {
        when(packageTypeDefinition.getUri()).thenReturn("http://refdata-service/packagetype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.Xml, "PKG");

        assertFalse(result.isPresent());
    }

    @Test
    void testGetPackageType_MultipleResults_ReturnsFirst() {
        PackageType packageType1 = PackageType.builder().id(1).standardName("Package 1").build();
        PackageType packageType2 = PackageType.builder().id(2).standardName("Package 2").build();

        when(packageTypeDefinition.getUri()).thenReturn("http://refdata-service/packagetype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(packageType1, packageType2)));

        Optional<PackageType> result = service.getPackageType(PackageTypeCodeType.X12, "PK");

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("Package 1", result.get().getStandardName());
    }

    @Test
    void testGetContainerGroupType_Success() {
        ContainerType containerType = ContainerType.builder()
                .id(1)
                .typeCode("20GP")
                .build();

        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(eq("http://refdata-service/containertype"), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.singletonList(containerType)));

        Optional<ContainerType> result = service.getContainerGroupType("20GP");

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("20GP", result.get().getTypeCode());

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq("http://refdata-service/containertype"), paramsCaptor.capture(), any(GenericType.class));

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        assertEquals("20GP", capturedParams.getFirst("typeCode"));
    }

    @Test
    void testGetContainerGroupType_NullTypeCode() {
        Optional<ContainerType> result = service.getContainerGroupType(null);

        assertFalse(result.isPresent());
        verifyNoInteractions(client);
    }

    @Test
    void testGetContainerGroupType_EmptyTypeCode() {
        Optional<ContainerType> result = service.getContainerGroupType("");

        assertFalse(result.isPresent());
        verifyNoInteractions(client);
    }

    @Test
    void testGetContainerGroupType_EmptyList() {
        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        Optional<ContainerType> result = service.getContainerGroupType("40HC");

        assertFalse(result.isPresent());
    }

    @Test
    void testGetContainerGroupType_NullInList() {
        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList((ContainerType) null)));

        Optional<ContainerType> result = service.getContainerGroupType("45R1");

        assertFalse(result.isPresent());
    }

    @Test
    void testGetContainerGroupType_NoResult() {
        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        Optional<ContainerType> result = service.getContainerGroupType("UNKNOWN");

        assertFalse(result.isPresent());
    }

    @Test
    void testGetContainerGroupType_MultipleResults_ReturnsFirst() {
        ContainerType containerType1 = ContainerType.builder().id(1).typeCode("20GP").build();
        ContainerType containerType2 = ContainerType.builder().id(2).typeCode("20GP").build();

        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(containerType1, containerType2)));

        Optional<ContainerType> result = service.getContainerGroupType("20GP");

        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
    }

    @Test
    void testGetContainersByTypeCategory_Success() {
        Set<String> categories = new HashSet<>(Arrays.asList("DRY", "REEFER"));

        ContainerType ct1 = ContainerType.builder().id(1).typeCode("20GP").typeCategory("DRY").build();
        ContainerType ct2 = ContainerType.builder().id(2).typeCode("40HC").typeCategory("DRY").build();
        ContainerType ct3 = ContainerType.builder().id(3).typeCode("20RF").typeCategory("REEFER").build();
        ContainerType ct4 = ContainerType.builder().id(4).typeCode("20TK").typeCategory("TANK").build();

        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(ct1, ct2, ct3, ct4)));

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(ct -> ct.getTypeCode().equals("20GP")));
        assertTrue(result.stream().anyMatch(ct -> ct.getTypeCode().equals("40HC")));
        assertTrue(result.stream().anyMatch(ct -> ct.getTypeCode().equals("20RF")));
        assertFalse(result.stream().anyMatch(ct -> ct.getTypeCode().equals("20TK")));
    }

    @Test
    void testGetContainersByTypeCategory_NullCategories() {
        List<ContainerType> result = service.getContainersByTypeCategory(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verifyNoInteractions(client);
    }

    @Test
    void testGetContainersByTypeCategory_EmptyCategories() {
        List<ContainerType> result = service.getContainersByTypeCategory(Collections.emptySet());

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verifyNoInteractions(client);
    }

    @Test
    void testGetContainersByTypeCategory_NoResults() {
        Set<String> categories = new HashSet<>(Collections.singletonList("DRY"));

        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetContainersByTypeCategory_EmptyResultList() {
        Set<String> categories = new HashSet<>(Collections.singletonList("DRY"));

        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetContainersByTypeCategory_NoMatches() {
        Set<String> categories = new HashSet<>(Collections.singletonList("UNKNOWN"));

        ContainerType ct1 = ContainerType.builder().id(1).typeCode("20GP").typeCategory("DRY").build();
        ContainerType ct2 = ContainerType.builder().id(2).typeCode("20RF").typeCategory("REEFER").build();

        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(ct1, ct2)));

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetContainersByTypeCategory_SingleCategory() {
        Set<String> categories = new HashSet<>(Collections.singletonList("REEFER"));

        ContainerType ct1 = ContainerType.builder().id(1).typeCode("20GP").typeCategory("DRY").build();
        ContainerType ct2 = ContainerType.builder().id(2).typeCode("20RF").typeCategory("REEFER").build();
        ContainerType ct3 = ContainerType.builder().id(3).typeCode("40RF").typeCategory("REEFER").build();

        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(ct1, ct2, ct3)));

        List<ContainerType> result = service.getContainersByTypeCategory(categories);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(ct -> ct.getTypeCategory().equals("REEFER")));
    }

    @Test
    void testGetContainersByTypeCategory_ParametersNotSet() {
        Set<String> categories = new HashSet<>(Collections.singletonList("DRY"));

        when(containerTypeDefinition.getUri()).thenReturn("http://refdata-service/containertype");
        when(client.get(anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        service.getContainersByTypeCategory(categories);

        ArgumentCaptor<MultivaluedHashMap> paramsCaptor = ArgumentCaptor.forClass(MultivaluedHashMap.class);
        verify(client).get(eq("http://refdata-service/containertype"), paramsCaptor.capture(), any(GenericType.class));

        MultivaluedHashMap<String, String> capturedParams = paramsCaptor.getValue();
        assertTrue(capturedParams.isEmpty());
    }
}

