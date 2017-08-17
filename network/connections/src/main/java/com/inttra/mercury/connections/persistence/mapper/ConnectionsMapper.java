package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ConnectionsMapper {

    @Select({"SELECT c.sourceNetworkParticipantId as snpId, c.targetNetworkParticipantId as tnpId",
            "FROM Connections c",
            "where active=true AND type = #{connectionType} AND globalNetworkParticipantId = #{globalParentId}"})
    @Results(id = "ConnectionResult", value = {
            @Result(property = "managingParticipant", column = "snpId", javaType = NetworkParticipant.class,
                    one = @One(select = "com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper.selectById")),
            @Result(property = "participant", column = "tnpId", javaType = NetworkParticipant.class,
                    one = @One(select = "com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper.selectById"))
    })
    List<Connection> search(@Param("globalParentId") final Integer globalParentId, 
                            @Param("connectionType") final String connectionType,
                            @Param("namePattern") final String namePattern);

}
