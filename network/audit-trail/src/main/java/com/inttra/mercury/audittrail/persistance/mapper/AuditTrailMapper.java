package com.inttra.mercury.audittrail.persistance.mapper;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.EntityHandler;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface AuditTrailMapper {

    @Insert("INSERT INTO Network.AuditTrail (entityType, entityClassName, displayName, entityId, previousEntity, attributeName, previousValue, newValue, additionalInfo, createdById, createdByName, createdDate) " +
            " VALUES(#{at.entityType}, #{at.entityClassName}, #{at.displayName}, #{at.entityId}, " +
            " #{at.previousEntity, typeHandler=com.inttra.mercury.audittrail.model.EntityHandler}, #{at.attributeName}, #{at.previousValue}, " +
            " #{at.newValue}, #{at.additionalInfo , typeHandler=com.inttra.mercury.audittrail.model.EntityHandler}, #{at.createdById}, #{at.createdByName}, CURRENT_TIMESTAMP)")
    int insertIntoAuditTrail(@Param("at") AuditTrail auditTrail);

    @SelectProvider(type = AuditTrailSQLProvider.class, method = "buildAuditTrailSelectQuery")
    @Results(id = "auditTrailResults", value = {
            @Result(id = true, column = "id", property = "id"),
            @Result(column = "entityClassName", property = "entityClassName"),
            @Result(column = "displayName", property = "displayName"),
            @Result(column = "entityId", property = "entityId"),
            @Result(column = "attributeName", property = "attributeName"),
            @Result(column = "previousValue", property = "previousValue"),
            @Result(column = "newValue", property = "newValue"),
            @Result(column = "additionalInfo", property = "additionalInfo", typeHandler = EntityHandler.class),
            @Result(column = "createdById", property = "createdById"),
            @Result(column = "createdByName", property = "createdByName"),
            @Result(column = "createdDate", property = "createdDate"),
            @Result(column = "previousEntity", property = "previousEntityStr")

    })
    public List<AuditTrail> getAuditTrails(@NotNull @Param("entityType") String entityType,
                                            @NotNull @Param("entityId") String entityId,
                                            int limit, int offset);
}
