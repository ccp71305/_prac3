package com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.persistence.mapper.aurora.UserSearchSQLBuilder;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;

public interface PTUIUserMapper {

    String SELECT_LEGACY_USER = "SELECT LU.USER_ID as userId, LU.NEW_USER_ID as newUserId, LU.MIGRATED as migrated, LU.PW_STATUS_CODE as pwStatus, LU.LOGIN_NAME as loginName, " +
            "LU.USER_ACCOUNT_STATUS as userAccountStatus, LU.PASSWORD as password, LU.EXPIRATION_DATE as expirationDate, " +
            "LU.CREATION_DATE as creationDate, LU.LAST_ACCESS as lastAccess, LU.LOGIN_FAILURE as loginFailure, " +
            "LU.FIRST_FAILURE firstFailure, LU.LAST_LEGAL_AGREEMENT_ID as lastLegalAgreementId, LU.LAST_LEGAL_AGREEMENT_DATE as lastLegalAgreementDate, " +
            "LU.FIRST_NAME firstName, LU.SURNAME as surname, LU.MIDDLE_NAME as middleName, np.name as companyName, LU.EMAIL_ADDRESS as emailAddress, " +
            "LU.PRIMARY_PHONE as primaryPhone, LU.MOBILE_PHONE as mobilePhone, LU.FAX as fax, LU.`POSITION` as position, " +
            "LU.DEPARTMENT as department, LU.PREFERRED_LANGUAGE as preferredLanguage, LU.COMPANY_ID as inttraCompanyId, " +
            "np.Id as networkParticipantId, LU.ADMIN as admin, LU.FORCE_MIGRATION as forceMigration, LU.PREFERRED_LANGUAGE as preferredLanguage " +
            "FROM Network.LEGACY_USERS LU " +
            "JOIN Network.NetworkParticipant np on np.inttraCompanyId = LU.COMPANY_ID and np.status = 'Active' ";

    @Select(SELECT_LEGACY_USER + "where LU.LOGIN_NAME = #{loginName} and LU.MIGRATED = 0 and LU.USER_ACCOUNT_STATUS <> 'DEL' ")
    List<PTUIUserDetails> getUserDetailsByLogin(String loginName);

    @Select("SELECT LU.USER_ID as userId, LU.MIGRATED as migrated, LU.LOGIN_NAME as loginName, np.Id as networkParticipantId, " +
            "LU.FIRST_NAME firstName, LU.SURNAME as surname, LU.PRIMARY_PHONE as primaryPhone, LU.EMAIL_ADDRESS as emailAddress, " +
            "LU.USER_ACCOUNT_STATUS as userAccountStatus, LU.PASSWORD as password, LU.LOGIN_FAILURE as loginFailure, " +
            "LU.COMPANY_ID as inttraCompanyId, LU.ADMIN as admin, LU.FORCE_MIGRATION as forceMigration, LU.PREFERRED_LANGUAGE as preferredLanguage " +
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

    @Insert("UPDATE Network.LEGACY_USERS SET LAST_LEGAL_AGREEMENT_ID = #{lastLegalAgreementId}, LAST_LEGAL_AGREEMENT_DATE = #{lastLegalAgreementDate} where USER_ID = #{userId} ")
    void updatePTUIUserLegalAgreement(PTUIUserDetails ptuiUserDetails);

    @Select("SELECT LU.USER_ID as userId from Network.LEGACY_USERS LU where LU.COMPANY_ID = #{inttraCompanyId}")
    List<Integer> listUsersOfCompany(String inttraCompanyId);

    @Update("Update Network.LEGACY_USERS set LAST_ACCESS = #{lastAccess} where USER_ID = #{userId}")
    void updateLastLoginDate(PTUIUserDetails ptuiUserDetails);

    @Update("Update Network.LEGACY_USERS set LOGIN_FAILURE = LOGIN_FAILURE + 1 where USER_ID = #{userId}")
    void incrementLoginFailCounter(Integer userId);

    @Update("Update Network.LEGACY_USERS set LOGIN_FAILURE = 0 where USER_ID = #{userId}")
    void resetLoginFailCounter(Integer userId);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'ACT', LOGIN_FAILURE = 0 where LOGIN_NAME = #{loginName}")
    void activateUser(String loginName);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'SUS' where LOGIN_NAME = #{loginName}")
    void suspendUser(String loginName);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'LKD' where USER_ID = #{userId} and LOGIN_FAILURE >= 10")
    void lockUser(Integer userId);

    @Update("Update Network.LEGACY_USERS set PASSWORD = #{newPassword}, PW_STATUS_CODE = 'PERM', LOGIN_FAILURE = 0, USER_ACCOUNT_STATUS = 'ACT' where LOGIN_NAME = #{loginName}")
    void setPassword(ChangePasswordRequest changePasswordRequest);

    @SelectProvider(type = PTUIUserSearchSQLBuilder.class, method = "buildUserSearchQuery")
    List<PTUIUserDetails> searchUsers(UserSearchRequest userSearchRequest);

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
}

