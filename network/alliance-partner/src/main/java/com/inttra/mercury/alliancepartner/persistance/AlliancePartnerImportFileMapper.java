package com.inttra.mercury.alliancepartner.persistance;

import com.inttra.mercury.alliancepartner.model.AlliancePartnerEntityType;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportFile;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportFileStatus;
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
public interface AlliancePartnerImportFileMapper {

    @Insert("INSERT INTO Network.EntityPartnerImportFile "
            + "(entityType, fileName, fileDisplayName, fileS3Path, importUser, importDate, status) "
            + "VALUES (#{entityType}, #{fileName}, #{fileDisplayName}, #{fileS3Path}, #{importUser}, NOW(), #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "fileId")
    void insertImportFile(AlliancePartnerImportFile importFile);

    @Select("SELECT id as fileId, entityType, fileName, fileDisplayName, fileS3Path, importUser, importDate, status "
            + "FROM Network.EntityPartnerImportFile WHERE id = #{fileId}")
    @Results(id = "AlliancePartnerImportFileResult", value = {
            @Result(column = "fileId", property = "fileId", id = true),
            @Result(column = "entityType", property = "entityType", javaType = AlliancePartnerEntityType.class),
            @Result(column = "fileName", property = "fileName"),
            @Result(column = "fileDisplayName", property = "fileDisplayName"),
            @Result(column = "fileS3Path", property = "fileS3Path"),
            @Result(column = "importUser", property = "importUser"),
            @Result(column = "importDate", property = "importDate"),
            @Result(column = "status", property = "status", javaType = AlliancePartnerImportFileStatus.class)
    })
    AlliancePartnerImportFile getImportFileById(@Param("fileId") Integer fileId);

    @Select("<script>"
            + "SELECT id as fileId, entityType, fileName, fileDisplayName, fileS3Path, importUser, importDate, status "
            + "FROM Network.EntityPartnerImportFile "
            + "WHERE entityType = #{entityType} ORDER BY importDate DESC "
            + "LIMIT #{batchSize} OFFSET #{offset}"
            + "</script>")
    @Results(value = {
            @Result(column = "fileId", property = "fileId", id = true),
            @Result(column = "entityType", property = "entityType", javaType = AlliancePartnerEntityType.class),
            @Result(column = "fileName", property = "fileName"),
            @Result(column = "fileDisplayName", property = "fileDisplayName"),
            @Result(column = "fileS3Path", property = "fileS3Path"),
            @Result(column = "importUser", property = "importUser"),
            @Result(column = "importDate", property = "importDate"),
            @Result(column = "status", property = "status", javaType = AlliancePartnerImportFileStatus.class)
    })
    List<AlliancePartnerImportFile> getAllImportFiles(
            @Param("entityType") AlliancePartnerEntityType entityType,
            @Param("batchSize") int batchSize,
            @Param("offset") int offset);

    @Select("SELECT COUNT(*) FROM Network.EntityPartnerImportFile WHERE entityType = #{entityType}")
    int getImportFilesTotalCount(@Param("entityType") AlliancePartnerEntityType entityType);

    @Update("UPDATE Network.EntityPartnerImportFile SET status = #{status} WHERE id = #{fileId}")
    void updateImportFileStatus(@Param("fileId") Integer fileId,
            @Param("status") AlliancePartnerImportFileStatus status);
}
