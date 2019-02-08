package com.inttra.mercury.clients.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.clients.model.Status;
import com.inttra.mercury.clients.model.ClientRole;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 *
 */
public interface ClientMapper {

    @Select("select c.clientId, c.clientSecret, c.clientName, c.clientType, c.emailAddress, c.tokenExpiryType, c.tokenTTL, " +
          "c.networkParticipantId, np.inttraCompanyId as companyId, c.status as status, c.domain as domain, c.callbackUrl as callbackUrl, " +
            "c.createdDate, c.createdBy, c.lastModifiedDate, c.lastModifiedBy " +
            "from Client c JOIN NetworkParticipant np on np.Id = c.networkParticipantId " +
            "where c.clientId = #{id} and c.status = '" + Status.ACTIVE + "'")
    @Results(id="ClientResult", value = {
          @Result(column = "clientId", property = "clientId", id = true),
          @Result(column = "clientName", property = "clientName"),
          @Result(column = "clientSecret", property = "clientSecret"),
          @Result(column = "clientType", property = "clientType"),
          @Result(column = "emailAddress", property = "emailAddress"),
          @Result(column = "tokenExpiryType", property = "tokenExpiryType"),
          @Result(column = "tokenTTL", property = "tokenTtl"),
          @Result(column = "networkParticipantId", property = "networkParticipantId"),
          @Result(column = "companyId", property = "companyId"),
          @Result(column = "status", property = "status"),
          @Result(column = "domain", property = "domain"),
          @Result(column = "callbackUrl", property = "callbackUrl"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedByDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    Client selectById(String id);

    @Select("select c.clientId, c.clientSecret, c.clientName, c.clientType, c.emailAddress, c.tokenExpiryType, c.tokenTTL, " +
            "c.networkParticipantId, c.status, c.domain, c.callbackUrl, c.createdDate, c.createdBy, c.lastModifiedDate, c.lastModifiedBy " +
            "from Client c JOIN NetworkParticipant np on np.Id = c.networkParticipantId where np.inttraCompanyId = #{companyId} " +
            "AND c.status = #{status}")
    @ResultMap("ClientResult")
    List<Client> selectByCompanyId(@Param("companyId") int companyId, @Param("status") String status);

    @Insert("INSERT INTO `Client` (`clientId`, `clientSecret`, `clientName`, `clientType`, `emailAddress`, `tokenExpiryType`, " +
            "`tokenTTL`, `status`, `domain`, `callbackUrl`, `networkParticipantId`, " +
            "`createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
          "VALUES (#{clientId}, #{clientSecret}, #{clientName}, #{clientType}, #{emailAddress}, #{tokenExpiryType}, " +
            "#{tokenTtl}, #{status}, #{domain}, #{callbackUrl}, " +
            "#{networkParticipantId}, #{createdDateUtc}, #{createdBy}, #{lastModifiedByDateUtc}, #{lastModifiedBy});")
    int insert(Client client);

    @Insert("INSERT INTO `Client` (`clientId`, `clientSecret`, `clientName`, `clientType`, `emailAddress`, `tokenExpiryType`, " +
            "`tokenTTL`, `status`, `domain`, `callbackUrl`, `networkParticipantId`, " +
            "`createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
            "VALUES (#{clientId}, #{clientSecret}, #{clientName}, #{clientType}, #{emailAddress}, #{tokenExpiryType}, #{tokenTtl}, #{status}, #{domain}, #{callbackUrl}, " +
            "(Select networkParticipantId from Identifier where type='inttraCompanyId' and value=#{companyId}), #{createdDateUtc}, #{createdBy}, #{lastModifiedByDateUtc}, #{lastModifiedBy});")
    int insertWithCompanyId(Client client);

    @Update("UPDATE `Client` SET `clientId` = #{clientId}, `clientSecret` = #{clientSecret}, `clientName` = #{clientName}, `clientType` = #{clientType}, " +
          "`emailAddress` = #{emailAddress}, `tokenExpiryType` = #{tokenExpiryType}, `tokenTTL` = #{tokenTtl}, `status` = #{status}, `networkParticipantId` = #{networkParticipantId}, " +
            "`domain` = #{domain}, `callbackUrl` = #{callbackUrl}, `createdDate` = #{createdDateUtc}, `createdBy` = #{createdBy}, " +
          "`lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy} WHERE `clientId` = #{clientId}")
     int update(Client client);

    @Update("UPDATE `Client` SET `clientSecret` = #{hashedSecret}, `lastModifiedDate` = #{client.lastModifiedByDateUtc}, " +
            "`lastModifiedBy` = #{client.lastModifiedBy} WHERE `clientId` = #{client.clientId}")
    int updateSecret(@Param("client") Client client, @Param("hashedSecret") String hashedSecret);

    @Update("UPDATE `Client` SET `status` = 'Inactive' WHERE `clientId` = #{id}")
    void deactivateClient(String id);

    @Delete("DELETE FROM `Client` WHERE `clientId` = #{id}")
    int delete(String id);

    @Insert("INSERT INTO ClientRole " +
            "(clientId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt) " +
            "VALUES(#{clientId}, #{role}, #{effectiveStartDateUtc}, #{effectiveEndDateUtc}, #{lastModifiedBy}, #{lastModifiedDateUtc}) ")
    void addClientRole(ClientRole clientRole);

    @Delete("Delete from ClientRole where clientId = #{clientId} AND role = #{role}")
    void deleteClientRole(@Param("clientId") String clientId, @Param("role") String role);

    @Delete("Delete from ClientRole where clientId = #{clientId}")
    void deleteClientRoles(String clientId);

    @Select("SELECT cr.clientId, cr.role, cr.effectiveStartDt, cr.effectiveEndDt, " +
            "cr.lastModifiedBy, cr.lastModifiedDt FROM ClientRole cr where cr.clientId = #{clientId} and cr.role=#{role}")
    @Results(id="ClientRoleResult", value = {
            @Result(column = "clientId", property = "clientId"),
            @Result(column = "role", property = "role"),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "lastModifiedDt", property = "lastModifiedDateUtc")
    })
    ClientRole getClientRole(String clientId, String role);

    @Select("SELECT cr.clientId, cr.role, cr.effectiveStartDt, cr.effectiveEndDt, " +
            "cr.lastModifiedBy, cr.lastModifiedDt FROM ClientRole cr where cr.clientId = #{clientId}")
    @ResultMap("ClientRoleResult")
    List<ClientRole> getClientRoles(String clientId);


}


