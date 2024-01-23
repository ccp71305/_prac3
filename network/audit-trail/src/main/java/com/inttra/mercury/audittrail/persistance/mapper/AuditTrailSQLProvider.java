package com.inttra.mercury.audittrail.persistance.mapper;

import com.inttra.mercury.database.DatabaseUtils;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.Collections;

public class AuditTrailSQLProvider {

    public String buildAuditTrailSelectQuery(@NotNull @Param("entityType") String entityType,
                                             @NotNull @Param("entityId") String entityId,
                                             int limit, int offset) {
        SQL query = new SQL() {{
            SELECT("id, entityType, entityClassName, displayName, entityId, previousEntity, attributeName, previousValue, " +
                    "newValue, additionalInfo, createdById, createdByName, createdDate ");
            FROM("Network.AuditTrail");
            WHERE(" entityType = #{entityType} and entityId = #{entityId}");
            if(limit > 0) {
                OFFSET(offset);
                LIMIT(limit);
            }
        }};

        return DatabaseUtils.addSortFeatureAndGenerateSQLString(query, Collections.singletonList("createdDate"), "desc");
    }
}
