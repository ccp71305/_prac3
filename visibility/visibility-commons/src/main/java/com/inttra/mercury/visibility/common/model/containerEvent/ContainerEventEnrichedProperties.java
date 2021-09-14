package com.inttra.mercury.visibility.common.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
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
    private StatusEventCode statusEventCode;
    private Geography eventLocationGeography;
    private ContainerType isoContainerType;
    private Map<LocationType, Geography> transportationLocationGeography;
    private Set<MatchedBooking> matchedBookings;
    private Set<String> matchedShippingInstructions;
    private Set<String> matchedBillOfLadings;
    private Set<String> recipientCompanyIds;
    private Set<Reference> matchedReferences;
    private Set<Subscription> subscriptions;
    private Set<NetworkParticipant> requestedRecipients;
}
