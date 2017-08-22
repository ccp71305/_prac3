package com.inttra.mercury.connections.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Connection {

    @NotNull
    private NetworkParticipant managingParticipant;
    
    private String alias;

    @NotNull
    private NetworkParticipant participant;
}
