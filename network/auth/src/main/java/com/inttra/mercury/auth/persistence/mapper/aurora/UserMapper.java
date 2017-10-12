package com.inttra.mercury.auth.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserRole;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface UserMapper {

    @Select("SELECT u.userId, u.login as loginName, u.networkParticipantId, npi.value as companyId, u.firstName, u.surName, " +
            "u.companyName, u.emailAddress, u.primaryPhone, u.lastModifiedDate, u.lastModifiedBy " +
            "FROM Network.`User` u LEFT OUTER JOIN Identifier npi on npi.networkParticipantId = u.networkParticipantId " +
            "and npi.type = 'inttraCompanyId' where u.userId = #{userId}")
    User getUserById(int userId);

    @Select("SELECT u.userId, u.login as loginName, u.networkParticipantId, npi.value as companyId, u.firstName, u.surName, " +
            "u.companyName, u.emailAddress, u.primaryPhone, u.lastModifiedDate, u.lastModifiedBy " +
            "FROM Network.`User` u LEFT OUTER JOIN Identifier npi on npi.networkParticipantId = u.networkParticipantId " +
            "and npi.type = 'inttraCompanyId' where u.login = #{loginName}")
    User getUserByLogin(String loginName);

    @Select("SELECT userId, role, effectiveStartDt as effectiveStartDateUtc, effectiveEndDt as effectiveEndDateUtc, lastModifiedBy, lastModifiedDt as lastModifiedDateUtc " +
            "FROM Network.UserRole where userId = #{userId} and role = #{role}")
    @Results(id="UserRoleResult", value = {
            @Result(column = "userId", property = "userId"),
            @Result(column = "role", property = "role"),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "lastModifiedDt", property = "lastModifiedDateUtc")
    })
    UserRole getUserRole(int userId, String role);

    @Select("SELECT userId, role, effectiveStartDt as effectiveStartDateUtc, effectiveEndDt as effectiveEndDateUtc, lastModifiedBy, lastModifiedDt as lastModifiedDateUtc " +
            "FROM Network.UserRole where userId = #{userId}")
    @ResultMap("UserRoleResult")
    List<UserRole> getUserRoles(int userId);

    @Insert("INSERT INTO Network.`User` " +
            "(userId, login, networkParticipantId, firstName, surName, companyName, emailAddress, primaryPhone, lastModifiedDate, lastModifiedBy) " +
            "VALUES(null, #{loginName}, #{networkParticipantId}, #{firstName}, #{surName}, #{companyName}, #{emailAddress}, #{primaryPhone}, CURRENT_TIMESTAMP, '')")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int addUser(User user);

    @Insert("INSERT INTO Network.UserRole " +
            "(userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt) " +
            "VALUES(#{userId}, #{role}, #{effectiveStartDateUtc}, #{effectiveEndDateUtc}, #{lastModifiedBy}, #{lastModifiedDateUtc}) ")
    void addUserRole(UserRole userRole);

}