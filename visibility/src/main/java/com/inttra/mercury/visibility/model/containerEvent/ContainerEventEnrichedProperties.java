package com.inttra.mercury.visibility.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.networkservices.referencedata.model.ContainerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown=true)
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
    private Set<String> recipientCompanyIds;
    private Set<Reference> matchedReferences;
    private Set<Subscription> subscriptions;
}
