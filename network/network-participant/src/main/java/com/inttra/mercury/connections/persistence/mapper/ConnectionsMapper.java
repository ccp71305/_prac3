package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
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

    @Insert({"INSERT INTO Connections",
            "(sourceNetworkParticipantId, targetNetworkParticipantId, globalNetworkParticipantId, module,",
                "type, active, lastModifiedDate, lastModifiedBy)",
            "VALUES (#{sourceNetworkParticipantId}, #{targetNetworkParticipantId}, #{globalNetworkParticipantId}, #{module},",
                "#{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{active}, NOW(), #{lastModifiedBy})"})
    void insert(ConnectionDetails connectionDetails);


    @Delete({"DELETE from Connections where sourceNetworkParticipantId = #{sourceNetworkParticipantId} and targetNetworkParticipantId = #{targetNetworkParticipantId} " +
            "and module = #{module} and type = #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}"})
    void delete(ConnectionDetails connectionDetails);

    @Select("SELECT COUNT(1) FROM Network.Connections WHERE module = #{module} and type = #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}" +
            " and sourceNetworkParticipantId = (Select id from Network.NetworkParticipant where inttraCompanyId = #{sourceInttraCompanyId})" +
            " and targetNetworkParticipantId = (Select id from Network.NetworkParticipant where inttraCompanyId = #{targetInttraCompanyId})")
    int getConnectionsCount(@Param("module") String module, @Param("type") ConnectionType connectionType,
                            @Param("sourceInttraCompanyId") String sourceInttraCompanyId, @Param("targetInttraCompanyId") String targetInttraCompanyId);
}
