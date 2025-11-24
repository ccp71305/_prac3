package com.inttra.mercury.rates.contract.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import com.inttra.mercury.rates.common.SharedUtil;
import com.inttra.mercury.rates.networkservices.containertype.ContainerTypeClient;
import com.inttra.mercury.rates.networkservices.containertype.model.ContainerType;

public class ISOContainerToTmContainerTest {

    ContainerTypeClient containerTypeClient;
    ISOContainerToTmContainer isoContainerToTmContainer;

    @Test
    public void testCsvMapper() {
        Map<String, ContainerType> isoContainers = new HashMap<>();
        isoContainers.put ("TVR0", ContainerType.builder().typeCode("TVR0").build());
        isoContainers.put ("TV40", ContainerType.builder().typeCode("TV40").build());
        isoContainers.put ("T6VW", ContainerType.builder().typeCode("T6VW").build());
        containerTypeClient = mock(ContainerTypeClient.class);
        when(containerTypeClient.getContainerGroupType(eq("TVR0"))).thenReturn(Optional.of(isoContainers.get("TVR0")));
        when(containerTypeClient.getContainerGroupType(eq("TV40"))).thenReturn(Optional.of(isoContainers.get("TV40")));
        when(containerTypeClient.getContainerGroupType(eq("T6VW"))).thenReturn(Optional.of(isoContainers.get("T6VW")));

        when(containerTypeClient.getContainerGroupType(argThat(val -> !(Arrays.asList("TVR0", "TV40", "T6VW").contains(val)))))
          .thenReturn(Optional.empty());

        isoContainerToTmContainer = new ISOContainerToTmContainer(containerTypeClient);
        Set<ContainerType> containerTypes = isoContainerToTmContainer.getIsoContainerCodes();
        assertEquals(3, containerTypes.size());
        assertTrue(containerTypes.contains(isoContainers.get("TVR0")));
    }

    @Test
    public void testNoDataCsvMapper() {

        MockedStatic<SharedUtil> dummyStatic = Mockito.mockStatic(SharedUtil.class);
        try {
            containerTypeClient = mock(ContainerTypeClient.class);
            when(containerTypeClient.getContainerGroupType(eq("ISOCode"))).thenReturn( Optional.empty());
            dummyStatic.when(() -> SharedUtil.getResourceAsString(Mockito.any(), Mockito.anyString()))
                    .thenReturn("\"ISOCode\",\"containerSize\",\"containerType\"\n\n\n");
            isoContainerToTmContainer = new ISOContainerToTmContainer(containerTypeClient);
            Set<ContainerType> containerTypes = isoContainerToTmContainer.getIsoContainerCodes();
            assertEquals(0, containerTypes.size());
        }finally {
            dummyStatic.close();
        }



    }
}
