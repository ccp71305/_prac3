package com.inttra.mercury.partnerships.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ParticipantPartnership {
    Integer sourceNetworkParticipantId;
    Integer targetNetworkParticipantId;
}
