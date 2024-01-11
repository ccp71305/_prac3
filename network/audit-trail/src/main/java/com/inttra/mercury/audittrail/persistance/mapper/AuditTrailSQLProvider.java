package com.inttra.mercury.audittrail.persistance.mapper;

import com.inttra.mercury.audittrail.model.AuditTrail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

public class AuditTrailSQLProvider {

    public String buildInsertQuery(@Param("at") AuditTrail at) {
        return new SQL() {{
            INSERT_INTO("Network.AuditTrail");
            INTO_COLUMNS("entityType", "displayName", "entityId", "entity", "attributeName", "previousValue", "newValue", "createdById", "createdByName", "createdDate");
            INTO_VALUES(at.getEntityType().getName(),
                    at.getDisplayName(),
                    at.getEntityId(),
                    "#{at.entity, typeHandler=com.inttra.mercury.audittrail.model.AuditTrail}",
                    at.getAttributeName(),
                    at.getPreviousValue(),
                    at.getNewValue(),
                    at.getCreatedById(),
                    at.getCreatedByName(),
                    "CURRENT_TIMESTAMP");

        }}.toString();
    }
}
