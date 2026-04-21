package com.inttra.mercury.commercialentity.persistance;

import com.inttra.mercury.commercialentity.model.CommercialEntityFileStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityImportFile;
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
 * MyBatis mapper for the shared EntityPartnerImportFile table,
 * scoped to CommercialEntity rows.
 */
@Mapper
public interface CommercialEntityImportFileMapper {

        @Insert("INSERT INTO Network.EntityPartnerImportFile "
            + "(entityType, fileName, fileDisplayName, fileS3Path, importUser, importDate, status) "
            + "VALUES (#{entityType}, #{fileName}, #{fileDisplayName}, #{fileS3Path}, "
            + "#{importUser}, NOW(), #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "fileId")
    void insertImportFile(CommercialEntityImportFile importFile);

    @Select("SELECT id as fileId, entityType, fileName, fileDisplayName, fileS3Path, "
            + "importUser, importDate, status "
            + "FROM Network.EntityPartnerImportFile "
            + "WHERE id = #{fileId}")
    @Results(id = "ImportFileResult", value = {
            @Result(column = "fileId",       property = "fileId",       id = true),
            @Result(column = "entityType",   property = "entityType",   javaType = EntityPartnerType.class),
            @Result(column = "fileName",     property = "fileName"),
            @Result(column = "fileDisplayName", property = "fileDisplayName"),
            @Result(column = "fileS3Path",   property = "fileS3Path"),
            @Result(column = "importUser",   property = "importUser"),
            @Result(column = "importDate",   property = "importDate"),
            @Result(column = "status",       property = "status",       javaType = CommercialEntityFileStatus.class)
    })
    CommercialEntityImportFile getImportFileById(@Param("fileId") Integer fileId);

    @Select("<script>"
            + "SELECT id as fileId, entityType, fileName, fileDisplayName, fileS3Path, "
            + "importUser, importDate, status "
            + "FROM Network.EntityPartnerImportFile "
            + "WHERE entityType = #{entityType} "
            + "ORDER BY importDate DESC "
            + "LIMIT #{batchSize} OFFSET #{offset}"
            + "</script>")
    @Results(value = {
            @Result(column = "fileId",       property = "fileId",       id = true),
            @Result(column = "entityType",   property = "entityType",   javaType = EntityPartnerType.class),
            @Result(column = "fileName",     property = "fileName"),
            @Result(column = "fileDisplayName", property = "fileDisplayName"),
            @Result(column = "fileS3Path",   property = "fileS3Path"),
            @Result(column = "importUser",   property = "importUser"),
            @Result(column = "importDate",   property = "importDate"),
            @Result(column = "status",       property = "status",       javaType = CommercialEntityFileStatus.class)
    })
    List<CommercialEntityImportFile> getAllImportFiles(
            @Param("entityType") EntityPartnerType entityType,
            @Param("batchSize") int batchSize,
            @Param("offset") int offset);

        @Select("SELECT COUNT(*) FROM Network.EntityPartnerImportFile WHERE entityType = #{entityType}")
    int getImportFilesTotalCount(@Param("entityType") EntityPartnerType entityType);

        @Update("UPDATE Network.EntityPartnerImportFile SET status = #{status} WHERE id = #{fileId}")
    void updateImportFileStatus(@Param("fileId") Integer fileId,
                                @Param("status") CommercialEntityFileStatus status);
}





