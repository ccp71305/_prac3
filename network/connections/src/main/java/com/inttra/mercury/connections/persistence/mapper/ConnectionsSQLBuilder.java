package com.inttra.mercury.connections.persistence.mapper;

import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

public class ConnectionsSQLBuilder {
    
    public String buildConnectionsSearchQuery(@Param("globalParentId") final Integer globalParentId,
                                              @Param("connectionType") final String connectionType,
                                              @Param("namePattern") final String namePattern) {
        return new SQL() {{
            SELECT("c.sourceNetworkParticipantId, c.targetNetworkParticipantId")
                    .FROM("Connections c");

            if (StringUtils.isNotBlank(namePattern)) {
                JOIN("NetworkParticipant n ON n.Id = c.targetNetworkParticipantId");
            }
            WHERE("active = 1 AND type = #{connectionType} AND globalNetworkParticipantId = #{globalParentId}");
            if (StringUtils.isNotBlank(namePattern)) {
                WHERE("(n.name LIKE #{namePattern} OR n.name1 LIKE #{namePattern} OR n.name2 LIKE #{namePattern})");
            }
        }}.toString();
    }
}
