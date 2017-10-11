package com.inttra.mercury.auth.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ClientRole;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 *
 */
public interface ClientMapper {

    @Select("select c.clientId, c.clientSecret, c.clientName, c.clientType, c.tokenExpiryType, c.tokenTTL, " +
          "c.networkParticipantId, c.status, c.createdDate, c.createdBy, c.lastModifiedDate, c.lastModifiedBy " +
            "from Network.Client c where c.clientId = #{id}")
    @Results(id="ClientResult", value = {
          @Result(column = "clientId", property = "clientId", id = true),
          @Result(column = "clientName", property = "clientName"),
          @Result(column = "clientSecret", property = "clientSecret"),
          @Result(column = "clientType", property = "clientType"),
          @Result(column = "tokenExpiryType", property = "tokenExpiryType"),
          @Result(column = "tokenTTL", property = "tokenTtl"),
            @Result(column = "networkParticipantId", property = "networkParticipantId"),
            @Result(column = "status", property = "status"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedByDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    Client selectById(String id);

    @Insert("INSERT INTO `Network`.`Client` (`clientId`, `clientSecret`, `clientName`, `clientType`, `tokenExpiryType`, " +
            "`tokenTTL`, `status`, `networkParticipantId`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
          "VALUES (#{clientId}, #{clientSecret}, #{clientName}, #{clientType}, #{tokenExpiryType}, #{tokenTtl}, #{status}, " +
            "#{networkParticipantId}, #{createdDateUtc}, #{createdBy}, #{lastModifiedByDateUtc}, #{lastModifiedBy});")
    int insert(Client client);

    @Insert("UPDATE `Network`.`Client` SET `clientId` = #{clientId}, `clientSecret` = #{clientSecret}, `clientName` = #{clientName}, `clientType` = #{clientType}, " +
          "`tokenExpiryType` = #{tokenExpiryType}, `tokenTTL` = #{tokenTtl}, `status` = #{status}, `networkParticipantId` = #{networkParticipantId}, " +
            "`createdDate` = #{createdDateUtc}, `createdBy` = #{createdBy}, " +
          "`lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy} WHERE `clientId` = #{clientId}")
     int update(Client client);

    @Delete("DELETE FROM `Network`.`Client` WHERE `clientId` = #{id}")
    int delete(String id);

    @Select("SELECT `role` FROM Network.ClientRole where clientId = #{clientId}")
    List<String> getClientRoles(String clientId);

    @Insert("INSERT INTO Network.ClientRole " +
            "(clientId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt) " +
            "VALUES(#{clientId}, #{role}, #{effectiveStartDateUtc}, #{effectiveEndDateUtc}, #{lastModifiedBy}, #{lastModifiedDateUtc}) ")
    void addClientRole(ClientRole clientRole);

    @Delete("Delete from ClientRole where clientId = #{clientId}")
    void deleteClientRoles(String clientId);
}


