package com.inttra.mercury.auth.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Token;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 *
 */
public interface TokenMapper {

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, " +
            "`tokenGeneratedUtc`, `tokenLastAccessUtc`, `principalDetails` FROM `Token` WHERE `clientId` = #{clientId}")
    @Results(id="AuthResult", value = {
          @Result(column = "accessToken", property = "accessToken", id = true),
          @Result(column = "clientId", property = "clientId"),
          @Result(column = "userId", property = "userId"),
          @Result(column = "grantType", property = "grantType"),
          @Result(column = "tokenExpiryType", property = "tokenExpiryType"),
          @Result(column = "tokenTTL", property = "tokenTtl"),
          @Result(column = "tokenGeneratedUtc", property = "tokenGeneratedUtc"),
          @Result(column = "tokenLastAccessUtc", property = "tokenLastAccessUtc"),
          @Result(column = "tokenTTL", property = "tokenTtl"),
          @Result(column = "principalDetails", property = "principalDetails"),
          @Result(column = "switchCompanyId", property = "switchCompanyId"),
          @Result(column = "switchLoginName", property = "switchLoginName"),
          @Result(column = "contextSwitchType", property = "contextSwitchType")
    })
    Token getTokenbyClientId(String clientId);

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, " +
            "`tokenGeneratedUtc`, `tokenLastAccessUtc`, `principalDetails`, `switchCompanyId`, `switchLoginName`, " +
            "`contextSwitchType` FROM `Token` WHERE `accessToken` = #{accessToken}")
    @ResultMap("AuthResult")
    Token getToken(String accessToken);

    @Insert("INSERT INTO `Token` (`accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, " +
            "`tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc`, `principalDetails`, " +
            "`switchCompanyId`, `switchLoginName`, `contextSwitchType`) " +
          "VALUES (#{accessToken}, #{clientId}, #{userId}, #{grantType}, #{tokenExpiryType}, #{tokenTtl}, " +
            "#{tokenGeneratedUtc}, #{tokenLastAccessUtc}, #{principalDetails}, " +
            "#{switchCompanyId}, #{switchLoginName}, #{contextSwitchType})")
    int insert(Token token);

    @Update("UPDATE `Token` SET `accessToken` = #{accessToken}, `clientId` = #{clientId}, `userId` = #{userId}, " +
          "`grantType` = #{grantType}, `tokenExpiryType` = #{tokenExpiryType}, `tokenTTL` = #{tokenTtl}, " +
          "`tokenGeneratedUtc` = #{tokenGeneratedUtc}, `tokenLastAccessUtc` = #{tokenLastAccessUtc}, " +
            "`principalDetails` = #{principalDetails}, `switchCompanyId` = #{switchCompanyId}, " +
            "`switchLoginName` = #{switchLoginName}, `contextSwitchType` = #{contextSwitchType} " +
          "WHERE `accessToken` = #{accessToken}")
    int update(Token token);

    @Delete("DELETE FROM `Token` WHERE `clientId` = #{clientId}")
    int delete(String clientId);

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, " +
            "`tokenGeneratedUtc`, `tokenLastAccessUtc`, `principalDetails`, `switchCompanyId`, " +
            "`switchLoginName`, `contextSwitchType` FROM `Token` " +
            "WHERE `userId` = #{userId} and `tokenExpiryType` = 'OneTimeUse' and tokenTTL > 0")
    @ResultMap("AuthResult")
    List<Token> getActiveOneTimeTokensForUser(Integer userId);

}
