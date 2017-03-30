package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormatAttribute;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Persist Integration Profile to MySQL using MyBatis
 */
public interface IntegrationProfileFormatMapper {

    @Select("SELECT Id, integrationProfileId, formatId, transformerName, active, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM Network.IntegrationProfileFormat WHERE Id = #{id}")
    @Results(value = {
          @Result(property = "integrationProfileFormatId", column = "Id", id = true),
          @Result(property = "integrationProfileId", column = "integrationProfileId"),
          @Result(property = "formatId", column = "formatId"),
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
          "FROM Network.IntegrationProfileFormat")
    @Results(value = {
          @Result(property = "integrationProfileFormatId", column = "Id", id = true),
          @Result(property = "integrationProfileId", column = "integrationProfileId"),
          @Result(property = "formatId", column = "formatId"),
          @Result(property = "transformer", column = "transformerName"),
          @Result(property = "integrationProfileFormatAttributes", column = "id", javaType = List.class,
                many = @Many(select = "getIntegrationProfileFormatAttributes")),
          @Result(property = "active", column = "active"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    List<IntegrationProfileFormat> selectAll();

    @SelectProvider(type = IntegrationProfileFormatSQLBuilder.class, method = "buildIntegrationProfileFormatSearchQuery")
    @Results(value = {
          @Result(property = "integrationProfileFormatId", column = "Id", id = true),
          @Result(property = "integrationProfileId", column = "integrationProfileId"),
          @Result(property = "formatId", column = "formatId"),
          @Result(property = "transformer", column = "transformerName"),
          @Result(property = "integrationProfileFormatAttributes", column = "id", javaType = List.class,
                many = @Many(select = "getIntegrationProfileFormatAttributes")),
          @Result(property = "active", column = "active"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    List<IntegrationProfileFormat> select(IntegrationProfileFormat integrationProfileFormat);

    @Select("SELECT Id, integrationProfileFormatId, integrationProfileFormatAttrTypeCode, value, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM Network.IntegrationProfileFormatAttribute WHERE integrationProfileFormatId = #{id}")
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

    @Select("SELECT code FROM Network.Format WHERE Id = #{id}")
    String getFormat(int id);

    @Insert("INSERT INTO `Network`.`IntegrationProfileFormat` " +
          "(`Id`, `integrationProfileId`, `formatId`, `transformerName`, `active`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
          "VALUES (null, #{integrationProfileId}, #{formatId}, #{transformer}, #{active}, " +
          "#{createdDateUtc}, #{createdBy}, #{lastModifiedByDateUtc}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "integrationProfileFormatId")
    int insert(IntegrationProfileFormat integrationProfileFormat);

    @Insert("INSERT INTO `Network`.`IntegrationProfileFormatAttribute` " +
          "(`Id`, `integrationProfileFormatId`, `integrationProfileFormatAttrTypeCode`, `value`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
          "VALUES (null, #{integrationProfileFormatId}, #{code}, #{value}, " + "#{createdDateUtc}, #{createdBy}, " + "#{lastModifiedByDateUtc}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "integrationProfileFormatAttributeId")
    int insertIntegrationProfileFormatAttribute(IntegrationProfileFormatAttribute integrationProfileFormatAttribute);

    @Update("UPDATE `Network`.`IntegrationProfileFormat` " +
          "SET `integrationProfileId` = #{integrationProfileId}, `formatId` = #{formatId}, `transformerName` = #{transformer}, " +
          "`active` = #{active}, `createdDate` = #{createdDateUtc}, `createdBy` = #{createdBy}, `lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{integrationProfileFormatId}")
    void update(IntegrationProfileFormat integrationProfileFormat);

    @Update("UPDATE `Network`.`IntegrationProfileFormatAttribute` " +
          "SET `integrationProfileFormatId` = #{integrationProfileFormatId}, `integrationProfileFormatAttrTypeCode` = #{code}, " +
          "`value` = #{value}, `createdDate` = #{createdDateUtc}, `createdBy` = #{createdBy}, `lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy}  " +
          "WHERE `Id` = #{integrationProfileFormatAttributeId}")
    int updateIntegrationProfileFormatAttribute(IntegrationProfileFormatAttribute integrationProfileFormatAttribute);


    @Delete("DELETE FROM `Network`.`IntegrationProfileFormat` " +
          "WHERE Id = #{id}")
    int delete(int id);

    @Delete("DELETE FROM `Network`.`IntegrationProfileFormatAttribute` " +
          "WHERE integrationProfileFormatId = #{id}")
    int deleteIntegrationProfileFormatAttribute(int id);
}
