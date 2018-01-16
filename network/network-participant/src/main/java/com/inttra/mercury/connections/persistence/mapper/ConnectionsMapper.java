package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.MigrationCustomer;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ConnectionsMapper {

    @Results(id = "ConnectionDetailsResult", value = {
            @Result(property = "sourceNetworkParticipantId", column = "sourceNetworkParticipantId"),
            @Result(property = "targetNetworkParticipantId", column = "targetNetworkParticipantId")
    })
    @SelectProvider(type = ConnectionsSQLBuilder.class, method = "buildConnectionsSearchQuery")
    List<ConnectionDetails> search(@Param("globalParentId") final Integer globalParentId,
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

    //remove once cam migration is complete
    List<MigrationCustomer> fetchMigrationCustomers(@Param("from") Integer from,
                                                    @Param("size") Integer size);

    @Delete({"DELETE from Connections where sourceNetworkParticipantId = #{sourceNetworkParticipantId} and targetNetworkParticipantId = #{targetNetworkParticipantId} " +
            "and globalNetworkParticipantId = #{globalNetworkParticipantId} and module = #{module} and type = #{type, typeHandler=org.apache.ibatis.type.EnumTypeHandler}"})
    void delete(ConnectionDetails connectionDetails);
}
