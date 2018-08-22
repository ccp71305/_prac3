package com.inttra.mercury.users.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.*;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface UserMapper {

    String SELECT_USER = "SELECT u.userId, LU.USER_ID as legacyUserId, u.login as loginName, u.password, " +
            "u.networkParticipantId, npi.value as companyId, np.name as companyName, " +
            "u.firstName, u.middleName, u.surName, " +
            "u.emailAddress, u.secondaryEmailAddress, u.primaryPhone, u.mobilePhone, u.fax, " +
            "u.createdDate as createdDateUtc, u.lastModifiedDate as lastModifiedDateUtc, u.createdBy, u.lastModifiedBy, " +
            "u.lastLegalAgreementId, u.lastLegalAgreementDate, uos.ofacStatus as userOfacStatus, " +
            "u.userStatus, u.lastLogin, u.loginFailure, u.firstFailure, u.userType " +
            "FROM `User` u LEFT OUTER JOIN Identifier npi on npi.networkParticipantId = u.networkParticipantId and npi.type = 'inttraCompanyId' " +
            "LEFT OUTER JOIN UserOfacStatus uos on uos.userId = u.userId and uos.lastModifiedDate = (select MAX(lastModifiedDate) from UserOfacStatus where userId = uos.userId) " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = u.userId and LU.COMPANY_ID = npi.value " +
            "LEFT OUTER JOIN NetworkParticipant np on np.id = u.networkParticipantId ";

    @Select(SELECT_USER + "where u.userId = #{userId}")
    User getUserById(int userId);

    @Select(SELECT_USER + "where u.login = #{loginName}")
    User getUserByLogin(String loginName);

    @Select("SELECT u.userId, u.networkParticipantId, u.login as loginName, u.password, u.userStatus, u.loginFailure, " +
            "u.firstName, u.surName, u.emailAddress, u.primaryPhone " +
            "FROM `User` u where u.login = #{loginName}")
    User getUserForLogin(String loginName);

    @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
            "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
            "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);

    @Select("SELECT userId, inttraCompanyId, role, effectiveStartDt as effectiveStartDateUtc, effectiveEndDt as effectiveEndDateUtc, lastModifiedBy, lastModifiedDt as lastModifiedDateUtc " +
            "FROM UserRole where userId = #{userId} and role = #{role}")
    @Results(id="UserRoleResult", value = {
            @Result(column = "userId", property = "userId"),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "role", property = "role"),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "lastModifiedDt", property = "lastModifiedDateUtc")
    })
    UserRole getUserRole(int userId, String role);

    @Select("SELECT ur.userId, ur.inttraCompanyId, ur.role, r.description, r.category, 'new' as type, ur.effectiveStartDt as effectiveStartDateUtc, ur.effectiveEndDt as effectiveEndDateUtc, ur.lastModifiedBy, ur.lastModifiedDt as lastModifiedDateUtc " +
            "FROM UserRole ur LEFT OUTER JOIN Role r on r.role = ur.role where userId = #{userId}")
    @ResultMap("UserRoleResult")
    List<UserRole> getUserRoles(UserCompany userCompany);

    @Insert("INSERT INTO `User` " +
            "(userId, login, password, networkParticipantId, firstName, middleName, surName, companyName, " +
            "emailAddress, secondaryEmailAddress, primaryPhone, mobilePhone, fax, " +
            "lastLegalAgreementId, lastLegalAgreementDate, preferredLanguage, createdDate, createdBy, userStatus, loginFailure, userType) " +
            "VALUES(null, #{loginName}, #{password}, (Select networkParticipantId from Identifier where type='inttraCompanyId' and value=#{companyId})," +
            " #{firstName}, #{middleName}, #{surName}, #{companyName}, " +
            "#{emailAddress}, #{secondaryEmailAddress}, #{primaryPhone}, #{mobilePhone}, #{fax}, " +
            "#{lastLegalAgreementId}, #{lastLegalAgreementDate}, #{preferredLanguage}, CURRENT_TIMESTAMP, #{createdBy}, 'STAGED', 0, #{userType})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int addUser(User user);

    @Insert("INSERT INTO UserRole " +
            "(userId, inttraCompanyId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt) " +
            "VALUES(#{userId}, #{inttraCompanyId}, #{role}, #{effectiveStartDateUtc}, #{effectiveEndDateUtc}, #{lastModifiedBy}, #{lastModifiedDateUtc}) ")
    void addUserRole(UserRole userRole);

    @Update("UPDATE `User` " +
            "SET firstName=#{firstName}, middleName=#{middleName}, surName=#{surName}, secondaryEmailAddress=#{secondaryEmailAddress}, " +
            "primaryPhone=#{primaryPhone}, mobilePhone=#{mobilePhone}, fax=#{fax}, lastModifiedDate=CURRENT_TIMESTAMP, " +
            "lastModifiedBy=#{lastModifiedBy} " +
            "WHERE userId=#{userId}")
    void updateUser(User user);

    @Delete("Delete from UserRole where userId=#{userId}")
    void deleteRoles(int userId);

    @Delete("Delete from User where userId=#{userId}")
    void deleteUser(int userId);

    @Insert("UPDATE Network.User SET lastLegalAgreementId = #{lastLegalAgreementId}, lastLegalAgreementDate = #{lastLegalAgreementDate} where userId = #{userId} ")
    void updateUserLegalAgreement(User user);

    @Select("SELECT description FROM PasswordSequences where description = #{password}")
    List<String> getPasswordCommonWordMatches(String password);

    @Select("SELECT description FROM PasswordSequences where description like #{password}")
    List<String> getPasswordSequenceMatches(String password);

    @Insert("INSERT INTO UserCompany " +
            "(userId, inttraCompanyId, preferred, lastModifiedBy, lastModifiedDate) " +
            "VALUES(#{userId}, #{inttraCompanyId}, #{preferred}, #{lastModifiedBy}, CURRENT_TIMESTAMP) ")
    void addUserCompany(UserCompany userCompany);

    @Select("SELECT uc.userId, uc.inttraCompanyId, npi.networkParticipantId, LU.USER_ID as legacyUserId, np.name as companyName, uc.preferred, uc.lastModifiedBy, uc.lastModifiedDate as lastModifiedDateUtc " +
            "FROM UserCompany uc LEFT OUTER JOIN Identifier npi on npi.value = uc.inttraCompanyId and npi.type = 'inttraCompanyId' " +
            "LEFT OUTER JOIN NetworkParticipant np on npi.networkParticipantId = np.id " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = uc.userId and LU.COMPANY_ID = uc.inttraCompanyId " +
            "where uc.userId = #{userId}")
    List<UserCompany> getUserCompanies(int userId);

    @Delete("Delete from UserCompany where userId = #{userId}")
    void deleteUserCompanies(int userId);

    @Delete("Delete from UserCompany where userId = #{userId} and inttraCompanyId = #{companyId}")
    void deleteUserCompany(User user);

    @Select("SELECT module FROM Network.ParticipantModuleMigration where networkParticipantId = " +
            "(SELECT networkParticipantId from Identifier where type='inttraCompanyId' and value = #{inttraCompanyId}) " +
            "and migratedDate <= CURRENT_TIMESTAMP")
    List<String> getMigratedModulesForCompany(Integer inttraCompanyId);

    @Select("SELECT id, userId, firstName, middleName, surName, ofacStatus, lastModifiedDate as lastModifiedDateUtc, lastModifiedBy from UserOfacStatus")
    @Results(id="UserOfacResult", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "userId", property = "userId"),
            @Result(column = "firstName", property = "firstName"),
            @Result(column = "middleName", property = "middleName"),
            @Result(column = "surName", property = "surName"),
            @Result(column = "ofacStatus", property = "ofacStatus", javaType = OfacStatusType.class),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "lastModifiedDateUtc", property = "lastModifiedDateUtc")
    })
    List<UserOfacStatus> getUserOfacStatus();

    @Select("SELECT id, userId, firstName, middleName, surName, ofacStatus, lastModifiedDate as lastModifiedDateUtc, lastModifiedBy " +
            "from UserOfacStatus where userId=#{userId}")
    @ResultMap("UserOfacResult")
    List<UserOfacStatus> getUserOfacStatusForUser(Integer userId);

    @Select("SELECT id, userId, firstName, middleName, surName, ofacStatus, lastModifiedDate as lastModifiedDateUtc, lastModifiedBy " +
            "from UserOfacStatus where userId=#{userId} and lastModifiedDate = (select max(lastModifiedDate) from UserOfacStatus where userId=#{userId})")
    @ResultMap("UserOfacResult")
    UserOfacStatus getLatestUserOfacStatusForUser(Integer userId);

    @Select("SELECT id, userId, firstName, middleName, surName, ofacStatus, lastModifiedDate as lastModifiedDateUtc, lastModifiedBy " +
            "from UserOfacStatus where id=#{id}")
    @ResultMap("UserOfacResult")
    UserOfacStatus getUserOfacStatusById(Integer id);

    @Insert("INSERT INTO Network.UserOfacStatus " +
            "(id, userId, firstName, middleName, surName, ofacStatus, lastModifiedDate, lastModifiedBy) " +
            "VALUES(null, #{userId}, #{firstName}, #{middleName}, #{surName}, #{ofacStatus, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, CURRENT_TIMESTAMP, #{lastModifiedBy})")
    void insertOfacStatusForUser(UserOfacStatus userOfacStatus);

    @Update({"UPDATE Network.UserOfacStatus " +
            "SET userId=#{userId}, firstName=#{firstName}, middleName=#{middleName}, surName=#{surName}, " +
            "ofacStatus=#{ofacStatus, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, lastModifiedDate=#{lastModifiedDateUtc}, lastModifiedBy=#{lastModifiedBy} " +
            "WHERE id=#{id}"})
    void updateOfacStatusForUser(UserOfacStatus userOfacStatus);

    @SelectProvider(type = UserSearchSQLBuilder.class, method = "buildUserSearchQuery")
    List<User> searchUsers(UserSearchRequest userSearchRequest);

    @Select("SELECT role, module, description, role as name, 'new' as type, category from Role")
    List<UserRole> getAllRoles();

    @Select("SELECT role, module, description, role as name, 'new' as type, category from Role where module in #{modules}")
    List<UserRole> getAllRolesForModules(String modules);

    @Select("select functionCode from NetworkFunction where networkParticipantId = (select networkParticipantId from Identifier where value=#{inttraCompanyId} and type='inttraCompanyId')")
    List<String> getUserCompanyFunctions(Integer inttraCompanyId);

    @Update("Update Network.User set lastLogin = #{lastLogin} where login = #{loginName}")
    void updateLastLoginDate(User user);

    @Update("Update Network.User set loginFailure = loginFailure + 1 where login = #{loginName}")
    void incrementLoginFailCounter(String loginName);

    @Update("Update Network.User set loginFailure = 0 where login = #{loginName}")
    void resetLoginFailCounter(String loginName);

    @Update("Update Network.User set userStatus = 'ACTIVE', loginFailure = 0 where login = #{loginName}")
    void activateUser(String loginName);

    @Update("Update Network.User set userStatus = 'SUSPENDED' where login = #{loginName}")
    void suspendUser(String loginName);

    @Update("Update Network.User set userStatus = 'LOCKED_OUT' where login = #{loginName} and loginFailure >= 10")
    void lockUser(String loginName);

    @Update("Update Network.User set password = #{newPassword}, userPasswordStatus = 'PERM', userStatus = 'ACTIVE', loginFailure = 0 where login = #{loginName}")
    void setPassword(ChangePasswordRequest changePasswordRequest);

    @Update("Update Network.User set password = #{newPassword}, userPasswordStatus = 'PERM', userStatus = 'ACTIVE' where login = #{loginName}")
    void setPasswordAndActivateUser(ChangePasswordRequest changePasswordRequest);

    @Select("SELECT id as networkParticipantId, name as companyName FROM Network.NetworkParticipant where id = " +
            "(SELECT networkParticipantId from Identifier where type='inttraCompanyId' and value = #{inttraCompanyId})")
    UserCompany getCompanyName(Integer inttraCompanyId);
}