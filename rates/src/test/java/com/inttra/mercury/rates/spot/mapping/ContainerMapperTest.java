package com.inttra.mercury.rates.spot.mapping;

import com.inttra.mercury.rates.networkservices.containertype.ContainerTypeClient;
import com.inttra.mercury.rates.networkservices.containertype.model.ContainerType;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskContainerClient;
import com.inttra.mercury.rates.spot.model.maersk.Container;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContainerMapperTest {

    @Mock
    private MaerskContainerClient maerskContainerClient;

    @Mock
    private ContainerTypeClient inttraContainerTypeClient;

    private ContainerMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ContainerMapper(maerskContainerClient, inttraContainerTypeClient);
    }

    @Test
    void getContainerNameFromIsoType_shouldReturnName_whenFoundByIsoCode() {
        // Given
        String isoCode = "42G1";
        Container container = new Container();
        container.setIso(isoCode);
        container.setName("40ft High Cube");
        
        List<Container> containers = new ArrayList<>();
        containers.add(container);
        
        when(maerskContainerClient.getContainers()).thenReturn(containers);

        // When
        String result = mapper.getContainerNameFromIsoType(isoCode);

        // Then
        assertThat(result).isEqualTo("40ft High Cube");
    }

    @Test
    void getContainerNameFromIsoType_shouldReturnName_whenFoundByName() {
        // Given
        String containerName = "40HC";
        Container container = new Container();
        container.setName(containerName);
        
        List<Container> containers = new ArrayList<>();
        containers.add(container);
        
        when(maerskContainerClient.getContainers()).thenReturn(containers);

        // When
        String result = mapper.getContainerNameFromIsoType(containerName);

        // Then
        assertThat(result).isEqualTo(containerName);
    }

    @Test
    void getContainerNameFromIsoType_shouldFallbackToInttraType_whenNotFoundInMaersk() {
        // Given
        String isoCode = "22G1";
        Container maerskContainer = new Container();
        maerskContainer.setGroupCode("GRP1");
        maerskContainer.setName("20ft Standard");
        
        ContainerType inttraType = new ContainerType();
        inttraType.setTypeCode(isoCode);
        inttraType.setGroupCode("GRP1");
        
        List<Container> containers = new ArrayList<>();
        containers.add(maerskContainer);
        
        when(maerskContainerClient.getContainers()).thenReturn(containers);
        when(inttraContainerTypeClient.getContainerGroupType(isoCode)).thenReturn(Optional.of(inttraType));

        // When
        String result = mapper.getContainerNameFromIsoType(isoCode);

        // Then
        assertThat(result).isEqualTo("20ft Standard");
    }

    @Test
    void getContainerNameFromIsoType_shouldThrowException_whenIsoCodeIsBlank() {
        // When/Then
        assertThatThrownBy(() -> mapper.getContainerNameFromIsoType(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ISO Container Code cannot be blank");
    }

    @Test
    void getContainerNameFromIsoType_shouldThrowException_whenIsoCodeIsNull() {
        // When/Then
        assertThatThrownBy(() -> mapper.getContainerNameFromIsoType(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ISO Container Code cannot be blank");
    }

    @Test
    void getContainerNameFromIsoType_shouldThrowException_whenNotFoundAnywhere() {
        // Given
        String isoCode = "INVALID";
        
        when(maerskContainerClient.getContainers()).thenReturn(new ArrayList<>());
        when(inttraContainerTypeClient.getContainerGroupType(isoCode)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> mapper.getContainerNameFromIsoType(isoCode))
                .isInstanceOf(IllegalArgumentException.class);                
    }

    @Test
    void getMaerskContainerFromIsoCode_shouldReturnContainer_whenFound() {
        // Given
        String isoCode = "42G1";
        Container container = new Container();
        container.setIso(isoCode);
        
        List<Container> containers = new ArrayList<>();
        containers.add(container);
        
        when(maerskContainerClient.getContainers()).thenReturn(containers);

        // When
        Container result = mapper.getMaerskContainerFromIsoCode(isoCode);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getIso()).isEqualTo(isoCode);
    }

    @Test
    void getMaerskContainerFromIsoCode_shouldReturnNull_whenNotFound() {
        // Given
        when(maerskContainerClient.getContainers()).thenReturn(new ArrayList<>());

        // When
        Container result = mapper.getMaerskContainerFromIsoCode("NOTFOUND");

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getInttraContainerTypeFromIsoCode_shouldReturnType_whenFound() {
        // Given
        String isoCode = "42G1";
        ContainerType type = new ContainerType();
        type.setTypeCode(isoCode);
        
        when(inttraContainerTypeClient.getContainerGroupType(isoCode)).thenReturn(Optional.of(type));

        // When
        ContainerType result = mapper.getInttraContainerTypeFromIsoCode(isoCode);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTypeCode()).isEqualTo(isoCode);
    }

    @Test
    void getInttraContainerTypeFromIsoCode_shouldReturnNull_whenNotFound() {
        // Given
        when(inttraContainerTypeClient.getContainerGroupType(anyString())).thenReturn(Optional.empty());

        // When
        ContainerType result = mapper.getInttraContainerTypeFromIsoCode("NOTFOUND");

        // Then
        assertThat(result).isNull();
    }

    @Test
    void getMaerskContainerFromInttraContainerType_shouldReturnContainer_whenFound() {
        // Given
        ContainerType inttraType = new ContainerType();
        inttraType.setGroupCode("GRP1");
        
        Container maerskContainer = new Container();
        maerskContainer.setGroupCode("GRP1");
        
        List<Container> containers = new ArrayList<>();
        containers.add(maerskContainer);
        
        when(maerskContainerClient.getContainers()).thenReturn(containers);

        // When
        Container result = mapper.getMaerskContainerFromInttraContainerType(inttraType);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getGroupCode()).isEqualTo("GRP1");
    }

    @Test
    void getMaerskContainerFromInttraContainerType_shouldReturnNull_whenNotFound() {
        // Given
        ContainerType inttraType = new ContainerType();
        inttraType.setGroupCode("NOTFOUND");
        
        when(maerskContainerClient.getContainers()).thenReturn(new ArrayList<>());

        // When
        Container result = mapper.getMaerskContainerFromInttraContainerType(inttraType);

        // Then
        assertThat(result).isNull();
    }
}
