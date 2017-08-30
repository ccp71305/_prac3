package com.inttra.mercury.connections.model;

import com.inttra.mercury.networkparticipant.model.Address;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class ParticipantInvitation {
    @NotEmpty
    private String name;
    @NotEmpty
    private String alias;
    private Address address;
    private boolean globalParent;
    private int globalParticipantId;
    private int managingParticipantId;
}
