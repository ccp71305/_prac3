package com.inttra.mercury.visibility.pending.processor;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;

import java.util.Collections;
import java.util.Set;

public class TestUtil {
    public static ContainerEvent newContainerEvent(String hashKeyId, boolean hasMatch) {
        ContainerEventEnrichedProperties enrichedProperties = new ContainerEventEnrichedProperties();
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId("1");
        enrichedProperties.setCarrierNetworkParticipant(networkParticipant);
        enrichedProperties.setStatusEventCode(StatusEventCode.builder().eventCode("I").build());
        if (hasMatch) {
            enrichedProperties.setMatchedBookings(Collections.emptySet());
            enrichedProperties.setMatchedShippingInstructions(Set.of("found_si"));
            enrichedProperties.setMatchedBillOfLadings(Collections.emptySet());
        } else {
            enrichedProperties.setMatchedBookings(Collections.emptySet());
            enrichedProperties.setMatchedShippingInstructions(Collections.emptySet());
            enrichedProperties.setMatchedBillOfLadings(Collections.emptySet());
        }


        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        Reference reference = Reference.builder()
                .referenceType(ReferenceType.CarrierBookingReference)
                .referenceValue("ref")
                .build();
        containerEventSubmission.setReferences(Set.of(reference));

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setHashKey(hashKeyId);
        containerEvent.setEnrichedProperties(enrichedProperties);
        containerEvent.setContainerEventSubmission(containerEventSubmission);

        return containerEvent;
    }
}
