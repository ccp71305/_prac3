package com.inttra.mercury.auth.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Token;
import org.apache.ibatis.annotations.*;

/**
 *
 */
public interface TokenMapper {

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc` FROM `Network`.`Token` WHERE `clientId` = #{clientId}")
    @Results(id="AuthResult", value = {
          @Result(column = "accessToken", property = "access_token", id = true),
          @Result(column = "clientId", property = "client_id"),
          @Result(column = "userId", property = "user_id"),
          @Result(column = "grantType", property = "grant_type"),
          @Result(column = "tokenExpiryType", property = "token_expiry_type"),
          @Result(column = "tokenTTL", property = "token_ttl"),
          @Result(column = "tokenGeneratedUtc", property = "token_generated_utc"),
          @Result(column = "tokenLastAccessUtc", property = "token_last_access_utc")
    })
    Token getTokenbyClientId(String clientId);

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc` FROM `Network`.`Token` WHERE `accessToken` = #{accessToken}")
    @ResultMap("AuthResult")
    Token getToken(String accessToken);

    @Insert("INSERT INTO `Network`.`Token` (`accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc`) " +
          "VALUES (#{access_token}, #{client_id}, #{user_id}, #{grant_type}, #{token_expiry_type}, #{token_ttl}, #{token_generated_utc}, #{token_last_access_utc})")
    int insert(Token token);

    @Update("UPDATE `Network`.`Token` SET `accessToken` = #{access_token}, `clientId` = #{client_id}, `userId` = #{user_id}, " +
          "`grantType` = #{grant_type}, `tokenExpiryType` = #{token_expiry_type}, `tokenTTL` = #{token_ttl}, `tokenGeneratedUtc` = #{token_generated_utc}, `tokenLastAccessUtc` = #{token_last_access_utc} " +
          "WHERE `accessToken` = #{access_token}")
    int update(Token token);

    @Delete("DELETE FROM `Network`.`Token` WHERE `clientId` = #{clientId}")
    int delete(String clientId);

}
