package com.inttra.mercury.connections.persistence.mapper;

import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

public class ConnectionsSQLBuilder {
    
    public String buildConnectionsSearchQuery(@Param("globalParentId") final Integer globalParentId,
                                              @Param("sourceId") final Integer sourceId,
                                              @Param("connectionType") final String connectionType,
                                              @Param("moduleType") final String moduleType,
                                              @Param("namePattern") final String namePattern,
                                              boolean onlyGlobalCustomers) {
        return new SQL() {{
            SELECT("c.sourceNetworkParticipantId, c.targetNetworkParticipantId")
                    .FROM("Connections c");

            if (StringUtils.isNotBlank(namePattern) || onlyGlobalCustomers) {
                JOIN("NetworkParticipant n ON n.Id = c.targetNetworkParticipantId");
            }

            if (sourceId == null) {
                WHERE("active = 1 AND type = #{connectionType} AND module = #{moduleType} AND globalNetworkParticipantId = #{globalParentId}");
            } else {
                WHERE("active = 1 AND type = #{connectionType} AND module = #{moduleType} AND sourceNetworkParticipantId = #{sourceId}");
            }

            if (StringUtils.isNotBlank(namePattern)) {
                WHERE("n.name LIKE #{namePattern}");
            }
            if (onlyGlobalCustomers) {
                WHERE("n.headquarter = 1 AND n.globalParentId IS NULL");
            }
        }}.toString();
    }
}
