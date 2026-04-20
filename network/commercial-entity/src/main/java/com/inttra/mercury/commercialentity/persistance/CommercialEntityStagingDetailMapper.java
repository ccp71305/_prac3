package com.inttra.mercury.commercialentity.persistance;

import com.inttra.mercury.commercialentity.model.CommercialEntityImportStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetail;
import com.inttra.mercury.commercialentity.model.EntityPartnerType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * MyBatis mapper for the shared EntityPartnerStagingDetails table,
 * scoped to CommercialEntity rows.
 */
@Mapper
public interface CommercialEntityStagingDetailMapper {

    @Insert("INSERT INTO EntityPartnerStagingDetails "
            + "(fileId, entityType, ceRowId, commercialEntityJson, commercialEntityId, "
            + "importStatus, importStatusReason, fileName, importFileLocation, "
            + "createdBy, createdDate, lastModifiedBy, lastModifiedDate) "
            + "VALUES (#{fileId}, #{entityType}, #{ceRowId}, #{commercialEntity, typeHandler=com.inttra.mercury.commercialentity.persistance.CommercialEntityJsonTypeHandler}, "
            + "#{commercialEntityId}, #{importStatus}, #{importStatusReason}, "
            + "#{fileName}, #{importFileLocation}, "
            + "#{createdBy}, #{createdDate}, #{lastModifiedBy}, #{lastModifiedDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertStagingDetail(CommercialEntityStagingDetail stagingDetail);

    @Select("<script>"
            + "SELECT id, fileId, entityType, ceRowId, commercialEntityJson, commercialEntityId, "
            + "importStatus, importStatusReason, fileName, importFileLocation, "
            + "createdBy, createdDate, lastModifiedBy, lastModifiedDate "
            + "FROM EntityPartnerStagingDetails "
            + "WHERE fileId = #{fileId} AND entityType = #{entityType} "
            + "<if test='importStatus != null'> AND importStatus = #{importStatus} </if>"
            + "ORDER BY id "
            + "LIMIT #{batchSize} OFFSET #{offset}"
            + "</script>")
    @Results(id = "StagingDetailResult", value = {
            @Result(column = "id",                 property = "id",                 id = true),
            @Result(column = "fileId",             property = "fileId"),
            @Result(column = "entityType",         property = "entityType",         javaType = EntityPartnerType.class),
            @Result(column = "ceRowId",            property = "ceRowId"),
            @Result(column = "commercialEntityJson", property = "commercialEntity",
                    typeHandler = CommercialEntityJsonTypeHandler.class),
            @Result(column = "commercialEntityId", property = "commercialEntityId"),
            @Result(column = "importStatus",       property = "importStatus",       javaType = CommercialEntityImportStatus.class),
            @Result(column = "importStatusReason", property = "importStatusReason"),
            @Result(column = "fileName",           property = "fileName"),
            @Result(column = "importFileLocation", property = "importFileLocation"),
            @Result(column = "createdBy",          property = "createdBy"),
            @Result(column = "createdDate",        property = "createdDate"),
            @Result(column = "lastModifiedBy",     property = "lastModifiedBy"),
            @Result(column = "lastModifiedDate",   property = "lastModifiedDate")
    })
    List<CommercialEntityStagingDetail> getStagingDetails(
            @Param("fileId") Integer fileId,
            @Param("entityType") EntityPartnerType entityType,
            @Param("importStatus") CommercialEntityImportStatus importStatus,
            @Param("batchSize") int batchSize,
            @Param("offset") int offset);

    @Select("SELECT COUNT(*) FROM EntityPartnerStagingDetails "
            + "WHERE fileId = #{fileId} AND entityType = #{entityType}")
    int getStagingDetailsTotalCount(@Param("fileId") Integer fileId,
                                   @Param("entityType") EntityPartnerType entityType);

    @Select("SELECT COUNT(*) FROM EntityPartnerStagingDetails "
            + "WHERE fileId = #{fileId} AND entityType = #{entityType} AND importStatus = 'FAILED'")
    int getFailedCount(@Param("fileId") Integer fileId,
                       @Param("entityType") EntityPartnerType entityType);

    @Update("UPDATE EntityPartnerStagingDetails "
            + "SET importStatus = #{importStatus}, "
            + "importStatusReason = #{importStatusReason}, "
            + "commercialEntityId = #{commercialEntityId}, "
            + "lastModifiedBy = #{lastModifiedBy}, "
            + "lastModifiedDate = #{lastModifiedDate} "
            + "WHERE id = #{id}")
    void updateStagingDetail(CommercialEntityStagingDetail stagingDetail);
}





