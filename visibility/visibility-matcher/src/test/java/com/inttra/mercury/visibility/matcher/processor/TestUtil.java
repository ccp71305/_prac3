package com.inttra.mercury.visibility.matcher.processor;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import org.apache.commons.io.IOUtils;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Set;

public class TestUtil {
    public static String loadResource(String fileName) throws Exception {
        try (InputStream inputStream = TestUtil.class.getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            throw e;
        }
    }

    public static ContainerEvent newContainerEvent() {
        ContainerEventEnrichedProperties enrichedProperties = new ContainerEventEnrichedProperties();
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId("1");
        enrichedProperties.setCarrierNetworkParticipant(networkParticipant);

        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        Reference reference = Reference.builder()
                .referenceType(ReferenceType.CarrierBookingReference)
                .referenceValue("ref")
                .build();
        containerEventSubmission.setReferences(Set.of(reference));

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setEnrichedProperties(enrichedProperties);
        containerEvent.setContainerEventSubmission(containerEventSubmission);

        return containerEvent;
    }
}
