package com.inttra.mercury.audittrail.persistance.mapper;

import com.inttra.mercury.audittrail.model.AuditTrail;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Param;

public interface AuditTrailMapper {

    @InsertProvider(type = AuditTrailSQLProvider.class, method = "buildInsertQuery")
    int insertIntoAuditTrail(@Param("at") AuditTrail auditTrail);
}
