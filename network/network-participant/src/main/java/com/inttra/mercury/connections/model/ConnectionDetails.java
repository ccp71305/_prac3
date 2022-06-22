package com.inttra.mercury.connections.model;

import com.google.common.base.Strings;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
public class ConnectionDetails {
    public ConnectionDetails(Integer sourceNetworkParticipantId, Integer targetNetworkParticipantId) {
        this.sourceNetworkParticipantId = sourceNetworkParticipantId;
        this.targetNetworkParticipantId = targetNetworkParticipantId;
    }

    private Integer globalNetworkParticipantId;
    private Integer sourceNetworkParticipantId;
    private Integer targetNetworkParticipantId;
    private String module;
    private ConnectionType type;
    private boolean active;
    private Date lastModifiedDate;
    private String lastModifiedBy;

    public void setLastModifiedBy(String value) {
        this.lastModifiedBy = Strings.nullToEmpty(value).length() > 35 ? value.substring(0, 34) : value;
    }
}
