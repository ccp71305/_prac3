package com.inttra.mercury.booking.networkservices.referencedata;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ReferenceDataServiceTest {
    
    private NetworkServiceClient clientMock;
    
    private ServiceDefinition packageTypeDefinitionMock;
    
    private ServiceDefinition containerTypeDefinitionMock;

    ReferenceDataService referenceDataService;
    
    @BeforeEach
    public void setUp() {
        clientMock = mock(NetworkServiceClient.class);
        packageTypeDefinitionMock = mock(ServiceDefinition.class);
        containerTypeDefinitionMock = mock(ServiceDefinition.class);
        
        when(packageTypeDefinitionMock.getUri()).thenReturn("http://example.com/packageType");
        when(containerTypeDefinitionMock.getUri()).thenReturn("http://example.com/containerType");
        referenceDataService = new ReferenceDataServiceImpl(packageTypeDefinitionMock, containerTypeDefinitionMock, clientMock);
    }
    
    @Test
    public void getPackageType_returnsEmptyWhenPackageTypeListIsNull() throws Exception {
        when(clientMock.get(any(), any(), any(GenericType.class))).thenReturn(Optional.ofNullable(null));

        Optional<PackageType> packageType = referenceDataService.getPackageType(PackageTypeCodeType.EDI, "AE");
        Assertions.assertFalse(packageType.isPresent());
    }

    @Test
    public void getPackageType_returnsEmptyWhenPackageTypeListIsEmpty() throws Exception {
        when(clientMock.get(any(), any(), any(GenericType.class))).thenReturn(Optional.of(Collections.emptyList()));

        Optional<PackageType> packageType = referenceDataService.getPackageType(PackageTypeCodeType.EDI, "AE");
        Assertions.assertFalse(packageType.isPresent());
    }

    @Test
    public void getPackageType_returnsFirstPackageTypeWhenListIsNotEmpty() throws Exception {
        PackageType expectedPackageType = new PackageType();
        when(clientMock.get(any(), any(), any(GenericType.class))).thenReturn(Optional.of(Collections.singletonList(expectedPackageType)));

        Optional<PackageType> packageType = referenceDataService.getPackageType(PackageTypeCodeType.EDI, "AE");
        Assertions.assertTrue(packageType.isPresent());
        Assertions.assertEquals(packageType.get(), expectedPackageType);
    }

    @Test
    public void getContainerGroupType_returnsFirstContainerTypeWhenListIsNotEmpty() throws Exception {
        ContainerType expectedContainerType = new ContainerType();
        when(clientMock.get(any(), any(), any(GenericType.class))).thenReturn(Optional.of(Collections.singletonList(expectedContainerType)));

        Optional<ContainerType> containerType = referenceDataService.getContainerGroupType("TYPE_CODE");
        Assertions.assertTrue(containerType.isPresent());
        Assertions.assertEquals(containerType.get(), expectedContainerType);
    }

    @Test
    public void getContainersByTypeCategory_filtersResultsByTypeCategory() throws Exception {
        ContainerType matchingContainerType = new ContainerType();
        matchingContainerType.setTypeCategory("MATCHING_CATEGORY");
        ContainerType nonMatchingContainerType = new ContainerType();
        nonMatchingContainerType.setTypeCategory("NON_MATCHING_CATEGORY");
        when(clientMock.get(any(), any(), any(GenericType.class))).thenReturn(Optional.of(List.of(matchingContainerType, nonMatchingContainerType)));

        List<ContainerType> containerTypes = referenceDataService.getContainersByTypeCategory(Set.of("MATCHING_CATEGORY"));
        Assertions.assertEquals(containerTypes.size(), 1);
        Assertions.assertEquals(containerTypes.get(0), matchingContainerType);
    }
    
}
