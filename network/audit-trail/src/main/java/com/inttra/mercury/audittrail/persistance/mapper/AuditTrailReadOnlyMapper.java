package com.inttra.mercury.audittrail.persistance.mapper;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.EntityHandler;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

public interface AuditTrailReadOnlyMapper {

    @SelectProvider(type = AuditTrailSQLProvider.class, method = "buildAuditTrailSelectQuery")
    @Results(id = "auditTrailROResults", value = {
            @Result(id = true, column = "id", property = "id"),
            @Result(column = "entityType", property = "entityType"),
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
    public List<AuditTrail> findAuditTrails(@NotNull @Param("entityTypes") List<String> entityTypes,
                                            @NotNull @Param("entityId") String entityId,
                                            int limit, int offset);

    @Select({"<script>", "Select count(1) from Network.AuditTrail where entityId = #{entityId} and " +
            " entityType in ", "<foreach item='item' index='index' collection='entityTypes' open='(' separator=',' close=')'> #{item} </foreach> ",
            "</script>"})
    long findAuditTrailTotalCount(@NotNull @Param("entityTypes") List<String> entityTypes,
                                  @NotNull @Param("entityId") String entityId);
}
