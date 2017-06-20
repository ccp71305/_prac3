package com.inttra.mercury.auth.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Client;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 *
 */
public interface ClientMapper {

    @Select("select c.clientId, c.clientSecret, c.clientName, c.clientType, c.tokenExpiryType, c.tokenTTL, " +
          "c.status, c.createdDate, c.createdBy, c.lastModifiedDate, c.lastModifiedBy from Network.Client c where c.clientId = #{id}")
    @Results(id="ClientResult", value = {
          @Result(column = "clientId", property = "client_id", id = true),
          @Result(column = "clientName", property = "client_name"),
          @Result(column = "clientSecret", property = "client_secret"),
          @Result(column = "clientType", property = "client_type"),
          @Result(column = "tokenExpiryType", property = "token_expiry_type"),
          @Result(column = "tokenTTL", property = "token_ttl"),
          @Result(column = "status", property = "status"),
          @Result(column = "createdDate", property = "createdDateUtc"),
          @Result(column = "createdBy", property = "createdBy"),
          @Result(column = "lastModifiedDate", property = "lastModifiedByDateUtc"),
          @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    Client selectById(String id);

    @Insert("INSERT INTO `Network`.`Client` (`clientId`, `clientSecret`, `clientName`, `clientType`, `tokenExpiryType`, `tokenTTL`, `status`, `createdDate`, `createdBy`, `lastModifiedDate`, `lastModifiedBy`) " +
          "VALUES (#{client_id}, #{client_secret}, #{client_name}, #{client_type}, #{token_expiry_type}, #{token_ttl}, #{status}, #{createdDateUtc}, #{createdBy}, #{lastModifiedByDateUtc}, #{lastModifiedBy});")
    int insert(Client client);

    @Insert("UPDATE `Network`.`Client` SET `clientId` = #{client_id}, `clientSecret` = #{client_secret}, `clientName` = #{client_name}, `clientType` = #{client_type}, " +
          "`tokenExpiryType` = #{token_expiry_type}, `tokenTTL` = #{token_ttl}, `status` = #{status}, `createdDate` = #{createdDateUtc}, `createdBy` = #{createdBy}, " +
          "`lastModifiedDate` = #{lastModifiedByDateUtc}, `lastModifiedBy` = #{lastModifiedBy} WHERE `clientId` = #{client_id}")
     int update(Client client);

    @Delete("DELETE FROM `Network`.`Client` WHERE `clientId` = #{id}")
    int delete(String id);

}
