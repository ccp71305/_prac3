package com.inttra.mercury.integrationprofile.persistence.mapper.aurora;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Persist Integration Profile to MySQL using MyBatis
 */
public interface IntegrationProfileMapper {

    @Select("SELECT Id, networkParticipantId, name, integrationProtocolCode, status, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM IntegrationProfile WHERE id = #{id}")
    @Results(id = "IntegrationProfileResult", value = {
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
          "FROM IntegrationProfile")
    @ResultMap("IntegrationProfileResult")
    List<IntegrationProfile> selectAll();

    @Select("SELECT distinct ip.Id, ip.networkParticipantId, ip.name, ip.integrationProtocolCode, ip.status, " +
            " ip.createdDate, ip.createdBy, ip.lastModifiedDate, ip.lastModifiedBy " +
            " FROM Network.Module m " +
            " INNER JOIN Network.Context c ON m.code = c.moduleCode " +
            " INNER JOIN Network.Format f ON f.contextCode = c.code " +
            " INNER JOIN Network.IntegrationProfileFormat ipf ON ipf.formatId = f.Id " +
            " INNER JOIN Network.IntegrationProfile ip ON ip.id = ipf.integrationProfileId " +
            " WHERE m.code = #{modulecode}" )
    @ResultMap("IntegrationProfileResult")
    List<IntegrationProfile> getIntegrationProfilesByModule(@Param("modulecode") String moduleCode);


    @SelectProvider(type = IntegrationProfileSQLBuilder.class, method = "buildIntegrationProfileSearchQuery")
    @ResultMap("IntegrationProfileResult")
    List<IntegrationProfile> select(IntegrationProfile integrationProfile);

    @Select("SELECT Id, integrationProfileId, integrationProfileAttrTypeCode, value, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM IntegrationProfileAttribute WHERE integrationProfileId = #{id}")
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

    @Insert("INSERT INTO `IntegrationProfile` " +
          "(`Id`, `networkParticipantId`, `name`, `integrationProtocolCode`, `status`, `createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{networkParticipantId}, #{name}, #{integrationProtocolCode}, #{status}, " +
          "#{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "integrationProfileId")
    int insert(IntegrationProfile integrationProfile);

    @Insert("INSERT INTO `IntegrationProfileAttribute` " +
          "(`Id`, `integrationProfileId`, `integrationProfileAttrTypeCode`, `value`, `createdBy`, `lastModifiedBy`) " +
          "VALUES (null, #{integrationProfileId}, #{code}, #{value}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "integrationProfileAttributeId")
    int insertIntegrationProfileAttribute(IntegrationProfileAttribute integrationProfileAttribute);

    @Update("UPDATE `IntegrationProfile` " +
          "SET `networkParticipantId` = #{networkParticipantId}, `name` = #{name}, `integrationProtocolCode` = #{integrationProtocolCode}, " +
          "`status` = #{status}, `lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy}  " +
          "WHERE `Id` = #{integrationProfileId}")
    int update(IntegrationProfile integrationProfile);

    @Update("UPDATE `IntegrationProfileAttribute` " +
          "SET `integrationProfileId` = #{integrationProfileId}, `integrationProfileAttrTypeCode` = #{code}, " +
          "`value` = #{value}, `lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy}  " +
          "WHERE `Id` = #{integrationProfileAttributeId}")
    int updateIntegrationProfileAttribute(IntegrationProfileAttribute integrationProfileAttribute);

    @Delete("DELETE FROM `IntegrationProfile` " +
          "WHERE Id = #{id}")
    int delete(int id);

    @Delete("DELETE FROM `IntegrationProfileAttribute` " +
          "WHERE integrationProfileId = #{id}")
    int deleteIntegrationProfileAttribute(int integrationProfileId);

    @SelectProvider(type = IntegrationProfileSQLBuilder.class, method = "buildIntegrationProfileSearchQueryByNameOrEdiId")
    @ResultMap("IntegrationProfileResult")
    List<IntegrationProfile> search(String nameOrEdiId);

    @Select("Select distinct (ipa.value)  from IntegrationProfileAttribute ipa " +
            " inner join IntegrationProfile ip  on (ipa.integrationProfileId=ip.Id) " +
            " where   ipa.integrationProfileAttrTypeCode=#{mftIdOrEdiIdCode} and ipa.value like #{ftpIdOrEdiId}")
    List<String> searchEdiIdFtpId(@Param("mftIdOrEdiIdCode")String mftIdOrEdiIdCode,@Param("ftpIdOrEdiId")String ftpIdOrEdiId);
}
