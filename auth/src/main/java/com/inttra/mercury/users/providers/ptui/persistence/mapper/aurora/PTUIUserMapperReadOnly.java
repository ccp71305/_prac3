package com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;
import java.util.List;
import static com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserSearchSQLBuilder.SELECT_LEGACY_USER;

public interface PTUIUserMapperReadOnly {

    @Select(SELECT_LEGACY_USER + "where LU.LOGIN_NAME = #{loginName} and LU.MIGRATED = 0 and LU.USER_ACCOUNT_STATUS <> 'DEL' ")
    List<PTUIUserDetails> getUserDetailsByLogin(String loginName);

    @Select("SELECT LU.USER_ID as userId, LU.MIGRATED as migrated, LU.LOGIN_NAME as loginName, np.Id as networkParticipantId, " +
            "LU.FIRST_NAME firstName, LU.SURNAME as surname, LU.PRIMARY_PHONE as primaryPhone, LU.EMAIL_ADDRESS as emailAddress, " +
            "LU.USER_ACCOUNT_STATUS as userAccountStatus, LU.PASSWORD as password, LU.LOGIN_FAILURE as loginFailure, " +
            "LU.COMPANY_ID as inttraCompanyId, LU.ADMIN as admin, LU.FORCE_MIGRATION as forceMigration, LU.PREFERRED_LANGUAGE as preferredLanguage," +
            "np.globalId as globalId " +
            "FROM Network.LEGACY_USERS LU JOIN NetworkParticipant np on np.inttraCompanyId = LU.COMPANY_ID and np.status = 'Active' " +
            "where LU.LOGIN_NAME = #{loginName} and LU.MIGRATED = 0 and LU.USER_ACCOUNT_STATUS <> 'DEL' ")
    List<PTUIUserDetails> getUserForLogin(String loginName);

    @Select(SELECT_LEGACY_USER + "where LU.USER_ID = #{userId}")
    PTUIUserDetails getUserDetailsById(int userId);

    @Select(SELECT_LEGACY_USER + "where LU.NEW_USER_ID = #{userId} and LU.COMPANY_ID = #{companyId}")
    PTUIUserDetails getMigratedUser(User user);

    @Select(SELECT_LEGACY_USER + "where LU.NEW_USER_ID = #{userId}")
    List<PTUIUserDetails> getLegacyUsersForNetworkUser(Integer userId);

    @Select("SELECT LU.USER_ID from Network.LEGACY_USERS LU " + "where LU.NEW_USER_ID = #{userId} and LU.COMPANY_ID = #{companyId}")
    Integer getLegacyUserId(User user);

    @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
            "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
            "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);

    @Select("SELECT LU.USER_ID as userId from Network.LEGACY_USERS LU where LU.COMPANY_ID = #{inttraCompanyId}")
    List<Integer> listUsersOfCompany(String inttraCompanyId);

    @SelectProvider(type = PTUIUserSearchSQLBuilder.class, method = "buildUserSearchQuery")
    List<PTUIUserDetails> searchUsers(UserSearchRequest userSearchRequest);

    @Update("UPDATE Network.LEGACY_USERS " +
            "SET FIRST_NAME=#{firstName}, SURNAME=#{surName}, MIDDLE_NAME=#{middleName}, " +
            "PRIMARY_PHONE=#{primaryPhone}, MOBILE_PHONE=#{mobilePhone}, FAX=#{fax}, PREFERRED_LANGUAGE=#{preferredLanguage}, " +
            "ADMIN=#{legacyAdmin}, FORCE_MIGRATION = #{forceSecurityUpgrade}, EMAIL_ADDRESS = #{emailAddress} WHERE USER_ID=#{legacyUserId}")
    void updateUser(User user);

    @Update("UPDATE Network.LEGACY_USERS " +
            "SET PREFERRED_LANGUAGE = #{preferredLanguage} where USER_ID=#{userId}")
    void setPreferredLanguage(User user);

  @Select("SELECT lur.userId userId , lur.inttraCompanyId, CAST(lur.role_id as CHAR) as `role`, lr.name , lr.description, " +
          " 'legacy' `type` from Network.Legacy_Role  lr INNER JOIN Network.Legacy_UserRole lur ON lr.role_id  = lur.role_id " +
          " where lur.userId = #{userId}")
  List<UserRole> getLegacyRoles(int userId);

  @Select("SELECT nphv.childInttraCompanyId FROM Network.V_NetworkParticipant_Hierarchy nphv WHERE " +
            " nphv.parentInttraCompanyId = #{parentInttraCompanyId}")
  List<Integer> getChildrenInttraCompanyIds(@Param("parentInttraCompanyId") int parentInttraCompanyId);
}

