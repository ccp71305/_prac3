package com.inttra.mercury.users.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.*;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface UserMapper {

    String SELECT_USER = "SELECT u.userId, LU.USER_ID as legacyUserId, u.login as loginName, u.password, " +
            "u.networkParticipantId, np.inttraCompanyId as companyId, np.name as companyName, " +
            "u.firstName, u.middleName, u.surName, " +
            "u.emailAddress, u.secondaryEmailAddress, u.primaryPhone, u.mobilePhone, u.fax, " +
            "u.createdDate as createdDateUtc, u.lastModifiedDate as lastModifiedDateUtc, u.createdBy, u.lastModifiedBy, " +
            "u.lastLegalAgreementId, u.lastLegalAgreementDate, uos.ofacStatus as userOfacStatus, " +
            "u.userStatus, u.lastLogin, u.loginFailure, u.firstFailure, u.userType, u.preferredLanguage, u.idpProvider " +
            "FROM `User` u " +
            "JOIN UserCompany uc on u.userId = uc.userId and uc.preferred = 1 " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId and np.status = 'Active' " +
            "LEFT OUTER JOIN UserOfacStatus uos on uos.userId = u.userId and uos.lastModifiedDate = (select MAX(lastModifiedDate) from UserOfacStatus where userId = uos.userId) " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = u.userId and LU.COMPANY_ID = np.inttraCompanyId ";

    @Select(SELECT_USER + "where u.userId = #{userId}")
    User getUserById(int userId);

    @Select(SELECT_USER + "where u.login = #{loginName} and userStatus <> 'DELETED'")
    User getUserByLogin(String loginName);

    @Select(SELECT_USER + "where u.login = #{loginName}")
    User validateUserLoginName(String loginName);

    @Select("SELECT u.userId, u.networkParticipantId, np.inttraCompanyId as companyId, u.login as loginName, u.password, u.userStatus, u.loginFailure, " +
            "u.firstName, u.surName, u.emailAddress, u.primaryPhone, u.preferredLanguage, u.idpProvider " +
            "FROM `User` u " +
            "JOIN UserCompany uc on u.userId = uc.userId and uc.preferred = 1 " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId and np.status = 'Active' " +
            "where u.login = #{loginName}")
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
            "FROM UserRole ur JOIN Role r on r.role = ur.role where userId = #{userId}")
    @ResultMap("UserRoleResult")
    List<UserRole> getUserRoles(UserCompany userCompany);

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

    @Update("UPDATE `User` " +
            "SET firstName=#{firstName}, middleName=#{middleName}, surName=#{surName}, secondaryEmailAddress=#{secondaryEmailAddress}, " +
            "primaryPhone=#{primaryPhone}, mobilePhone=#{mobilePhone}, fax=#{fax}, lastModifiedDate=CURRENT_TIMESTAMP, " +
                "lastModifiedBy=#{lastModifiedBy}, preferredLanguage = #{preferredLanguage} " +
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

    @Update("Update UserCompany set preferred = #{preferred}, lastModifiedBy = #{lastModifiedBy}, lastModifiedDate = CURRENT_TIMESTAMP " +
            "where userId = #{userId} and inttraCompanyId = #{inttraCompanyId}")
    void updateUserCompany(UserCompany userCompany);

    @Select("SELECT uc.userId, uc.inttraCompanyId, np.Id as networkParticipantId, LU.USER_ID as legacyUserId, np.name as companyName, uc.preferred, uc.lastModifiedBy, uc.lastModifiedDate as lastModifiedDateUtc " +
            "FROM UserCompany uc " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId AND np.status = 'Active' " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = uc.userId and LU.COMPANY_ID = uc.inttraCompanyId " +
            "where uc.userId = #{userId}")
    List<UserCompany> getUserCompanies(int userId);

    @Delete("Delete from UserCompany where userId = #{userId}")
    void deleteUserCompanies(int userId);

    @Delete("Delete from UserCompany where userId = #{userId} and inttraCompanyId = #{companyId}")
    void deleteUserCompany(User user);

    @Select("SELECT pmm.module FROM Network.ParticipantModuleMigration pmm " +
            "JOIN NetworkParticipant np on np.Id = pmm.networkParticipantId " +
            "where np.inttraCompanyId = #{inttraCompanyId} and pmm.migratedDate <= CURRENT_TIMESTAMP")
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

    @Select("select nf.functionCode from NetworkFunction nf " +
            "JOIN NetworkParticipant np on np.Id = nf.networkParticipantId " +
            "where np.inttraCompanyId = #{inttraCompanyId}")
    List<String> getUserCompanyFunctions(Integer inttraCompanyId);

    @Update("Update Network.User set lastLogin = #{lastLogin} where userId = #{userId}")
    void updateLastLoginDate(User user);

    @Update("Update Network.User set loginFailure = loginFailure + 1 where userId = #{userId}")
    void incrementLoginFailCounter(Integer userId);

    @Update("Update Network.User set loginFailure = 0 where userId = #{userId}")
    void resetLoginFailCounter(Integer userId);

    @Update("Update Network.User set userStatus = 'ACTIVE', loginFailure = 0 where login = #{loginName}")
    void activateUser(String loginName);

    @Update("Update Network.User set userStatus = 'SUSPENDED' where login = #{loginName}")
    void suspendUser(String loginName);

    @Update("Update Network.User set userStatus = 'LOCKED_OUT' where userId = #{userId} and loginFailure >= 10")
    void lockUser(Integer userId);

    @Update("Update Network.User set password = #{newPassword}, userPasswordStatus = 'PERM', userStatus = 'ACTIVE', loginFailure = 0 where login = #{loginName}")
    void setPassword(ChangePasswordRequest changePasswordRequest);

    @Update("Update Network.User set password = #{newPassword}, userPasswordStatus = 'PERM', userStatus = 'ACTIVE' where login = #{loginName}")
    void setPasswordAndActivateUser(ChangePasswordRequest changePasswordRequest);

    @Select("SELECT id as networkParticipantId, name as companyName FROM Network.NetworkParticipant where inttraCompanyId = #{inttraCompanyId}")
    UserCompany getCompanyName(Integer inttraCompanyId);

    @Select("select Id from Network.NetworkParticipant where " +
            "(" +
            "Id = (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) as id from NetworkParticipant n where Id=#{networkParticipantId})" +
            " or " +
            "globalParentId = (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) as id from NetworkParticipant n where Id=#{networkParticipantId})" +
            ")")
    List<Integer> getRelatedCompanies(Integer networkParticipantId);

    @Update("Update Network.User set preferredLanguage=#{preferredLanguage} where userId = #{userId}")
    void setPreferredLanguage(User user);

    @Update("Update Network.User set userStatus='DELETED', lastModifiedDate=CURRENT_TIMESTAMP, lastModifiedBy=#{lastModifiedBy} where userId = #{userId}")
    void softDeleteUser(User user);

    @Select("select gp.id, gp.inttraCompanyId, np.name, gp.active, gp.lastModifiedDate, gp.lastModifiedBy " +
            "from GLVParticipant gp " +
            "inner join NetworkParticipant np " +
            "on gp.inttraCompanyId = np.inttraCompanyId where gp.inttraCompanyId = #{inttraCompanyId} " +
            "LIMIT 1")
    GLVParticipantModule getGLVParticipant(int inttraCompanyId);

    @Select("select entityId from Network.IdentityProvider where providerName = #{idpProvider} LIMIT 1" )
    String getEntityIdForProvider(String idpProvider);

}
