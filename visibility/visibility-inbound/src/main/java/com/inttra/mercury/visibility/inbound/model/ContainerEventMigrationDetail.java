package com.inttra.mercury.visibility.inbound.model;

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
public class ContainerEventMigrationDetail {
    private NetworkParticipant networkParticipant;
    private List<String> status;
}
