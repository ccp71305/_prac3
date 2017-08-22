package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.ConnectionDetails;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface ConnectionsMapper {

    @Results(id = "ConnectionResult", value = {
            @Result(property = "managingParticipantId", column = "sourceNetworkParticipantId"),
            @Result(property = "participantId", column = "targetNetworkParticipantId")
    })
    @SelectProvider(type = ConnectionsSQLBuilder.class, method = "buildConnectionsSearchQuery")
    List<ConnectionDetails> search(@Param("globalParentId") final Integer globalParentId,
                                   @Param("connectionType") final String connectionType,
                                   @Param("namePattern") final String namePattern);

}
