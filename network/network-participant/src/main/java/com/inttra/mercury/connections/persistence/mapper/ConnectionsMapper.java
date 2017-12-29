package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.MigrationCustomer;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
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
}
