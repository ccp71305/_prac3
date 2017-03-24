package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.inject.Inject;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Persist Integration Profile to MySQL using MyBatis
 */
public interface IntegrationProfileMapper {

    @Select("SELECT Id, networkParticipantId, name, integrationProtocolCode, status, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM Network.IntegrationProfile WHERE id = #{id}")
    @Results(id = "userResult", value = {
          @Result(property = "integrationProfileID", column = "Id", id = true),
          @Result(property = "networkParticipantID", column = "networkParticipantId"),
          @Result(property = "name", column = "name"),
          @Result(property = "integrationProtocolCode", column = "integrationProtocolCode"),
          @Result(property = "integrationProfileAttributes", column = "id", javaType = List.class,
                many=@Many(select = "getIntegrationProfileAttributes")),
          @Result(property = "status", column = "status"),
          @Result(property = "createdBy", column = "createdBy"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedBy", column = "lastModifiedBy"),
          @Result(property = "lastModifiedByDateUtc", column = "lastModifiedDate"),
    })
    IntegrationProfile selectById(int id);

    @Select("SELECT Id, networkParticipantId, name, integrationProtocolCode, status, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM Network.IntegrationProfile WHERE id in " +
          "(Select integrationProfileId from IntegrationProfileAttribute " +
          "where integrationProfileAttrTypeCode = #{integrationProfileAttrTypeCode} and" +
          "value = #{value}) ")
    IntegrationProfile select(String integrationProfileAttrTypeCode, String value);

    @Select("SELECT integrationProfileAttrTypeCode, value, " +
          "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          "FROM Network.IntegrationProfileAttribute WHERE integrationProfileId = #{id}")
    List<IntegrationProfileAttribute> getIntegrationProfileAttributes(int id);


    List<IntegrationProfile> select(IntegrationProfile integrationProfile);

    @Insert("INSERT INTO `Network`.`IntegrationProfile` " +
          "(`Id`, `networkParticipantId`, `name`, `integrationProtocolCode`, `status`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
          "VALUES (#{integrationProfileID}, #{networkParticipantID}, #{name}, #{integrationProtocolCode}, #{status}, " +
          "#{createdDateUtc}, #{createdBy}, #{lastModifiedByDateUtc}, #{lastModifiedBy})")
    int insert(IntegrationProfile integrationProfile);

    @Insert("INSERT INTO `Network`.`IntegrationProfileAttribute` " +
          "(`integrationProfileId`, `integrationProfileAttrTypeCode`, `value`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
            "VALUES (#{integrationProfileId}, #{integrationProfileAttribute.code}, #{integrationProfileAttribute.value}, " +
          "#{integrationProfileAttribute.createdDateUtc}, #{integrationProfileAttribute.createdBy}, " +
          "#{integrationProfileAttribute.lastModifiedByDateUtc}, #{integrationProfileAttribute.lastModifiedBy})")
    int insert(int integrationProfileId, IntegrationProfileAttribute integrationProfileAttribute);

    void update(IntegrationProfile integrationProfile);

    void delete(IntegrationProfile integrationProfile);
}
