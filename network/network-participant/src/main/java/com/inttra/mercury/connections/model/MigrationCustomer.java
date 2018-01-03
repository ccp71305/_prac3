package com.inttra.mercury.connections.model;

import com.inttra.mercury.networkparticipant.model.Address;
import lombok.Data;

@Data
public class MigrationCustomer {
    private Integer customerParticipantId;
    private Integer parentCustomerParticipantId;
    private Integer globalManagingParticipantId;
    private Integer managingParticipantId;

    private String name;
    private String alias;
    private boolean globalParent;

    private Address address;
}
