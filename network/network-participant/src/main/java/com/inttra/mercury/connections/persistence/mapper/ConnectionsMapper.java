package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface ConnectionsMapper {

    @Results(id = "ConnectionDetailsResult", value = {
            @Result(property = "sourceNetworkParticipantId", column = "sourceNetworkParticipantId"),
            @Result(property = "targetNetworkParticipantId", column = "targetNetworkParticipantId")
    })
    @SelectProvider(type = ConnectionsSQLBuilder.class, method = "buildConnectionsSearchQuery")
    List<ConnectionDetails> search(@Param("globalParentId") final Integer globalParentId,
                                   @Param("sourceId") final Integer sourceId,
                                   @Param("connectionType") final String connectionType,
                                   @Param("moduleType") final String moduleType,
                                   @Param("namePattern") final String namePattern,
                                   final boolean onlyGlobalCustomers);

    @Select(" select c.sourceNetworkParticipantId, c.targetNetworkParticipantId from Network.Connections c " +
            " where c.sourceNetworkParticipantId = #{sourceId} and c.type = #{connectionType} and c.active = 1")
    @ResultMap("ConnectionDetailsResult")
    List<ConnectionDetails> getConnections(@Param("connectionType") final String connectionType, @Param("sourceId") int sourceId);

    @Insert({"INSERT INTO Network.Connections",
            "(sourceNetworkParticipantId, targetNetworkParticipantId, globalNetworkParticipantId, module,",
                "type, active, lastModifiedDate, lastModifiedBy)",
            "VALUES ( #{con.sourceNetworkParticipantId, jdbcType=NUMERIC}, #{con.targetNetworkParticipantId, jdbcType=NUMERIC}, " +
                    " #{con.globalNetworkParticipantId, jdbcType=NUMERIC}, #{con.module, jdbcType=VARCHAR},",
                    " #{con.type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{con.active, jdbcType=NUMERIC}, " +
                    " CURRENT_TIMESTAMP, #{con.lastModifiedBy, jdbcType=VARCHAR})"})
    void insert(@Param("con") ConnectionDetails connectionDetails);


    @Delete({"DELETE from Network.Connections where sourceNetworkParticipantId = #{sourceNetworkParticipantId} and targetNetworkParticipantId = #{targetNetworkParticipantId} " +
            "and module = #{module} and type = #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}"})
    void delete(ConnectionDetails connectionDetails);

    @Select("SELECT COUNT(1) FROM Network.Connections WHERE module = #{module} and type = #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}" +
            " and sourceNetworkParticipantId = #{sourceNetworkParticipantId}" +
            " and targetNetworkParticipantId = #{targetNetworkParticipantId}")
    int getConnectionsCount(@Param("module") String module, @Param("type") ConnectionType connectionType,
                            @Param("sourceNetworkParticipantId") int sourceNetworkParticipantId, @Param("targetNetworkParticipantId") int targetNetworkParticipantId);
}
