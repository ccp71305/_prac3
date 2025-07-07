package com.inttra.mercury.visibility.outbound.processor.model;

import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VisibilityOutboundTransformerDTO {
    private NetworkParticipant carrierNetworkParticipant;
    private String customerNetworkParticipantAlias;
    private StatusEventCode statusEventCode;
    private Date eventDateTime;
    private Geography eventLocationGeography;
    private String customerEventLocationGeographyAlias;
    private List<Reference> references = new ArrayList<>();
    private List<Reference> additionalReferences = new ArrayList<>();
    private TransportationDetail transportationDetails = TransportationDetail.builder().build();
    private boolean isTransportationDetailsPresent;
    private EquipmentDetail equipmentDetails;
    private List<String> comments = new ArrayList<>();
}
