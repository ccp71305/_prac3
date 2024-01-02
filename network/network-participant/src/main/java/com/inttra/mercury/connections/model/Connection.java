package com.inttra.mercury.connections.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Connection {

    @NotNull
    private NetworkParticipant managingParticipant;
    
    private String alias;

    @NotNull
    private NetworkParticipant participant;

    private NetworkParticipant parentParticipant;
}
