package com.inttra.mercury.connections.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConnectionDetails {

    private Integer managingParticipantId;
    private Integer participantId;
}
