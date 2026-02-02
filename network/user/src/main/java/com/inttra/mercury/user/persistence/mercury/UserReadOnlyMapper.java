package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.model.CompanyDomainWhitelist;
import com.inttra.mercury.user.model.UserSearchRequest;
import com.inttra.mercury.user.persistence.mercury.model.Entitlement;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.persistence.mercury.model.OfacStatusType;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserOfacStatus;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

import static com.inttra.mercury.user.persistence.mercury.UserConstant.SELECT_COMPANY_ADMINS;
import static com.inttra.mercury.user.persistence.mercury.UserConstant.SELECT_USER;

public interface UserReadOnlyMapper {

  @Select(
      "SELECT DISTINCT companyid from ( " +
              " Select lu.COMPANY_ID companyId from Network.LEGACY_USERS lu where " +
              " lu.USER_ACCOUNT_STATUS = 'ACT' and lu.MIGRATED = 0 AND lu.LOGIN_NAME = #{loginName} " +
              " UNION ALL " +
              " SELECT np.inttraCompanyId companyId FROM Network.`User` u  INNER JOIN Network.NetworkParticipant np " +
              " on u.networkParticipantId = np.Id where u.userStatus  = 'ACTIVE' and u.login = #{loginName} ) A limit 1")
  String getInttraCompanyIdForUserLogin(@Param("loginName") String loginName);

  @Select(SELECT_USER + "where u.login = #{loginName}")
  User getUserByLoginName(String loginName);

  @Select(SELECT_USER + "where u.userId = #{userId}")
  User getUserById(int userId);

  @Select(SELECT_USER + "where u.login = #{loginName} and u.idpProvider = #{idpProvider}")
  User validateUserLoginName(@Param("loginName")String loginName, @Param("idpProvider") String idpProvider);

  @Select("select e.networkParticipantId, e.module, m.rootPath, e.effectiveStartDt, e.effectiveEndDt from Entitlement e " +
          "LEFT JOIN Module m ON m.code = e.module " +
          "WHERE networkParticipantId in (select IF(n.globalParentId IS NULL, n.Id, n.globalParentId) as id from NetworkParticipant n " +
          "where n.inttraCompanyId = #{inttraCompanyId})")
  @Results(id="EntitlementResult", value = {
          @Result(column = "networkParticipantId", property = "networkParticipantId"),
          @Result(column = "module", property = "module"),
          @Result(column = "rootPath", property = "rootPath"),
          @Result(column = "effectiveStartDt", property = "effectiveStartDateUtc"),
          @Result(column = "effectiveEndDt", property = "effectiveEndDateUtc"),
  })
  List<Entitlement> getEntitlementsForCompany(String inttraCompanyId);

  @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
          "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
          "where a.NetworkParticipantId = #{id}")
  Address getAddressByNetworkParticipantId(int id);

  @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
          "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a inner join NetworkParticipant np " +
          " on np.id = a.NetworkParticipantId " +
          "where np.inttraCompanyId = #{inttraCompanyId}")
  Address getAddressByInttraCompanyId(@Param("inttraCompanyId") String inttraCompanyId);

  @Select("SELECT lur.userId userId , lur.inttraCompanyId, CAST(lur.role_id as CHAR) as `role`, lr.name , lr.description, " +
          " 'legacy' `type` from Network.Legacy_Role  lr INNER JOIN Network.Legacy_UserRole lur ON lr.role_id  = lur.role_id " +
          " where lur.userId = #{userId}")
  List<UserRole> getLegacyRoles(int userId);

  @Select("SELECT uc.userId, uc.inttraCompanyId, np.Id as networkParticipantId, LU.USER_ID as legacyUserId, np.name as companyName, uc.preferred, uc.lastModifiedBy, uc.lastModifiedDate as lastModifiedDateUtc " +
          "FROM UserCompany uc " +
          "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId AND np.status = 'Active' " +
          "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = uc.userId and LU.COMPANY_ID = uc.inttraCompanyId " +
          "where uc.userId = #{userId}")
  List<UserCompany> getUserCompanies(int userId);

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
          "from UserOfacStatus where userId=#{userId} and lastModifiedDate = (select max(lastModifiedDate) from UserOfacStatus where userId=#{userId})")
  @ResultMap("UserOfacResult")
  UserOfacStatus getLatestUserOfacStatusForUser(int userId);

  @Select("select nf.functionCode from NetworkFunction nf " +
          "JOIN NetworkParticipant np on np.Id = nf.networkParticipantId " +
          "where np.inttraCompanyId = #{inttraCompanyId}")
  List<String> getUserCompanyFunctions(Integer inttraCompanyId);

  @Select("SELECT pmm.module FROM Network.ParticipantModuleMigration pmm " +
          "JOIN NetworkParticipant np on np.Id = pmm.networkParticipantId " +
          "where np.inttraCompanyId = #{inttraCompanyId} and pmm.migratedDate <= CURRENT_TIMESTAMP")
  List<String> getMigratedModulesForCompany(Integer inttraCompanyId);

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

  @Select("SELECT id, userId, linkedUserId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          " FROM Network.LinkedUsers where id = #{id}")
  LinkedUser getLinkedUserById(@Param("id") int id);

  @Select("SELECT id, userId, linkedUserId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
          " FROM Network.LinkedUsers where userId = #{userId} and linkedUserId = #{linkedUserId}")
  LinkedUser getLinkedUser(@Param("userId") int userId, @Param("linkedUserId") int linkedUserId );

  @Select(SELECT_COMPANY_ADMINS)
  List<User> getCompanyAdmins(@Param("networkParticipantId") int networkParticipantId);
   @Select("SELECT id, inttraCompanyId, domain, lastModifiedDate, lastModifiedBy " +
          " FROM Network.CompanyDomainWhitelist where inttraCompanyId = #{inttraCompanyId} and lower(domain) = #{domain}")
    CompanyDomainWhitelist getDomainWhitelist(@Param("domain") String domain, @Param("inttraCompanyId") Integer companyId);

  @SelectProvider(type = UserSearchSQLBuilder.class, method = "buildUserSearchQuery")
  List<User> searchUsers(UserSearchRequest userSearchRequest);

  @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
          "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
          "where a.NetworkParticipantId = #{id}")
  Address getAddress(int id);

  @Select("SELECT DISTINCT (role_id) FROM Network.Legacy_Role")
  List<String> getAllLegacyRoles();

  @Select("SELECT DISTINCT (`role`) FROM Network.`Role`;")
  List<String> getAllRoles();

    @Select("SELECT uc.userId, uc.inttraCompanyId, np.Id as networkParticipantId, np.name as companyName, uc.preferred, uc.lastModifiedBy, uc.lastModifiedDate as lastModifiedDateUtc " +
            "FROM UserCompany uc " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId AND np.status = 'Active' " +
            "where uc.inttraCompanyId = #{parentInttraCompanyId} and uc.preferred = 1")
    List<UserCompany> getPreferredOneUserDetailsForInttraCompanyId(int parentInttraCompanyId);}
