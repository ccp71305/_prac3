package com.inttra.mercury.visibility.model.containerEvent;

import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.networkservices.referencedata.model.ContainerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContainerEventEnrichedProperties {
    private NetworkParticipant carrierNetworkParticipant;
    private Geography eventLocationGeography;
    private ContainerType isoContainerType;
    private Map<LocationType, Geography> transportationLocationGeography;
    private Set<String> matchedBookings;
    private Set<String> matchedShippingInstructions;
    private Set<String> matchedBillOfLadings;
    private Set<NetworkParticipant> recipientNetworkParticipants;
    private Set<Reference> requestedAndMatchedReferences;

}
