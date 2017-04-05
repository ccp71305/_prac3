package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.common.base.Strings;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

/**
 * Persist Integration Profile to MySQL using MyBatis
 */
public interface IntegrationProfileMapper {

    @Select("SELECT Id, networkParticipantId, name, integrationProtocolCode, status, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM Network.IntegrationProfile WHERE id = #{id}")
    @Results(value = {
          @Result(property = "integrationProfileId", column = "Id", id = true),
          @Result(property = "networkParticipantId", column = "networkParticipantId"),
          @Result(property = "name", column = "name"),
          @Result(property = "integrationProtocolCode", column = "integrationProtocolCode"),
          @Result(property = "integrationProfileAttributes", column = "id", javaType = List.class,
                many = @Many(select = "getIntegrationProfileAttributes")),
          @Result(property = "status", column = "status"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    IntegrationProfile selectById(int id);

    @Select("SELECT Id, networkParticipantId, name, integrationProtocolCode, status, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM Network.IntegrationProfile")
    @Results(value = {
          @Result(property = "integrationProfileId", column = "Id", id = true),
          @Result(property = "networkParticipantId", column = "networkParticipantId"),
          @Result(property = "name", column = "name"),
          @Result(property = "integrationProtocolCode", column = "integrationProtocolCode"),
          @Result(property = "integrationProfileAttributes", column = "id", javaType = List.class,
                many = @Many(select = "getIntegrationProfileAttributes")),
          @Result(property = "status", column = "status"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    List<IntegrationProfile> selectAll();

    @SelectProvider(type = IntegrationProfileSQLBuilder.class, method = "buildIntegrationProfileSearchQuery")
    @Results(value = {
          @Result(property = "integrationProfileId", column = "Id", id = true),
          @Result(property = "networkParticipantId", column = "networkParticipantId"),
          @Result(property = "name", column = "name"),
          @Result(property = "integrationProtocolCode", column = "integrationProtocolCode"),
          @Result(property = "integrationProfileAttributes", column = "id", javaType = List.class,
                many = @Many(select = "getIntegrationProfileAttributes")),
          @Result(property = "status", column = "status"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    List<IntegrationProfile> select(IntegrationProfile integrationProfile);

    @Select("SELECT Id, integrationProfileId, integrationProfileAttrTypeCode, value, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM Network.IntegrationProfileAttribute WHERE integrationProfileId = #{id}")
    @Results(value = {
          @Result(property = "integrationProfileAttributeId", column = "Id", id = true),
          @Result(property = "integrationProfileId", column = "integrationProfileId"),
          @Result(property = "code", column = "integrationProfileAttrTypeCode"),
          @Result(property = "value", column = "value"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    List<IntegrationProfileAttribute> getIntegrationProfileAttributes(int id);

    @Insert("INSERT INTO `Network`.`IntegrationProfile` " +
          "(`Id`, `networkParticipantId`, `name`, `integrationProtocolCode`, `status`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
          "VALUES (null, #{networkParticipantId}, #{name}, #{integrationProtocolCode}, #{status}, " +
          "#{createdDateUtc}, #{createdBy}, #{lastModifiedByDateUtc}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "integrationProfileId")
    int insert(IntegrationProfile integrationProfile);

    @Insert("INSERT INTO `Network`.`IntegrationProfileAttribute` " +
          "(`Id`, `integrationProfileId`, `integrationProfileAttrTypeCode`, `value`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
          "VALUES (null, #{integrationProfileId}, #{code}, #{value}, " + "#{createdDateUtc}, #{createdBy}, " + "#{lastModifiedByDateUtc}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "integrationProfileAttributeId")
    int insertIntegrationProfileAttribute(IntegrationProfileAttribute integrationProfileAttribute);

    @Update("UPDATE `Network`.`IntegrationProfile` " +
          "SET `networkParticipantId` = #{networkParticipantId}, `name` = #{name}, `integrationProtocolCode` = #{integrationProtocolCode}, " +
          "`status` = #{status}, `createdDate` = #{createdDateUtc}, `createdBy` = #{createdBy}, `lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy} " +
          "WHERE `Id` = #{integrationProfileId}")
    int update(IntegrationProfile integrationProfile);

    @Update("UPDATE `Network`.`IntegrationProfileAttribute` " +
          "SET `integrationProfileId` = #{integrationProfileId}, `integrationProfileAttrTypeCode` = #{code}, " +
          "`value` = #{value}, `createdDate` = #{createdDateUtc}, `createdBy` = #{createdBy}, `lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy}  " +
          "WHERE `Id` = #{integrationProfileAttributeId}")
    int updateIntegrationProfileAttribute(IntegrationProfileAttribute integrationProfileAttribute);

    @Delete("DELETE FROM `Network`.`IntegrationProfile` " +
          "WHERE Id = #{id}")
    int delete(int id);

    @Delete("DELETE FROM `Network`.`IntegrationProfileAttribute` " +
          "WHERE integrationProfileId = #{id}")
    int deleteIntegrationProfileAttribute(int integrationProfileId);

}
