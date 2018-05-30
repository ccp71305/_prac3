package com.inttra.mercury.auth.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Token;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 *
 */
public interface TokenMapper {

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc`, `userDetails` FROM `Token` WHERE `clientId` = #{clientId}")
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
          @Result(column = "userDetails", property = "userDetails"),
          @Result(column = "sessionCompanyId", property = "sessionCompanyId"),
          @Result(column = "sessionLoginName", property = "sessionLoginName"),
          @Result(column = "sessionSwitchType", property = "sessionSwitchType")
    })
    Token getTokenbyClientId(String clientId);

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, " +
            "`tokenGeneratedUtc`, `tokenLastAccessUtc`, `userDetails`, `sessionCompanyId`, `sessionLoginName`, " +
            "`sessionSwitchType` FROM `Token` WHERE `accessToken` = #{accessToken}")
    @ResultMap("AuthResult")
    Token getToken(String accessToken);

    @Insert("INSERT INTO `Token` (`accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc`, `userDetails`, `sessionCompanyId`, `sessionLoginName`, `sessionSwitchType`) " +
          "VALUES (#{accessToken}, #{clientId}, #{userId}, #{grantType}, #{tokenExpiryType}, #{tokenTtl}, #{tokenGeneratedUtc}, #{tokenLastAccessUtc}, #{userDetails}, #{sessionCompanyId}, #{sessionLoginName}, #{sessionSwitchType})")
    int insert(Token token);

    @Update("UPDATE `Token` SET `accessToken` = #{accessToken}, `clientId` = #{clientId}, `userId` = #{userId}, " +
          "`grantType` = #{grantType}, `tokenExpiryType` = #{tokenExpiryType}, `tokenTTL` = #{tokenTtl}, " +
          "`tokenGeneratedUtc` = #{tokenGeneratedUtc}, `tokenLastAccessUtc` = #{tokenLastAccessUtc}, " +
            "`userDetails` = #{userDetails}, `sessionCompanyId` = #{sessionCompanyId}, " +
            "`sessionLoginName` = #{sessionLoginName}, `sessionSwitchType` = #{sessionSwitchType} " +
          "WHERE `accessToken` = #{accessToken}")
    int update(Token token);

    @Delete("DELETE FROM `Token` WHERE `clientId` = #{clientId}")
    int delete(String clientId);

    @Select("SELECT `accessToken`, `clientId`, `userId`, `grantType`, `tokenExpiryType`, `tokenTTL`, `tokenGeneratedUtc`, `tokenLastAccessUtc`, `userDetails`, `sessionCompanyId`, `sessionLoginName`, `sessionSwitchType` FROM `Token` " +
            "WHERE `userId` = #{userId} and `tokenExpiryType` = 'OneTimeUse' and tokenTTL > 0")
    @ResultMap("AuthResult")
    List<Token> getActiveOneTimeTokensForUser(Integer userId);

}
