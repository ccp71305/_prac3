package com.inttra.mercury.users.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.users.model.UserLegalAgreement;
import com.inttra.mercury.users.model.UserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface UserMapper {

    @Select("SELECT u.userId, u.login as loginName, u.networkParticipantId, npi.value as companyId, u.firstName, u.surName, " +
            "u.companyName, u.emailAddress, u.primaryPhone, u.lastModifiedDate, u.lastModifiedBy " +
            "FROM `User` u LEFT OUTER JOIN Identifier npi on npi.networkParticipantId = u.networkParticipantId " +
            "and npi.type = 'inttraCompanyId' where u.userId = #{userId}")
    User getUserById(int userId);

    @Select("SELECT u.userId, u.login as loginName, u.networkParticipantId, npi.value as companyId, u.firstName, u.surName, " +
            "u.companyName, u.emailAddress, u.primaryPhone, u.lastModifiedDate, u.lastModifiedBy " +
            "FROM `User` u LEFT OUTER JOIN Identifier npi on npi.networkParticipantId = u.networkParticipantId " +
            "and npi.type = 'inttraCompanyId' where u.login = #{loginName}")
    User getUserByLogin(String loginName);

    @Select("SELECT userId, role, effectiveStartDt as effectiveStartDateUtc, effectiveEndDt as effectiveEndDateUtc, lastModifiedBy, lastModifiedDt as lastModifiedDateUtc " +
            "FROM UserRole where userId = #{userId} and role = #{role}")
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
            "FROM UserRole where userId = #{userId}")
    @ResultMap("UserRoleResult")
    List<UserRole> getUserRoles(int userId);

    @Insert("INSERT INTO `User` " +
            "(userId, login, networkParticipantId, firstName, surName, companyName, emailAddress, primaryPhone) " +
            "VALUES(null, #{loginName}, (Select networkParticipantId from Identifier where type='inttraCompanyId' and value=#{companyId}), #{firstName}, #{surName}, #{companyName}, #{emailAddress}, #{primaryPhone})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int addUser(User user);

    @Insert("INSERT INTO UserRole " +
            "(userId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt) " +
            "VALUES(#{userId}, #{role}, #{effectiveStartDateUtc}, #{effectiveEndDateUtc}, #{lastModifiedBy}, #{lastModifiedDateUtc}) ")
    void addUserRole(UserRole userRole);

    @Update("UPDATE `User` " +
            "SET login=#{loginName}, networkParticipantId=#{networkParticipantId}, firstName=#{firstName}, surName=#{surName}, " +
            "companyName=#{companyName}, emailAddress=#{emailAddress}, primaryPhone=#{primaryPhone}, lastModifiedDate=CURRENT_TIMESTAMP, lastModifiedBy=#{lastModifiedBy}" +
            "WHERE userId=#{userId}")
    void updateUser(int userId, User user);

    @Delete("Delete from UserRole where userId=#{userId}")
    void deleteRoles(int userId);

    @Delete("Delete from User where userId=#{userId}")
    void deleteUser(int userId);

    @Insert("INSERT INTO Network.UserLegalAgreement (userId, legalAgreementId, signedDate) VALUES(#{userId}, #{legalAgreementId}, #{signedDate})")
    void addUserLegalAgreement(UserLegalAgreement userLegalAgreement);

    @Select("SELECT ULA.userId, ULA.legalAgreementId, ULA.signedDate, LA.version, LA.creationDate, LA.legalAgreementLink FROM Network.UserLegalAgreement ULA " +
            "JOIN LegalAgreement LA on LA.legalAgreementId = ULA.legalAgreementId " +
            "where ULA.userId = #{userId} and ULA.signedDate = (select max(signedDate) from UserLegalAgreement where userId=#{userId})")
    UserLegalAgreement getLatestUserLegalAgreement(int userId);

    @Select("SELECT ULA.userId, ULA.legalAgreementId, ULA.signedDate, LA.version, LA.creationDate, LA.legalAgreementLink FROM Network.UserLegalAgreement ULA " +
            "JOIN LegalAgreement LA on LA.legalAgreementId = ULA.legalAgreementId where ULA.userId=#{userId}")
    List<UserLegalAgreement> getAllUserLegalAgreements(int userId);
}