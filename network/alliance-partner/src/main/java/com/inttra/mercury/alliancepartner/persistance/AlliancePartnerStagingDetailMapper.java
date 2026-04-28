package com.inttra.mercury.alliancepartner.persistance;

import com.inttra.mercury.alliancepartner.model.AlliancePartnerEntityType;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportStatus;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerStagingDetail;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AlliancePartnerStagingDetailMapper {

    @Insert("INSERT INTO EntityPartnerStagingDetails "
            + "(fileId, entityType, ceRowId, commercialEntityJson, commercialEntityId, "
            + "importStatus, importStatusReason, fileName, importFileLocation, "
            + "createdBy, createdDate, lastModifiedBy, lastModifiedDate) "
            + "VALUES (#{fileId}, #{entityType}, #{apRowId}, "
            + "#{alliancePartner, typeHandler=com.inttra.mercury.alliancepartner.persistance.AlliancePartnerJsonTypeHandler}, "
            + "#{commercialEntityId}, #{importStatus}, #{importStatusReason}, #{fileName}, #{importFileLocation}, "
            + "#{createdBy}, #{createdDate}, #{lastModifiedBy}, #{lastModifiedDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertStagingDetail(AlliancePartnerStagingDetail stagingDetail);

    @Select("<script>"
            + "SELECT id, fileId, entityType, ceRowId, commercialEntityJson, commercialEntityId, "
            + "importStatus, importStatusReason, fileName, importFileLocation, "
            + "createdBy, createdDate, lastModifiedBy, lastModifiedDate "
            + "FROM EntityPartnerStagingDetails "
            + "WHERE fileId = #{fileId} AND entityType = #{entityType} "
            + "<if test='importStatus != null'> AND importStatus = #{importStatus} </if>"
            + "ORDER BY id LIMIT #{batchSize} OFFSET #{offset}"
            + "</script>")
    @Results(id = "AlliancePartnerStagingDetailResult", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "fileId", property = "fileId"),
            @Result(column = "entityType", property = "entityType", javaType = AlliancePartnerEntityType.class),
            @Result(column = "ceRowId", property = "apRowId"),
            @Result(column = "commercialEntityJson", property = "alliancePartner", typeHandler = AlliancePartnerJsonTypeHandler.class),
            @Result(column = "commercialEntityId", property = "commercialEntityId"),
            @Result(column = "importStatus", property = "importStatus", javaType = AlliancePartnerImportStatus.class),
            @Result(column = "importStatusReason", property = "importStatusReason"),
            @Result(column = "fileName", property = "fileName"),
            @Result(column = "importFileLocation", property = "importFileLocation"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "createdDate", property = "createdDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate")
    })
    List<AlliancePartnerStagingDetail> getStagingDetails(
            @Param("fileId") Integer fileId,
            @Param("entityType") AlliancePartnerEntityType entityType,
            @Param("importStatus") AlliancePartnerImportStatus importStatus,
            @Param("batchSize") int batchSize,
            @Param("offset") int offset);

    @Select("SELECT COUNT(*) FROM EntityPartnerStagingDetails WHERE fileId = #{fileId} AND entityType = #{entityType}")
    int getStagingDetailsTotalCount(@Param("fileId") Integer fileId,
            @Param("entityType") AlliancePartnerEntityType entityType);

    @Select("SELECT COUNT(*) FROM EntityPartnerStagingDetails WHERE fileId = #{fileId} AND entityType = #{entityType} AND importStatus = 'FAILED'")
    int getFailedCount(@Param("fileId") Integer fileId,
            @Param("entityType") AlliancePartnerEntityType entityType);

    @Update("UPDATE EntityPartnerStagingDetails "
            + "SET importStatus = #{importStatus}, "
            + "importStatusReason = #{importStatusReason}, "
            + "commercialEntityId = #{commercialEntityId}, "
            + "lastModifiedBy = #{lastModifiedBy}, "
            + "lastModifiedDate = #{lastModifiedDate} "
            + "WHERE id = #{id}")
    void updateStagingDetail(AlliancePartnerStagingDetail stagingDetail);
}
