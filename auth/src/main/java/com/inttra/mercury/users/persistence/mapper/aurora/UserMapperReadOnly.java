package com.inttra.mercury.users.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.users.model.CompanyDomainWhitelist;
import com.inttra.mercury.users.model.GLVParticipantModule;
import com.inttra.mercury.users.model.OfacStatusType;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

import static com.inttra.mercury.users.persistence.mapper.aurora.UserSearchSQLBuilder.SELECT_USER;

public interface UserMapperReadOnly {

    @Select(SELECT_USER + "where u.userId = #{userId}")
    User getUserById(int userId);

    @Select(SELECT_USER + "where u.login = #{loginName} and userStatus <> 'DELETED' limit 1")  // temp workaround for TL
    User getUserByLogin(String loginName);

    @Select(SELECT_USER + "where u.login = #{loginName} and userStatus <> 'DELETED' and u.idpProvider = #{idpProvider}")
    User getUserByLoginAndProvider(@Param("loginName") String loginName, @Param("idpProvider") String idpProvider);

    @Select(SELECT_USER + "where u.login = #{loginName} limit 1") // temp workaround for TL
    User validateUserLoginName(String loginName);

    @Select("SELECT u.userId, LU.USER_ID as legacyUserId, u.networkParticipantId, np.inttraCompanyId as companyId, u.login as loginName, u.password, u.userStatus, u.loginFailure, " +
            "u.firstName, u.surName, u.emailAddress, u.primaryPhone, u.preferredLanguage, u.idpProvider " +
            "FROM `User` u " +
            "JOIN UserCompany uc on u.userId = uc.userId and uc.preferred = 1 " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId and np.status = 'Active' " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = u.userId and LU.COMPANY_ID = np.inttraCompanyId " +
            "where u.login = #{loginName} limit 1") // temp workaround for TL
    User getUserForLogin(String loginName);

    @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
            "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
            "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);

