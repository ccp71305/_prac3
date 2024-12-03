package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class ContainerTypeServiceImplTest {

    @Mock
    NetworkServiceClient client;

    ContainerTypeServiceImpl service;

    @BeforeEach
    public void setUp() {
        ServiceDefinition definition = new ServiceDefinition();
        definition.setName("containerTypeService");
        definition.setUri("http://localhost:8080");
        service = new ContainerTypeServiceImpl(definition, client);
    }

    @Test
    void testGetContainerGroupType() {
        assertThat(service.getContainerGroupType(null)).isNotNull().isEmpty();

        List<ContainerType> containerTypes = new LinkedList<>();
        containerTypes.add(ContainerType.builder().id(1).description("con").build());
        doReturn(Optional.of(containerTypes)).when(client).get(anyString(), any(MultivaluedHashMap.class), eq(new GenericType<List<ContainerType>>(){}));
        assertThat(service.getContainerGroupType("con")).isNotNull().isNotEmpty();
    }
}