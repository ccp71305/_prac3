package com.inttra.mercury.manage.geography.persistence.mapper;

import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public interface GeographyStagingMapper {


    @Select("SELECT gsd.id, gsd.geographyType, gsd.standardName, gsd.importStatus, gsd.importStatusReason, gsd.countryId, gsd.subdivisionId, " +
            " gsd.locationId, gsd.status, gsd.geographyActionType, fd.fileS3Path AS importFileLocation, fd.fileName AS fileName, " +
            " gsd.fileId, gsd.createdDate, gsd.createdBy, gsd.lastModifiedDate, " +
            " gsd.lastModifiedBy, gsd.comment1, gsd.comment2, gsd.comment3, gsd.comment4, gsd.comment5 " +
            " FROM Network.GeographyStagingDetail gsd " +
            " JOIN Network.GeographyFileDetails fd ON fd.fileId = gsd.fileId " +
            " WHERE id = #{id}")
    @Results(id = "GeographyStagingDetailResult", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "geographyType", property = "geographyType", javaType = GeographyType.class),
            @Result(column = "standardName", property = "standardName"),
            @Result(column = "importStatus", property = "importStatus", javaType = GeographyImportStatus.class),
            @Result(column = "importStatusReason", property = "importStatusReason"),
            @Result(column = "countryId", property = "countryId"),
            @Result(column = "subdivisionId", property = "subdivisionId"),
            @Result(column = "locationId", property = "locationId"),
            @Result(column = "status", property = "status"),
            @Result(column = "{id=id,geographyType=geographyType}", property = "identifiers", javaType = List.class, many = @Many(select = "getGeographyIdentifiers")),
            @Result(column = "id", property = "functionCodes", javaType = List.class, many = @Many(select = "getFunctionCodes")),
            @Result(column = "id", property = "alternateNames", javaType = List.class, many = @Many(select = "getAlternateNames")),
            @Result(column = "geographyActionType", property = "geographyActionType"),
            @Result(column = "importFileLocation", property = "importFileLocation"),
            @Result(column = "fileName", property = "fileName"),
            @Result(column = "fileId", property = "fileId"),
            @Result(column = "createdDate", property = "createdDate"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "comment1", property = "comment1"),
            @Result(column = "comment2", property = "comment2"),
            @Result(column = "comment3", property = "comment3"),
            @Result(column = "comment4", property = "comment4"),
            @Result(column = "comment5", property = "comment5")

    })
    GeographyStagingDetail getGeographyStagingDetailById(@Param("id") int id);

    @Select("SELECT id, attribute_type, attribute_value FROM Network.GeographyStagingDetail_Attributes where stagingId = #{id} " +
            " and attribute_type in  ( " +
            "SELECT identifierType FROM ( " +
                " SELECT countryIdentifierType AS identifierType, 'Country' AS GeographyType FROM Network.CountryIdentifierType " +
                " UNION ALL " +
                " SELECT subdivisionIdentifierType AS identifierType, 'Subdivision' AS GeographyType FROM Network.SubdivisionIdentifierType " +
                " UNION ALL " +
                " SELECT locationIdentifierType AS identifierType, 'Location' AS GeographyType FROM Network.LocationIdentifierType " +
                ") a WHERE a.GeographyType = #{geographyType}" +
            " ) "
            )
    @Results(id="geography_identifiers_results", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "attribute_type", property = "type"),
            @Result(column = "attribute_value", property = "value"),
    })
    List<GeographyIdentifier> getGeographyIdentifiers(@Param("id") int id, @Param("geographyType") String geographyType);


    @Select("SELECT attribute_value FROM Network.GeographyStagingDetail_Attributes where stagingId = #{id} and attribute_type = 'FunctionCode'")
    List<FunctionCode> getFunctionCodes(int id);

    @Select("SELECT attribute_value FROM Network.GeographyStagingDetail_Attributes where stagingId = #{id} and attribute_type = 'AlternateName'")
    List<String> getAlternateNames(int id);

    @SelectProvider(type = GeographyStagingSqlBuilder.class, method = "buildGeographyStagingSearchQuery")
    @ResultMap("GeographyStagingDetailResult")
    List<GeographyStagingDetail> getGeographyStagingDetails(@NotNull @Param("type") GeographyType type,
                                                            @Param("fileName") String fileName,
                                                            @Param("importStatus") GeographyImportStatus importStatus,
                                                            int limit, int offset);

    @SelectProvider(type = GeographyStagingSqlBuilder.class, method = "buildGeographyStagingTotalCountQuery")
    int getGeographyStagingDetailsTotalCount(@NotNull @Param("type") GeographyType type,
                                             @Param("fileName") String fileName,
                                             @Param("importStatus") GeographyImportStatus importStatus);

    @Insert(" INSERT INTO Network.GeographyStagingDetail (geographyType, standardName, importStatus, importStatusReason, " +
            " status, countryId, subdivisionId, locationId, geographyActionType, fileId, createdDate, " +
            " createdBy, lastModifiedDate, lastModifiedBy, comment1, comment2, comment3, comment4, comment5) " +
            " VALUES(#{gsd.geographyType, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{gsd.standardName}, " +
            " #{gsd.importStatus, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, #{gsd.importStatusReason}, " +
            " #{gsd.status}, #{gsd.countryId}, #{gsd.subdivisionId}, #{gsd.locationId}, #{gsd.geographyActionType, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
            " #{gsd.fileId}, #{gsd.createdDate}, #{gsd.createdBy}, CURRENT_TIMESTAMP, #{gsd.lastModifiedBy}, " +
            " #{gsd.comment1}, #{gsd.comment2}, #{gsd.comment3}, #{gsd.comment4}, #{gsd.comment5})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertGeographyStagingDetail(@Param("gsd") GeographyStagingDetail geographyStagingDetail);

    @Insert({
            "<script>",
                "INSERT INTO Network.GeographyStagingDetail_Attributes (stagingId, attribute_type, attribute_value) VALUES ",
                    "<foreach item='identifier' collection='gsd.identifiers' open='' separator=',' close=''>",
                        "(",
                            "#{gsd.id, jdbcType=INTEGER}, #{identifier.type, jdbcType=VARCHAR}, #{identifier.value ,jdbcType=VARCHAR} ",
                        ")",
                    "</foreach>",
            "</script>"
    })
    void insertGeographyStagingIdentifiers(@Param("gsd") GeographyStagingDetail stagingDetail);

    @Insert({
            "<script>",
            "INSERT INTO Network.GeographyStagingDetail_Attributes (stagingId, attribute_type, attribute_value) VALUES ",
                "<foreach item='code' collection='gsd.functionCodes' open='' separator=',' close=''>",
                    "(",
                        "#{gsd.id, jdbcType=INTEGER}, 'FunctionCode', #{code ,typeHandler=org.apache.ibatis.type.EnumTypeHandler} ",
                    ")",
                "</foreach>",
            "</script>"
    })
    void insertGeographyStagingFunctionCodes(@Param("gsd") GeographyStagingDetail stagingDetail);

    @Insert({
            "<script>",
                "INSERT INTO Network.GeographyStagingDetail_Attributes (stagingId, attribute_type, attribute_value) VALUES ",
                    "<foreach item='name' collection='gsd.alternateNames' open='' separator=',' close=''>",
                        "(",
                            "#{gsd.id, jdbcType=INTEGER}, 'AlternateName', #{name ,jdbcType=VARCHAR} ",
                        ")",
                    "</foreach>",
            "</script>"
    })
    void insertGeographyStagingAlternateNames(@Param("gsd") GeographyStagingDetail stagingDetail);


    @Select("SELECT gsd.id, gsd.geographyType, gsd.standardName, gsd.importStatus, gsd.importStatusReason, gsd.countryId, gsd.subdivisionId, " +
            " gsd.locationId, gsd.geographyActionType, fd.fileS3Path AS importFileLocation, fd.fileName AS fileName, " +
            " gsd.fileId, gsd.createdDate, gsd.createdBy, gsd.lastModifiedDate, " +
            " gsd.lastModifiedBy, gsd.comment1, gsd.comment2, gsd.comment3, gsd.comment4, gsd.comment5 " +
            " FROM Network.GeographyStagingDetail gsd " +
            " JOIN Network.GeographyFileDetails fd ON fd.fileId = gsd.fileId " +
            " where geographyType = #{geographyType} and standardName = #{standardName}" +
            " order by lastModifiedDate desc limit 1")
    @ResultMap("GeographyStagingDetailResult")
    GeographyStagingDetail getLatestGeographyStagingDetail(@Param("geographyType") GeographyType geographyType, @Param("standardName") String standardName);


    @Select("SELECT gsd.id, gsd.geographyType, gsd.standardName, gsd.importStatus, gsd.importStatusReason, gsd.countryId, gsd.subdivisionId, " +
            " gsd.locationId, gsd.geographyActionType, fd.fileS3Path AS importFileLocation, fd.fileName AS fileName, " +
            " gsd.fileId, gsd.createdDate, gsd.createdBy, gsd.lastModifiedDate, " +
            " gsd.lastModifiedBy, gsd.comment1, gsd.comment2, gsd.comment3, gsd.comment4, gsd.comment5 " +
            " FROM Network.GeographyStagingDetail gsd " +
            " JOIN Network.GeographyFileDetails fd ON fd.fileId = gsd.fileId " +
            " where geographyType = #{geographyType} and standardName = #{standardName} and id != #{stagingId}" +
            " order by lastModifiedDate desc limit 1")
    @ResultMap("GeographyStagingDetailResult")
    GeographyStagingDetail getLatestGeographyStagingDetailByNameId(@Param("geographyType") GeographyType geographyType,
                                                                   @Param("standardName") String standardName,
                                                                   @Param("stagingId") int stagingId);


    @Select("SELECT gsd.id, gsd.geographyType, gsd.standardName, gsd.importStatus, gsd.importStatusReason, gsd.countryId, gsd.subdivisionId, " +
            " gsd.locationId, gsd.geographyActionType, fd.fileS3Path AS importFileLocation, fd.fileName AS fileName, " +
            " gsd.fileId, gsd.createdDate, gsd.createdBy, gsd.lastModifiedDate, " +
            " gsd.lastModifiedBy, gsd.comment1, gsd.comment2, gsd.comment3, gsd.comment4, gsd.comment5 " +
            " FROM Network.GeographyStagingDetail gsd " +
            " JOIN Network.GeographyFileDetails fd ON fd.fileId = gsd.fileId " +
            " INNER JOIN Network.GeographyStagingDetail_Attributes gsda " +
            " on gsda.stagingId = gsd.id where geographyType = #{geographyType} and gsda.attribute_type = #{attType} " +
            " and gsda.attribute_value = #{attValue} order by lastModifiedDate desc limit 1")
    @ResultMap("GeographyStagingDetailResult")
    GeographyStagingDetail getLatestGeographyStagingDetailByAttribute(@Param("geographyType") GeographyType geographyType,
                                                                      @Param("attType") String attributeType,
                                                                      @Param("attValue") String attributeValue);

    @Select("SELECT gsd.id, gsd.geographyType, gsd.standardName, gsd.importStatus, gsd.importStatusReason, gsd.countryId, gsd.subdivisionId, " +
            " gsd.locationId, gsd.geographyActionType, fd.fileS3Path AS importFileLocation, fd.fileName AS fileName, " +
            " gsd.fileId, gsd.createdDate, gsd.createdBy, gsd.lastModifiedDate, " +
            " gsd.lastModifiedBy, gsd.comment1, gsd.comment2, gsd.comment3, gsd.comment4, gsd.comment5 " +
            " FROM Network.GeographyStagingDetail gsd " +
            " JOIN Network.GeographyFileDetails fd ON fd.fileId = gsd.fileId " +
            " WHERE importStatus = 'STAGED' LIMIT #{batchSize}")
    @ResultMap("GeographyStagingDetailResult")
    List<GeographyStagingDetail> getStagedGeographyStagingDetails(@Param("batchSize") int batchSize);

    @Update("UPDATE Network.GeographyStagingDetail SET importStatus= #{gsd.importStatus, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, " +
            " importStatusReason= #{gsd.importStatusReason, jdbcType=VARCHAR}, lastModifiedDate=CURRENT_TIMESTAMP, lastModifiedBy=#{gsd.lastModifiedBy} " +
            " WHERE id=#{gsd.id}")
    void updateValidationStatus(@Param("gsd") GeographyStagingDetail detail);

    @Update("UPDATE Network.GeographyStagingDetail SET countryId= #{gsd.countryId}, " +
            " subdivisionId= #{gsd.subdivisionId}, locationId= #{gsd.locationId}, " +
            " lastModifiedDate=CURRENT_TIMESTAMP, lastModifiedBy=#{gsd.lastModifiedBy} " +
            " WHERE id=#{gsd.id}")
    void updateEntityId(@Param("gsd") GeographyStagingDetail detail);

    @Select("SELECT DISTINCT fileName  from Network.GeographyStagingDetail")
    List<String> getDistinctFileName();

    @Select("SELECT gsd.standardName, gsd.importStatus, gsd.importStatusReason, gsd.countryId, " +
            " gsd.geographyActionType as action, " +
            " gsd.status, gsd.createdDate, gsd.createdBy, gsd.lastModifiedDate, gsd.lastModifiedBy, " +
            " gsd.comment1, gsd.comment2, gsd.comment3, gsd.comment4, gsd.comment5, " +
            " (SELECT  GROUP_CONCAT(DISTINCT (gsd_att.attribute_value) SEPARATOR '|') " +
            " FROM Network.GeographyStagingDetail_Attributes gsd_att " +
            " WHERE gsd_att.attribute_type = 'AlternateName' AND gsd_att.stagingId = gsd.id) alternateNames, " +
            " (SELECT  GROUP_CONCAT(DISTINCT (CONCAT(gsd_att.attribute_type, '-', gsd_att.attribute_value)) SEPARATOR '|') " +
            " FROM Network.GeographyStagingDetail_Attributes gsd_att " +
            " WHERE gsd_att.attribute_type IN ('ISOAlpha2', 'ISOAlpha3', 'ISONumericUNM49') AND gsd_att.stagingId = gsd.id) identifiers " +
            " FROM Network.GeographyStagingDetail gsd " +
            " WHERE fileId = #{fileId} AND geographyType = 'Country'")
    List<CountryDetail> getAllCountry(@Param("fileId") Integer fileId);


    @Select("SELECT gsd.standardName, gsd.importStatus, gsd.importStatusReason, gsd.countryId AS countryReferenceId, " +
            " gsd.subdivisionId, gsd.geographyActionType as action, " +
            " gsd.status, gsd.createdDate, gsd.createdBy, gsd.lastModifiedDate, gsd.lastModifiedBy, " +
            " gsd.comment1, gsd.comment2, gsd.comment3, gsd.comment4, gsd.comment5, " +
            " (SELECT  GROUP_CONCAT(DISTINCT (gsd_att.attribute_value) SEPARATOR '|') " +
            " FROM Network.GeographyStagingDetail_Attributes gsd_att " +
            " WHERE gsd_att.attribute_type = 'AlternateName' AND gsd_att.stagingId = gsd.id) alternateNames, " +
            " (SELECT  GROUP_CONCAT(DISTINCT (CONCAT(gsd_att.attribute_type, '-', gsd_att.attribute_value)) SEPARATOR '|') " +
            " FROM Network.GeographyStagingDetail_Attributes gsd_att " +
            " WHERE gsd_att.attribute_type = 'ISO3166_2' AND gsd_att.stagingId = gsd.id) identifiers " +
            " FROM Network.GeographyStagingDetail gsd " +
            " WHERE fileId = #{fileId} AND geographyType = 'Subdivision'")
    List<SubdivisionDetail> getAllSubDivision(@Param("fileId") Integer fileId);

    @Select("SELECT gsd.standardName, gsd.importStatus, gsd.importStatusReason, gsd.countryId AS countryReferenceId, " +
            " gsd.subdivisionId AS subdivisionReferenceId, gsd.locationId, gsd.geographyActionType as action, " +
            " gsd.status, gsd.createdDate, gsd.createdBy, gsd.lastModifiedDate, gsd.lastModifiedBy, " +
            " gsd.comment1, gsd.comment2, gsd.comment3, gsd.comment4, gsd.comment5, " +
            " (SELECT  GROUP_CONCAT(DISTINCT (gsd_att.attribute_value) SEPARATOR '|') " +
            " FROM Network.GeographyStagingDetail_Attributes gsd_att " +
            " WHERE gsd_att.attribute_type = 'AlternateName' AND gsd_att.stagingId = gsd.id) alternateNames, " +
            " (SELECT  GROUP_CONCAT(DISTINCT (CONCAT(gsd_att.attribute_type, '-', gsd_att.attribute_value)) SEPARATOR '|') " +
            " FROM Network.GeographyStagingDetail_Attributes gsd_att " +
            " WHERE gsd_att.attribute_type = 'UNLOCODE' AND gsd_att.stagingId = gsd.id) identifiers, " +
            " (SELECT  GROUP_CONCAT(DISTINCT (gsd_att.attribute_value) SEPARATOR '|') " +
            " FROM Network.GeographyStagingDetail_Attributes gsd_att " +
            " WHERE gsd_att.attribute_type = 'FunctionCode' AND gsd_att.stagingId = gsd.id) functionCodes " +
            " FROM Network.GeographyStagingDetail gsd " +
            " WHERE gsd.fileId = #{fileId} AND gsd.geographyType = 'Location'")
    List<LocationDetail> getAllLocation(@Param("fileId") Integer fileId);

    @Select("SELECT COUNT(1) FROM  Network.GeographyStagingDetail WHERE fileId = #{fileId} AND importStatus != 'SUCCEED'")
    int hasAllRecordsImported(@Param("fileId") Integer fileId);
}
