package com.inttra.mercury.visibility.inbound.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonPropertyOrder({ "inttraCompanyId", "networkParticipantId", "networkParticipantName", "containerEventMigrationDetails", "migrationStatusDescription",  "successFulMigrationStatus"})
public class ContainerEventMigrationStatus {
    private Integer inttraCompanyId;
    @JsonIgnore
    private NetworkParticipant networkParticipant;
    public Integer getNetworkParticipantId() {
        return (networkParticipant != null)
                ? networkParticipant.getId()
                : null;
    }

    public String getNetworkParticipantName() {
        return (networkParticipant != null)
                ? networkParticipant.getName()
                : null;
    }

    private List<ContainerEventMigrationDetail> containerEventMigrationDetails;
    private String migrationStatusDescription;
    private Boolean successFulMigrationStatus;

}
