package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface ConnectionsMapper {

    @Results(id = "ConnectionResult", value = {
            @Result(property = "managingParticipant", column = "sourceNetworkParticipantId", javaType = NetworkParticipant.class,
                    one = @One(select = "com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper.selectById")),
            @Result(property = "participant", column = "targetNetworkParticipantId", javaType = NetworkParticipant.class,
                    one = @One(select = "com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper.selectById"))
    })
    @SelectProvider(type = ConnectionsSQLBuilder.class, method = "buildConnectionsSearchQuery")
    List<Connection> search(@Param("globalParentId") final Integer globalParentId, 
                            @Param("connectionType") final String connectionType,
                            @Param("namePattern") final String namePattern);

}
