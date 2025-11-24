package com.inttra.mercury.rates.networkservices.containertype;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.networkservices.NetworkClient;
import com.inttra.mercury.rates.networkservices.containertype.model.ContainerType;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContainerTypeClientTest {

    @Mock
    private ServiceDefinition containerTypeServiceDefinition;

    @Mock
    private NetworkClient networkClient;

    @Captor
    private ArgumentCaptor<MultivaluedMap<String, String>> paramsCaptor;

    private ContainerTypeClient containerTypeClient;

    @BeforeEach
    void setUp() {
        lenient().when(containerTypeServiceDefinition.getUri()).thenReturn("http://containertype-service/api");
        containerTypeClient = new ContainerTypeClient(containerTypeServiceDefinition, networkClient);
    }

    @Test
    void getContainersByTypeCategory_shouldReturnContainers_whenCategoriesMatch() {
        // Given
        Set<String> typeCategories = new HashSet<>(Arrays.asList("DRY", "REEFER"));
        
        ContainerType container1 = new ContainerType();
        container1.setTypeCode("20GP");
        container1.setTypeCategory("DRY");
        
        ContainerType container2 = new ContainerType();
        container2.setTypeCode("40HC");
        container2.setTypeCategory("DRY");
        
        ContainerType container3 = new ContainerType();
        container3.setTypeCode("40RH");
        container3.setTypeCategory("REEFER");
        
        ContainerType container4 = new ContainerType();
        container4.setTypeCode("20TK");
        container4.setTypeCategory("TANK");
        
        List<ContainerType> allContainers = Arrays.asList(container1, container2, container3, container4);
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(allContainers);

        // When
        List<ContainerType> result = containerTypeClient.getContainersByTypeCategory(typeCategories);

        // Then
        assertThat(result).hasSize(3);
        assertThat(result).extracting(ContainerType::getTypeCode)
                .containsExactlyInAnyOrder("20GP", "40HC", "40RH");
        assertThat(result).extracting(ContainerType::getTypeCategory)
                .containsOnly("DRY", "REEFER");
    }

    @Test
    void getContainersByTypeCategory_shouldReturnEmptyList_whenCategoriesAreNull() {
        // Given
        Set<String> typeCategories = null;

        // When
        List<ContainerType> result = containerTypeClient.getContainersByTypeCategory(typeCategories);

        // Then
        assertThat(result).isEmpty();
        verify(networkClient, never()).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getContainersByTypeCategory_shouldReturnEmptyList_whenCategoriesAreEmpty() {
        // Given
        Set<String> typeCategories = Collections.emptySet();

        // When
        List<ContainerType> result = containerTypeClient.getContainersByTypeCategory(typeCategories);

        // Then
        assertThat(result).isEmpty();
        verify(networkClient, never()).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getContainersByTypeCategory_shouldReturnEmptyList_whenNetworkClientReturnsNull() {
        // Given
        Set<String> typeCategories = new HashSet<>(Arrays.asList("DRY"));
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(null);

        // When
        List<ContainerType> result = containerTypeClient.getContainersByTypeCategory(typeCategories);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void getContainersByTypeCategory_shouldReturnEmptyList_whenNetworkClientReturnsEmptyList() {
        // Given
        Set<String> typeCategories = new HashSet<>(Arrays.asList("DRY"));
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Collections.emptyList());

        // When
        List<ContainerType> result = containerTypeClient.getContainersByTypeCategory(typeCategories);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void getContainersByTypeCategory_shouldFilterCorrectly_whenNoMatchingCategories() {
        // Given
        Set<String> typeCategories = new HashSet<>(Arrays.asList("TANK"));
        
        ContainerType container1 = new ContainerType();
        container1.setTypeCode("20GP");
        container1.setTypeCategory("DRY");
        
        ContainerType container2 = new ContainerType();
        container2.setTypeCode("40RH");
        container2.setTypeCategory("REEFER");
        
        List<ContainerType> allContainers = Arrays.asList(container1, container2);
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(allContainers);

        // When
        List<ContainerType> result = containerTypeClient.getContainersByTypeCategory(typeCategories);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void getContainersByTypeCategory_shouldUseCaching_whenCalledMultipleTimes() {
        // Given
        Set<String> typeCategories = new HashSet<>(Arrays.asList("DRY"));
        
        ContainerType container1 = new ContainerType();
        container1.setTypeCode("20GP");
        container1.setTypeCategory("DRY");
        
        List<ContainerType> allContainers = Arrays.asList(container1);
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(allContainers);

        // When
        List<ContainerType> result1 = containerTypeClient.getContainersByTypeCategory(typeCategories);
        List<ContainerType> result2 = containerTypeClient.getContainersByTypeCategory(typeCategories);

        // Then
        assertThat(result1).hasSize(1);
        assertThat(result2).hasSize(1);
        verify(networkClient, times(1)).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getContainerGroupType_shouldReturnContainer_whenTypeCodeExists() {
        // Given
        String typeCode = "20GP";
        
        ContainerType container = new ContainerType();
        container.setTypeCode("20GP");
        container.setTypeCategory("DRY");
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                paramsCaptor.capture(),
                any(GenericType.class)
        )).thenReturn(Arrays.asList(container));

        // When
        Optional<ContainerType> result = containerTypeClient.getContainerGroupType(typeCode);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getTypeCode()).isEqualTo("20GP");
        
        MultivaluedMap<String, String> capturedParams = paramsCaptor.getValue();
        assertThat(capturedParams.getFirst("typeCode")).isEqualTo("20GP");
    }

    @Test
    void getContainerGroupType_shouldReturnEmpty_whenTypeCodeIsNull() {
        // When
        Optional<ContainerType> result = containerTypeClient.getContainerGroupType(null);

        // Then
        assertThat(result).isEmpty();
        verify(networkClient, never()).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getContainerGroupType_shouldReturnEmpty_whenTypeCodeIsEmpty() {
        // When
        Optional<ContainerType> result = containerTypeClient.getContainerGroupType("");

        // Then
        assertThat(result).isEmpty();
        verify(networkClient, never()).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getContainerGroupType_shouldReturnEmpty_whenTypeCodeIsBlank() {
        // Given
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Collections.emptyList());

        // When
        Optional<ContainerType> result = containerTypeClient.getContainerGroupType("   ");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void getContainerGroupType_shouldReturnEmpty_whenNetworkClientReturnsNull() {
        // Given
        String typeCode = "20GP";
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(null);

        // When
        Optional<ContainerType> result = containerTypeClient.getContainerGroupType(typeCode);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void getContainerGroupType_shouldReturnEmpty_whenNetworkClientReturnsEmptyList() {
        // Given
        String typeCode = "20GP";
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Collections.emptyList());

        // When
        Optional<ContainerType> result = containerTypeClient.getContainerGroupType(typeCode);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void getContainerGroupType_shouldReturnEmpty_whenNetworkClientReturnsListWithNullElement() {
        // Given
        String typeCode = "20GP";
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Arrays.asList((ContainerType) null));

        // When
        Optional<ContainerType> result = containerTypeClient.getContainerGroupType(typeCode);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void getContainerGroupType_shouldUseCaching_whenCalledMultipleTimes() {
        // Given
        String typeCode = "20GP";
        
        ContainerType container = new ContainerType();
        container.setTypeCode("20GP");
        container.setTypeCategory("DRY");
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Arrays.asList(container));

        // When
        Optional<ContainerType> result1 = containerTypeClient.getContainerGroupType(typeCode);
        Optional<ContainerType> result2 = containerTypeClient.getContainerGroupType(typeCode);

        // Then
        assertThat(result1).isPresent();
        assertThat(result2).isPresent();
        verify(networkClient, times(1)).get(anyString(), any(), any(GenericType.class));
    }

    @Test
    void getContainerGroupType_shouldReturnFirstElement_whenMultipleResultsReturned() {
        // Given
        String typeCode = "20GP";
        
        ContainerType container1 = new ContainerType();
        container1.setTypeCode("20GP");
        container1.setTypeCategory("DRY");
        
        ContainerType container2 = new ContainerType();
        container2.setTypeCode("20GP");
        container2.setTypeCategory("REEFER");
        
        when(networkClient.get(
                eq("http://containertype-service/api"),
                any(MultivaluedHashMap.class),
                any(GenericType.class)
        )).thenReturn(Arrays.asList(container1, container2));

        // When
        Optional<ContainerType> result = containerTypeClient.getContainerGroupType(typeCode);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getTypeCode()).isEqualTo("20GP");
        assertThat(result.get().getTypeCategory()).isEqualTo("DRY");
    }

    @Test
    void constructor_shouldInitializeWithServiceDefinition() {
        // When
        ContainerTypeClient client = new ContainerTypeClient(containerTypeServiceDefinition, networkClient);

        // Then
        assertThat(client).isNotNull();
    }
}
