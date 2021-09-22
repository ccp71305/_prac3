package com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora;

import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Persist Integration Profile to MySQL using MyBatis
 */
public interface IntegrationProfileFormatMapper {

    @Select("SELECT Id, integrationProfileId, formatId, transformerName, active, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM IntegrationProfileFormat WHERE Id = #{id}")
    @Results(id="IntegrationProfileFormatResult", value = {
          @Result(property = "integrationProfileFormatId", column = "Id", id = true),
          @Result(property = "integrationProfileId", column = "integrationProfileId"),
          @Result(property = "formatId", column = "formatId"),
          @Result(property = "archiveFormatType", column = "formatId", one =@One(select="getArchiveFormatType")),
          @Result(property = "transformer", column = "transformerName"),
          @Result(property = "integrationProfileFormatAttributes", column = "id", javaType = List.class,
                many = @Many(select = "getIntegrationProfileFormatAttributes")),
          @Result(property = "active", column = "active"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    IntegrationProfileFormat selectById(int id);

    @Select("SELECT Id, integrationProfileId, formatId, transformerName, active, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM IntegrationProfileFormat")
    @ResultMap("IntegrationProfileFormatResult")
    List<IntegrationProfileFormat> selectAll();

    @SelectProvider(type = IntegrationProfileFormatSQLBuilder.class, method = "buildIntegrationProfileFormatSearchQuery")
    @ResultMap("IntegrationProfileFormatResult")
    List<IntegrationProfileFormat> select(IntegrationProfileFormat integrationProfileFormat);

    @Select("SELECT Id, integrationProfileFormatId, integrationProfileFormatAttrTypeCode, value, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM IntegrationProfileFormatAttribute WHERE integrationProfileFormatId = #{id}")
    @Results(value = {
          @Result(property = "integrationProfileFormatAttributeId", column = "Id", id = true),
          @Result(property = "integrationProfileFormatId", column = "integrationProfileFormatId"),
          @Result(property = "code", column = "integrationProfileFormatAttrTypeCode"),
          @Result(property = "value", column = "value"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    List<IntegrationProfileFormatAttribute> getIntegrationProfileFormatAttributes(int id);

    @Insert("INSERT INTO `IntegrationProfileFormat` " +
          "(`Id`, `integrationProfileId`, `formatId`, `transformerName`, `active`, `createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{integrationProfileId}, #{formatId}, #{transformer}, #{active}, " +
          "#{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "integrationProfileFormatId")
    int insert(IntegrationProfileFormat integrationProfileFormat);

    @Insert("INSERT INTO `IntegrationProfileFormatAttribute` " +
          "(`Id`, `integrationProfileFormatId`, `integrationProfileFormatAttrTypeCode`, `value`, `createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{integrationProfileFormatId}, #{code}, #{value}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "integrationProfileFormatAttributeId")
    int insertIntegrationProfileFormatAttribute(IntegrationProfileFormatAttribute integrationProfileFormatAttribute);

    @Update("UPDATE `IntegrationProfileFormat` " +
          "SET `integrationProfileId` = #{integrationProfileId}, `formatId` = #{formatId}, `transformerName` = #{transformer}, " +
          "`active` = #{active}, `lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy}  " +
          "WHERE `Id` = #{integrationProfileFormatId}")
    void update(IntegrationProfileFormat integrationProfileFormat);

    @Update("UPDATE `IntegrationProfileFormatAttribute` " +
          "SET `integrationProfileFormatId` = #{integrationProfileFormatId}, `integrationProfileFormatAttrTypeCode` = #{code}, " +
          "`value` = #{value}, `lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy}  " +
          "WHERE `Id` = #{integrationProfileFormatAttributeId}")
    int updateIntegrationProfileFormatAttribute(IntegrationProfileFormatAttribute integrationProfileFormatAttribute);

    @Delete("DELETE FROM `IntegrationProfileFormat` " +
          "WHERE Id = #{id}")
    int delete(int id);

    @Delete("DELETE FROM `IntegrationProfileFormatAttribute` " +
          "WHERE integrationProfileFormatId = #{id}")
    int deleteIntegrationProfileFormatAttribute(int id);

    @Select("SELECT archiveFormatType FROM Network.Format where Id = #{id}")
    String getArchiveFormatType();

    @Update("UPDATE Network.IntegrationProfileFormat SET active= #{status}, lastModifiedDate=CURRENT_TIMESTAMP, " +
            "lastModifiedBy = #{lastModifiedBy} WHERE Id = #{id}")
    int updateIntegrationProfileFormatStatus(@Param("id") int id, @Param("status") boolean status, @Param("lastModifiedBy") String lastModifiedBy);
}
