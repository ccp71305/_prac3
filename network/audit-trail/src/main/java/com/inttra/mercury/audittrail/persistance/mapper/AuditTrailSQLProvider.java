package com.inttra.mercury.audittrail.persistance.mapper;

import com.inttra.mercury.database.DatabaseUtils;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class AuditTrailSQLProvider {

    public String buildAuditTrailSelectQuery(@NotNull @Param("entityTypes") List<String> entityTypes,
                                             @NotNull @Param("entityId") String entityId,
                                             int limit, int offset) {

        String connectedTypesStr = String.join(", ", entityTypes.stream().map(val -> String.format("'%s'", val)).collect(Collectors.toList())) ;
        SQL query = new SQL() {{
            SELECT("id, entityType, entityClassName, displayName, entityId, previousEntity, attributeName, previousValue, " +
                    "newValue, additionalInfo, createdById, createdByName, createdDate ");
            FROM("Network.AuditTrail");
            WHERE(" entityId = #{entityId} and entityType in ( " + connectedTypesStr + ")");
            if(limit > 0) {
                OFFSET(offset);
                LIMIT(limit);
            }
        }};

        return DatabaseUtils.addSortFeatureAndGenerateSQLString(query, Collections.singletonList("id"), "desc");
    }
}
