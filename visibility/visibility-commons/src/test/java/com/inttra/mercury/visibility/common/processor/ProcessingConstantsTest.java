package com.inttra.mercury.visibility.common.processor;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import org.junit.jupiter.api.Test;

import java.util.Map;

public class ProcessingConstantsTest {

    @Test
    public void ceOutboundWithCompositeSortKey() {
        ContainerEventOutbound containerEventOutbound = new ContainerEventOutbound();
        containerEventOutbound.setIntegrationProfileFormatId("102");
        containerEventOutbound.setSortKey("1626983632681_e20287b5-d848-46d9-af55-600d25094237");
        containerEventOutbound.setIntegrationProfileFormatId("102");
        containerEventOutbound.setInboundContainerEventId("inboundId");
        Map<String, String> result = ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound);
        System.out.println(result);
    }

    @Test
    public void ceOutboundWithoutCompositeSortKey() {
        ContainerEventOutbound containerEventOutbound = new ContainerEventOutbound();
        containerEventOutbound.setIntegrationProfileFormatId("102");
        containerEventOutbound.setSortKey("1626983632681");
        containerEventOutbound.setIntegrationProfileFormatId("102");
        containerEventOutbound.setInboundContainerEventId("inboundId");
        Map<String, String> result = ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound);
        System.out.println(result);
    }
}