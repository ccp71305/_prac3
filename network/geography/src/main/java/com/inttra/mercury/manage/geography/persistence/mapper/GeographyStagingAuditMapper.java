package com.inttra.mercury.manage.geography.persistence.mapper;

import com.inttra.mercury.manage.geography.model.Audit;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public interface GeographyStagingAuditMapper {

    @SelectProvider(type = GeographyStagingAuditQueryBuilder.class, method = "buildAuditSearchQuery")
    @Results(id = "AuditResults", value = {
            @Result(id = true, column = "id", property = "id"),
            @Result(column = "id", property = "id"),
            @Result(column = "auditType", property = "auditType"),
            @Result(column = "stagingId", property = "stagingId"),
            @Result(column = "importStatus", property = "importStatus"),
            @Result(column = "importStatusReason", property = "importStatusReason"),
            @Result(column = "action", property = "action"),
            @Result(column = "masterData", property = "masterData", typeHandler = com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailTypeHandler.class),
            @Result(column = "stagingData", property = "stagingData", typeHandler = com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailTypeHandler.class),
            @Result(column = "fileName", property = "fileName"),
            @Result(column = "importFileLocation", property = "importFileLocation"),
            @Result(column = "processedAt", property = "processedAt"),
            @Result(column = "processedById", property = "processedById"),
            @Result(column = "processedByName", property = "processedByName")
    })
    List<Audit> findGeographyStagingAudit(@NotNull @Param("auditType") String auditType,
                                         @Param("importStatus") String importStatus,
                                         @Param("action") String action,
                                         @Param("fileName") String fileName,
                                         int limit,
                                         int offset);

    @Select("select id, auditType, stagingId, importStatus, importStatusReason, `action`, masterData, " +
            " stagingData, fileName, importFileLocation, processedAt, processedById, processedByName " +
            " from Network.GeographyStagingAudit where id = #{id}")
    @ResultMap(value = "AuditResults")
    Audit getGeographyStagingAudit(@Param("id") int id);

    @Insert("INSERT INTO Network.GeographyStagingAudit " +
            " (auditType, stagingId, importStatus, importStatusReason, `action`, masterData, " +
            " stagingData, fileName, importFileLocation, processedAt, processedById, processedByName) " +
            " VALUES (#{aud.auditType, jdbcType=VARCHAR}, #{aud.stagingId, jdbcType=INTEGER}, " +
            " #{aud.importStatus, jdbcType=VARCHAR}, #{aud.importStatusReason, jdbcType=VARCHAR}, #{aud.action, jdbcType=VARCHAR}, " +
            " #{aud.masterData, typeHandler=com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailTypeHandler} , " +
            " #{aud.stagingData, typeHandler=com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailTypeHandler}, " +
            " #{aud.fileName, jdbcType=VARCHAR}, #{aud.importFileLocation, jdbcType=VARCHAR}, CURRENT_TIMESTAMP," +
            "  #{aud.processedById, jdbcType=VARCHAR}, #{aud.processedByName, jdbcType=VARCHAR})")
    void insertGeographyStagingAudit(@NotNull @Param("aud") Audit audit);
}
