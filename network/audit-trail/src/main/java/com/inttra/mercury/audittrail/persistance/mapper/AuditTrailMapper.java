package com.inttra.mercury.audittrail.persistance.mapper;

import com.inttra.mercury.audittrail.model.AuditTrail;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

public interface AuditTrailMapper {

    @Insert("INSERT INTO Network.AuditTrail (entityType, displayName, entityId, previousEntity, attributeName, previousValue, newValue, createdById, createdByName, createdDate) " +
            " VALUES(#{at.entityType}, #{at.displayName}, #{at.entityId}, " +
            " #{at.previousEntity, typeHandler=com.inttra.mercury.audittrail.model.AuditTrail}, #{at.attributeName}, #{at.previousValue}, " +
            " #{at.newValue}, #{at.createdById}, #{at.createdByName}, CURRENT_TIMESTAMP)")
    int insertIntoAuditTrail(@Param("at") AuditTrail auditTrail);
}
