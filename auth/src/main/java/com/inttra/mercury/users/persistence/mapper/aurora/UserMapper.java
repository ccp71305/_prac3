package com.inttra.mercury.users.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.UpdateProvider;
import org.apache.ibatis.annotations.Param;

import static com.inttra.mercury.users.persistence.mapper.aurora.UserSearchSQLBuilder.SELECT_USER;

public interface UserMapper {

    @Select(SELECT_USER + "where u.userId = #{userId}")
    User getUserById(int userId);

    @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
            "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
            "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);

    @Insert("INSERT INTO `User` " +
            "(userId, login, password, networkParticipantId, firstName, middleName, surName, companyName, " +
            "emailAddress, secondaryEmailAddress, primaryPhone, mobilePhone, fax, " +
            "lastLegalAgreementId, lastLegalAgreementDate, preferredLanguage, createdDate, createdBy, userStatus, loginFailure, userType, idpProvider) " +
            "VALUES(null, #{loginName}, #{password}, (Select Id from NetworkParticipant where inttraCompanyId=#{companyId} AND status='Active')," +
            " #{firstName}, #{middleName}, #{surName}, #{companyName}, " +
            "#{emailAddress}, #{secondaryEmailAddress}, #{primaryPhone}, #{mobilePhone}, #{fax}, " +
            "#{lastLegalAgreementId}, #{lastLegalAgreementDate}, #{preferredLanguage}, CURRENT_TIMESTAMP, #{createdBy}, 'STAGED', 0, #{userType}, #{idpProvider})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int addUser(User user);

    @Insert("INSERT INTO UserRole " +
            "(userId, inttraCompanyId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt) " +
            "VALUES(#{userId}, #{inttraCompanyId}, #{role}, #{effectiveStartDateUtc}, #{effectiveEndDateUtc}, #{lastModifiedBy}, #{lastModifiedDateUtc}) ")
    void addUserRole(UserRole userRole);

    @UpdateProvider(type = UserSqlBuilder.class, method = "buildUserUpdateQuery")
    void updateUser(User user);

    @Delete("Delete from UserRole where userId=#{userId}")
    void deleteRoles(int userId);

    @Delete("Delete from User where userId=#{userId}")
    void deleteUser(int userId);

    @Insert("UPDATE Network.User SET lastLegalAgreementId = #{lastLegalAgreementId}, lastLegalAgreementDate = #{lastLegalAgreementDate} where userId = #{userId} ")
    void updateUserLegalAgreement(User user);

    @Insert("INSERT INTO UserCompany " +
            "(userId, inttraCompanyId, preferred, lastModifiedBy, lastModifiedDate) " +
            "VALUES(#{userId}, #{inttraCompanyId}, #{preferred}, #{lastModifiedBy}, CURRENT_TIMESTAMP) ")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void addUserCompany(UserCompany userCompany);

    @Update("Update UserCompany set preferred = #{preferred}, lastModifiedBy = #{lastModifiedBy}, lastModifiedDate = CURRENT_TIMESTAMP " +
            "where userId = #{userId} and inttraCompanyId = #{inttraCompanyId}")
    void updateUserCompany(UserCompany userCompany);

    @Delete("Delete from UserCompany where userId = #{userId}")
    void deleteUserCompanies(int userId);

    @Delete("Delete from UserCompany where userId = #{userId} and inttraCompanyId = #{companyId}")
    void deleteUserCompany(User user);

    @Insert("INSERT INTO Network.UserOfacStatus " +
            "(id, userId, firstName, middleName, surName, ofacStatus, lastModifiedDate, lastModifiedBy) " +
            "VALUES(null, #{userId}, #{firstName}, #{middleName}, #{surName}, #{ofacStatus, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, CURRENT_TIMESTAMP, #{lastModifiedBy})")
    void insertOfacStatusForUser(UserOfacStatus userOfacStatus);

    @Update({"UPDATE Network.UserOfacStatus " +
            "SET userId=#{userId}, firstName=#{firstName}, middleName=#{middleName}, surName=#{surName}, " +
            "ofacStatus=#{ofacStatus, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, lastModifiedDate=#{lastModifiedDateUtc}, lastModifiedBy=#{lastModifiedBy} " +
            "WHERE id=#{id}"})
    void updateOfacStatusForUser(UserOfacStatus userOfacStatus);

    @Update("Update Network.User set lastLogin = #{lastLogin} where userId = #{userId}")
    void updateLastLoginDate(User user);

    @Update("Update Network.User set loginFailure = loginFailure + 1 where userId = #{userId}")
    void incrementLoginFailCounter(Integer userId);

    @Update("Update Network.User set loginFailure = 0 where userId = #{userId}")
    void resetLoginFailCounter(Integer userId);

    @Update("Update Network.User set userStatus = 'ACTIVE', loginFailure = 0 where login = #{loginName}")
    void activateUser(String loginName);

    @Update("Update Network.User set userStatus = 'ACTIVE', loginFailure = 0 where userId = #{userId}")
    void activateUserById(int userId);

    @Update("Update Network.User set userStatus = 'STAGED', loginFailure = 0 where userId = #{userId}")
    void undeleteUserById(int userId);

    @Update("Update Network.User set userStatus = 'SUSPENDED' where userId = #{userId}")
    void suspendUser(int userId);

    @Update("Update Network.User set userStatus = 'LOCKED_OUT' where userId = #{userId} and loginFailure >= 10")
    void lockUser(Integer userId);

    @Update("Update Network.User set password = #{newPassword}, userPasswordStatus = 'PERM', userStatus = 'ACTIVE', loginFailure = 0 where login = #{loginName}")
    void setPassword(ChangePasswordRequest changePasswordRequest);

    @Update("Update Network.User set password = #{newPassword}, userPasswordStatus = 'PERM', userStatus = 'ACTIVE' where login = #{loginName}")
    void setPasswordAndActivateUser(ChangePasswordRequest changePasswordRequest);

    @Update("Update Network.User set preferredLanguage=#{preferredLanguage} where userId = #{userId}")
    void setPreferredLanguage(User user);

    @Update("Update Network.User set userStatus='DELETED', lastModifiedDate=CURRENT_TIMESTAMP, lastModifiedBy=#{lastModifiedBy} where userId = #{userId}")
    void softDeleteUser(User user);

    @Update("Update Network.User set idpProvider=#{idpProvider}, lastModifiedDate=CURRENT_TIMESTAMP, lastModifiedBy=#{lastModifiedBy} where userId = #{userId}")
    void updateIdpProvider(User user);

    @Update("Update Network.User set lastModifiedDate=CURRENT_TIMESTAMP, lastModifiedBy=#{loggedInUserId} where userId = #{userId}")
    void auditSuspendOrUnSuspendedUser(@Param("userId") Integer userId, @Param("loggedInUserId") String loggedInUserId);
}
