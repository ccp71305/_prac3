package com.inttra.mercury.auth.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Token;
import org.apache.ibatis.annotations.*;

/**
 *
 */
public interface TokenMapper {

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc` FROM `Network`.`Token` WHERE `clientId` = #{clientId}")
    @Results(id="AuthResult", value = {
          @Result(column = "accessToken", property = "accessToken", id = true),
          @Result(column = "clientId", property = "clientId"),
          @Result(column = "userId", property = "userId"),
          @Result(column = "grantType", property = "grantType"),
          @Result(column = "tokenExpiryType", property = "tokenExpiryType"),
          @Result(column = "tokenTTL", property = "tokenTtl"),
          @Result(column = "tokenGeneratedUtc", property = "tokenGeneratedUtc"),
          @Result(column = "tokenLastAccessUtc", property = "tokenLastAccessUtc")
    })
    Token getTokenbyClientId(String clientId);

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc` FROM `Network`.`Token` WHERE `accessToken` = #{accessToken}")
    @ResultMap("AuthResult")
    Token getToken(String accessToken);

    @Insert("INSERT INTO `Network`.`Token` (`accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc`) " +
          "VALUES (#{accessToken}, #{clientId}, #{userId}, #{grantType}, #{tokenExpiryType}, #{tokenTtl}, #{tokenGeneratedUtc}, #{tokenLastAccessUtc})")
    int insert(Token token);

    @Update("UPDATE `Network`.`Token` SET `accessToken` = #{accessToken}, `clientId` = #{clientId}, `userId` = #{userId}, " +
          "`grantType` = #{grantType}, `tokenExpiryType` = #{tokenExpiryType}, `tokenTTL` = #{tokenTtl}, `tokenGeneratedUtc` = #{tokenGeneratedUtc}, `tokenLastAccessUtc` = #{tokenLastAccessUtc} " +
          "WHERE `accessToken` = #{accessToken}")
    int update(Token token);

    @Delete("DELETE FROM `Network`.`Token` WHERE `clientId` = #{clientId}")
    int delete(String clientId);

}
