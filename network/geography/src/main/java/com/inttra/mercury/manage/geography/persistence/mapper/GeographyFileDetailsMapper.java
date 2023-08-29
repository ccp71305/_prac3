package com.inttra.mercury.manage.geography.persistence.mapper;

import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface GeographyFileDetailsMapper {

    @Insert("INSERT INTO Network.GeographyFileDetails " +
            " (fileName, fileDisplayName, fileS3Path, importUser, importDate, status)" +
            " Values" +
            " (#{fd.fileName}, #{fd.fileDisplayName}, #{fd.fileS3Path}, #{fd.importUser}, " +
            " CURRENT_TIMESTAMP, #{fd.status, typeHandler=org.apache.ibatis.type.EnumTypeHandler})")
    @Options(useGeneratedKeys = true, keyProperty = "fileId")
    int insertGeographyFileDetails(@Param("fd") GeographyFileDetails fd);


    @SelectProvider(type = GeographyFileDetailsSqlBuilder.class, method = "buildGeographyFileDetailsSearchQuery")
    List<GeographyFileDetails> getAllGeographyFiles(int batchSize, int offset);

    @SelectProvider(type = GeographyFileDetailsSqlBuilder.class, method = "buildGeographyFileDetailsTotalCountQuery")
    int getGeographyFilesTotalCount();

    @Select("SELECT fileId, fileName, fileDisplayName, fileS3Path, importUser, importDate, status " +
            " FROM  Network.GeographyFileDetails " +
            " WHERE fileDisplayName = #{fileDisplayName}")
    GeographyFileDetails getGeographyFileByName(@Param("fileDisplayName") String fileDisplayName);


    @Select("SELECT fileId, fileName, fileDisplayName, fileS3Path, importUser, importDate, status " +
            " FROM  Network.GeographyFileDetails " +
            " WHERE fileId = #{fileId}")
    GeographyFileDetails getGeographyFileById(@Param("fileId") Integer fileId);

    @Update("UPDATE Network.GeographyFileDetails " +
            " SET status = #{status, typeHandler=org.apache.ibatis.type.EnumTypeHandler}" +
            " WHERE fileId = #{fileId}")
    void updateGeographyFileStatus(@Param("fileId") Integer fileId, @Param("status") GeographyFileStatus status);
}
