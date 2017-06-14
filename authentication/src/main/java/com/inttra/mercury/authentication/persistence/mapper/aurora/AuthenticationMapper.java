package com.inttra.mercury.authentication.persistence.mapper.aurora;

import com.inttra.mercury.authentication.model.Client;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 *
 */
public interface AuthenticationMapper {

    @Select("select c.clientId, c.clientSecret, c.clientName, c.clientType, c.tokenExpiryType, c.tokenTTL, " +
          "c.status, c.createdDate, c.createdBy, c.lastModifiedDate, c.lastModifiedBy from Network.Client c where c.clientId = #{id}")
    @Results(id="ClientResult", value = {
          @Result(column = "clientId", property = "clientId", id = true),
          @Result(column = "clientName", property = "clientName"),
          @Result(column = "clientSecret", property = "clientSecret"),
          @Result(column = "clientType", property = "clientType"),
          @Result(column = "tokenExpiryType", property = "tokenExpiryType"),
          @Result(column = "tokenTTL", property = "tokenTTL"),
          @Result(column = "status", property = "status"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedByDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    Client selectById(String id);

    @Select("select c.clientId, c.clientSecret, c.clientName, c.clientType, c.tokenExpiryType, c.tokenTTL, " +
          "c.status, c.createdDate, c.createdBy, c.lastModifiedDate, c.lastModifiedBy from Client c")
    @ResultMap("ClientResult")
    List<Client> selectAll();

    @Insert("INSERT INTO `Network`.`Client` (`clientId`, `clientSecret`, `clientName`, `clientType`, `tokenExpiryType`, `tokenTTL`, `status`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
          "VALUES (#{clientId}, #{clientSecret}, #{clientName}, #{clientType}, #{tokenExpiryType}, #{tokenTTL}, #{status}, #{createdDateUtc}, #{createdBy}, #{lastModifiedByDateUtc}, #{lastModifiedBy});")
    int insert(Client client);

    @Insert("UPDATE `Network`.`Client` SET `clientId` = #{clientId}, `clientSecret` = #{clientSecret}, `clientName` = #{clientName}, `clientType` = #{clientType}, " +
          "`tokenExpiryType` = #{tokenExpiryType}, `tokenTTL` = #{tokenTTL}, `status` = #{status}, `createdDate` = #{createdDateUtc}, `createdBy` = #{createdBy}, " +
          "`lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy} WHERE `clientId` = #{clientId}")
     int update(Client client);

    @Delete("DELETE FROM `Network`.`Client` WHERE `clientId` = #{id}")
    int delete(String id);

}