    @Select("SELECT ur.userId, ur.inttraCompanyId, ur.role, r.description, r.category, 'new' as type, ur.effectiveStartDt, ur.effectiveEndDt , ur.lastModifiedBy, ur.lastModifiedDt " +
            "FROM UserRole ur JOIN Role r on r.role = ur.role where userId = #{userId}")
    @Results(id="UserRoleResult", value = {
            @Result(column = "userId", property = "userId"),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "role", property = "role"),
            @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
            @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "lastModifiedDt", property = "lastModifiedDateUtc")
    })
    List<UserRole> getUserRoles(UserCompany userCompany);

    @Select("SELECT description FROM PasswordSequences where description = #{password} LIMIT 1")
    List<String> getPasswordCommonWordMatches(String password);

    @Select("SELECT description FROM PasswordSequences where description like #{password}  LIMIT 1")
    List<String> getPasswordSequenceMatches(String password);

    @Select("SELECT uc.userId, uc.inttraCompanyId, np.Id as networkParticipantId, LU.USER_ID as legacyUserId, np.name as companyName, uc.preferred, uc.lastModifiedBy, uc.lastModifiedDate as lastModifiedDateUtc " +
            "FROM UserCompany uc " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId AND np.status = 'Active' " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = uc.userId and LU.COMPANY_ID = uc.inttraCompanyId " +
            "where uc.userId = #{userId}")
    List<UserCompany> getUserCompanies(int userId);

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
            "from UserOfacStatus where userId=#{userId} order by lastModifiedDate desc limit 1 ")
    @ResultMap("UserOfacResult")
    UserOfacStatus getLatestUserOfacStatusForUser(Integer userId);

    @Select("SELECT id, userId, firstName, middleName, surName, ofacStatus, lastModifiedDate as lastModifiedDateUtc, lastModifiedBy " +
            "from UserOfacStatus where id=#{id}")
    @ResultMap("UserOfacResult")
    UserOfacStatus getUserOfacStatusById(Integer id);

    @SelectProvider(type = UserSearchSQLBuilder.class, method = "buildUserSearchQuery")
    List<User> searchUsers(UserSearchRequest userSearchRequest);

    @Select("SELECT role, module, description, role as name, 'new' as type, category from Role where display = 1")
    List<UserRole> getAllDisplayRoles();

    @Select("SELECT role, module, description, role as name, 'new' as type, category from Role")
    List<UserRole> getAllRoles();

    @Select("select nf.functionCode from NetworkFunction nf " +
            "JOIN NetworkParticipant np on np.Id = nf.networkParticipantId " +
            "where np.inttraCompanyId = #{inttraCompanyId}")
    List<String> getUserCompanyFunctions(Integer inttraCompanyId);

    @Select("SELECT id as networkParticipantId, name as companyName FROM Network.NetworkParticipant where inttraCompanyId = #{inttraCompanyId}")
    UserCompany getCompanyName(Integer inttraCompanyId);

    @Select("select Id from Network.NetworkParticipant where " +
            "(" +
            "Id = (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) as id from NetworkParticipant n where Id=#{networkParticipantId})" +
            " or " +
            "globalParentId = (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) as id from NetworkParticipant n where Id=#{networkParticipantId})" +
            ")")
    List<Integer> getRelatedCompanies(Integer networkParticipantId);

    @Select("select gp.id, gp.inttraCompanyId, np.name, gp.active, gp.lastModifiedDate, gp.lastModifiedBy " +
            "from GLVParticipant gp " +
            "inner join NetworkParticipant np " +
            "on gp.inttraCompanyId = np.inttraCompanyId where gp.inttraCompanyId = #{inttraCompanyId} " +
            "LIMIT 1")
    GLVParticipantModule getGLVParticipant(int inttraCompanyId);

    @Select("select entityId from Network.IdentityProvider where providerName = #{idpProvider} LIMIT 1" )
    String getEntityIdForProvider(String idpProvider);

    @Select("select Id, userId, legacyUser, attributeTypeCode, value, " +
            "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            "FROM Network.UserAttribute where userId = #{userId} and legacyUser = #{legacyUser} ")
    List<UserAttribute> getUserAttributes(@Param("userId") int userId, @Param("legacyUser") boolean isLegacyUser);

    @Select("select Id, userId, legacyUser, attributeTypeCode, value, " +
            "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            "FROM Network.UserAttribute where userId = #{userId} and legacyUser = #{legacyUser} and attributeTypeCode = #{code} limit 1")
    UserAttribute getUserAttribute(@Param("userId") int userId, @Param("legacyUser") boolean isLegacyUser, @Param("code") String attributeCodeType);


    @Select("SELECT nphv.childInttraCompanyId FROM Network.V_NetworkParticipant_Hierarchy nphv WHERE " +
            " nphv.parentInttraCompanyId = #{parentInttraCompanyId}")
    List<Integer> getChildrenInttraCompanyIds(@Param("parentInttraCompanyId") int parentInttraCompanyId);

    @Select("SELECT password FROM Network.`User` WHERE userId = #{userId}")
    String getUserPassword(@Param("userId") int userId);

    @Select("SELECT password FROM Network.LEGACY_USERS WHERE USER_ID = #{legacyUserId}")
    String getLegacyUserPassword(@Param("legacyUserId") int legacyUserId);

    @Select("SELECT id, inttraCompanyId, domain, lastModifiedDate, lastModifiedBy " +
            " FROM Network.CompanyDomainWhitelist where inttraCompanyId = #{inttraCompanyId} and lower(domain) = #{domain}")
    CompanyDomainWhitelist getDomainWhitelist(@Param("domain") String domain, @Param("inttraCompanyId") Integer companyId);

    @Select("SELECT role_Id from Legacy_Role ")
    List<String> getAllLegacyUsers();

    @Select(" SELECT DISTINCT inttraCompanyId FROM (" +
            " SELECT inttraCompanyId FROM Network.NetworkParticipant np WHERE np.globalParentId = (SELECT IFNULL(globalParentId, id)  FROM Network.NetworkParticipant WHERE id = #{networkParticipantId})" +
            " UNION ALL " +
            " SELECT inttraCompanyId FROM Network.NetworkParticipant np1 WHERE np1.Id = (SELECT IFNULL(globalParentId, id)  FROM Network.NetworkParticipant WHERE id = #{networkParticipantId})) temp")
    List<Integer> getAllRelatedINTTRACompanyIds(@Param("networkParticipantId") int networkParticipantId);

    @Select("SELECT id FROM Network.NetworkParticipant WHERE inttraCompanyId = #{inttraCompanyId}")
    int getNetworkParticipantIdForCompany(@Param("inttraCompanyId") Integer inttraCompanyId);

    @Select("SELECT DISTINCT (role_id) FROM Network.Legacy_Role")
    List<String> getAllLegacyRoles();

    @Select("SELECT DISTINCT (`role`) FROM Network.`Role`;")
    List<String> getAllCloudRoles();

    /**
     * Returns submodules entitled for the participant under the requested module.
     */
    @Select("SELECT sm.submodule FROM Network.SubModuleEntitlement sme " +
            "JOIN Network.SubModule sm ON sm.id = sme.submoduleId " +
            "WHERE sme.networkParticipantId = #{networkParticipantId} " +
            "AND sm.module = #{moduleName}")
    List<String> getSubmodulesForNetworkParticipant(@Param("networkParticipantId") int networkParticipantId,
                                                    @Param("moduleName") String moduleName);

    @Select("SELECT gp.inttraCompanyId FROM Network.NetworkParticipant np " +
            "JOIN Network.NetworkParticipant gp ON gp.Id = IFNULL(np.globalParentId, np.Id) " +
            "WHERE np.Id = #{networkParticipantId} LIMIT 1")
    Integer getGlobalParentInttraCompanyId(@Param("networkParticipantId") int networkParticipantId);

    @Select("SELECT value FROM Network.Identifier WHERE networkParticipantId = #{networkParticipantId} AND type = #{identifierType} LIMIT 1")
    String getNetworkParticipantIdentifier(@Param("networkParticipantId") int networkParticipantId, @Param("identifierType") String identifierType);
}
