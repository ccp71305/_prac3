package com.inttra.mercury.manage.geography.persistence.mapper;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import jakarta.validation.constraints.NotNull;

@Slf4j
public class GeographyStagingAuditQueryBuilder {

    public String buildAuditSearchQuery(@NotNull @Param("auditType") String auditType,
                                        @Param("importStatus") String importStatus,
                                        @Param("action") String action,
                                        @Param("fileName") String fileName,
                                        int limit,
                                        int offset) {
        return new SQL() {{
            SELECT("id, auditType, stagingId, importStatus, importStatusReason, `action`, masterData, " +
                    " stagingData, fileName, importFileLocation, processedAt, processedById, processedByName ")
                    .FROM("Network.GeographyStagingAudit");
            WHERE("auditType = #{auditType}");

            if(!Strings.isNullOrEmpty(importStatus)) {
                WHERE("importStatus = #{importStatus}");
            }

            if(!Strings.isNullOrEmpty(action)) {
                WHERE("action = #{action}");
            }

            if(!Strings.isNullOrEmpty(fileName)) {
                WHERE("fileName = #{fileName}");
            }

            if(limit > 0) {
                LIMIT(limit);
                OFFSET(offset);
            }
        }}.toString();
    }
}
