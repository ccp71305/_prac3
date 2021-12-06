package com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

import static com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserSearchSQLBuilder.SELECT_LEGACY_USER;

public interface PTUIUserMapper {

    @Select(SELECT_LEGACY_USER + "where LU.USER_ID = #{userId}")
    PTUIUserDetails getUserDetailsById(int userId);

    @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
            "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
            "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);

    @Insert("UPDATE Network.LEGACY_USERS SET LAST_LEGAL_AGREEMENT_ID = #{lastLegalAgreementId}, LAST_LEGAL_AGREEMENT_DATE = #{lastLegalAgreementDate} where USER_ID = #{userId} ")
    void updatePTUIUserLegalAgreement(PTUIUserDetails ptuiUserDetails);

    @Update("Update Network.LEGACY_USERS set LAST_ACCESS = #{lastAccess} where USER_ID = #{userId}")
    void updateLastLoginDate(PTUIUserDetails ptuiUserDetails);

    @Update("Update Network.LEGACY_USERS set LOGIN_FAILURE = LOGIN_FAILURE + 1 where USER_ID = #{userId}")
    void incrementLoginFailCounter(Integer userId);

    @Update("Update Network.LEGACY_USERS set LOGIN_FAILURE = 0 where USER_ID = #{userId}")
    void resetLoginFailCounter(Integer userId);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'ACT', LOGIN_FAILURE = 0 where LOGIN_NAME = #{loginName}")
    void activateUser(String loginName);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'ACT', LOGIN_FAILURE = 0 where USER_ID = #{userId}")
    void activateUserById(int userId);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'SUS' where USER_ID = #{userId}")
    void suspendUser(int userId);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'LKD' where USER_ID = #{userId} and LOGIN_FAILURE >= 10")
    void lockUser(Integer userId);

    @Update("Update Network.LEGACY_USERS set PASSWORD = #{newPassword}, PW_STATUS_CODE = 'PERM', LOGIN_FAILURE = 0, USER_ACCOUNT_STATUS = 'ACT' where LOGIN_NAME = #{loginName}")
    void setPassword(ChangePasswordRequest changePasswordRequest);

    @Insert("INSERT INTO Network.LEGACY_USERS " +
            "(USER_ID, NEW_USER_ID, MIGRATED, PW_STATUS_CODE, LOGIN_NAME, USER_ACCOUNT_STATUS, PASSWORD, " +
            "FIRST_NAME, SURNAME, MIDDLE_NAME, EMAIL_ADDRESS, PRIMARY_PHONE, MOBILE_PHONE, " +
            "FAX, PREFERRED_LANGUAGE, COMPANY_ID, CREATION_DATE) " +
            "VALUES(#{legacyUserId}, #{userId}, 1, null, #{loginName}, 'ACT', null, #{firstName}, #{surName}, #{middleName}, " +
            "#{emailAddress}, #{primaryPhone}, #{mobilePhone}, #{fax}, #{preferredLanguage}, #{companyId}, #{createdDateUtc})")
    @Options(useGeneratedKeys = true, keyProperty = "legacyUserId")
    void insertUser(User user);

    @Update("UPDATE Network.LEGACY_USERS " +
            "SET FIRST_NAME=#{firstName}, SURNAME=#{surName}, MIDDLE_NAME=#{middleName}, " +
            "PRIMARY_PHONE=#{primaryPhone}, MOBILE_PHONE=#{mobilePhone}, FAX=#{fax}, PREFERRED_LANGUAGE=#{preferredLanguage}, " +
            "ADMIN=#{legacyAdmin}, FORCE_MIGRATION = #{forceSecurityUpgrade}, EMAIL_ADDRESS = #{emailAddress} WHERE USER_ID=#{legacyUserId}")
    void updateUser(User user);

    @Update("UPDATE Network.LEGACY_USERS " +
            "SET NEW_USER_ID = #{userId}, MIGRATED = 1 where USER_ID=#{legacyUserId}")
    void updateMigrationStatus(User user);

    @Update("UPDATE Network.LEGACY_USERS " +
            "SET NEW_USER_ID = null where USER_ID=#{legacyUserId}")
    void unlinkUser(Integer legacyUserId);

    @Update("UPDATE Network.LEGACY_USERS " +
            "SET PREFERRED_LANGUAGE = #{preferredLanguage} where USER_ID=#{userId}")
    void setPreferredLanguage(User user);

    @Update("UPDATE Network.LEGACY_USERS " +
            "SET USER_ACCOUNT_STATUS = 'DEL', DELETED_DATE = CURRENT_TIMESTAMP, LAST_MODIFIED_BY = #{lastModifiedBy} where USER_ID=#{userId}")
    void softDeleteUser(User.UserBuilder userBuilder);

    @Update("UPDATE Network.LEGACY_USERS " +
            "SET USER_ACCOUNT_STATUS = 'ACT' where USER_ID=#{userId}")
    void undeleteById(int userId);

    @Insert({
            "<script>",
                "INSERT INTO Network.Legacy_UserRole (userId, inttraCompanyId, role_id, createdBy, lastModifiedBy) VALUES ",
                    "<foreach item='userRole' collection='userRoles' open='' separator=',' close=''>",
                        "(",
                            "#{userRole.userId,jdbcType=INTEGER}, #{userRole.inttraCompanyId,jdbcType=VARCHAR}, #{userRole.role,jdbcType=INTEGER}",
                            ", #{userRole.lastModifiedBy,jdbcType=VARCHAR}, #{userRole.lastModifiedBy,jdbcType=VARCHAR}",
                        ")",
                    "</foreach>",
            "</script>"
    })
    void insertLegacyUserRoles(@Param("userRoles") List<UserRole> userRoles);

    @Delete({
            "<script>",
                "Delete from Network.Legacy_UserRole where userId =  #{userId} and role_id in ",
                    "(",
                        "<foreach item='userRole' collection='userRoles' open='' separator=', ' close=''>",
                            "#{userRole.role,jdbcType=INTEGER}",
                        "</foreach>",
                    ")",
            "</script>"

    })
    void deleteLegacyUserRoles(@Param("userRoles") List<UserRole> userRoles, @Param("userId") int userId);

    @Select("SELECT lur.userId userId , lur.inttraCompanyId, CAST(lur.role_id as CHAR) as `role`, lr.name , lr.description, " +
            " 'legacy' `type` from Network.Legacy_Role  lr INNER JOIN Network.Legacy_UserRole lur ON lr.role_id  = lur.role_id " +
            " where lur.userId = #{userId}")
    List<UserRole> getLegacyRoles(int userId);
}

