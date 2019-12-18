package com.inttra.mercury.rates.contract.service;

import com.inttra.mercury.rates.common.SharedUtil;
import com.inttra.mercury.rates.networkservices.containertype.ContainerTypeClient;
import com.inttra.mercury.rates.networkservices.containertype.model.ContainerType;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ISOContainerToTmContainerTest {

    @Test
    public void testCsvMapper(@Mocked ContainerTypeClient containerTypeClient) {
        Map<String, ContainerType> isoContainers = new HashMap<>();
        isoContainers.put ("TVR0", ContainerType.builder().typeCode("TVR0").build());
        isoContainers.put ("TV40", ContainerType.builder().typeCode("TV40").build());
        isoContainers.put ("T6VW", ContainerType.builder().typeCode("T6VW").build());

        new Expectations() {{
            containerTypeClient.getContainerGroupType("TVR0"); result = Optional.of(isoContainers.get("TVR0"));
            containerTypeClient.getContainerGroupType("TV40"); result = Optional.of(isoContainers.get("TV40"));
            containerTypeClient.getContainerGroupType("T6VW"); result = Optional.of(isoContainers.get("T6VW"));
            containerTypeClient.getContainerGroupType(anyString); result = Optional.empty();
        }};
        ISOContainerToTmContainer isoContainerToTmContainer = new ISOContainerToTmContainer(containerTypeClient);
        Set<ContainerType> containerTypes = isoContainerToTmContainer.getIsoContainerCodes();
        assertEquals(3, containerTypes.size());
        assertTrue(containerTypes.contains(isoContainers.get("TVR0")));
    }

    @Test
    public void testNoDataCsvMapper(@Mocked ContainerTypeClient containerTypeClient,
                                    @Mocked final org.slf4j.LoggerFactory loggerFactory,
                                    @Mocked final org.slf4j.Logger logger) {
        new MockUp<SharedUtil>() {
            @Mock
            public String getResourceAsString(ClassLoader classLoader, String resource) {
                return "\"ISOCode\",\"containerSize\",\"containerType\"\n\n\n";
            }
        };

        new Expectations() {{
            containerTypeClient.getContainerGroupType("ISOCode"); result = Optional.empty();
        }};
        ISOContainerToTmContainer isoContainerToTmContainer = new ISOContainerToTmContainer(containerTypeClient);
        Set<ContainerType> containerTypes = isoContainerToTmContainer.getIsoContainerCodes();
        assertEquals(0, containerTypes.size());

        new Verifications() {{
            logger.warn(anyString); times=2;
        }};
    }
}
