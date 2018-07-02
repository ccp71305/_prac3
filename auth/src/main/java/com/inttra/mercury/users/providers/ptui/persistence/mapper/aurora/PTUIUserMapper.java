package com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.persistence.mapper.aurora.UserSearchSQLBuilder;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

public interface PTUIUserMapper {

    @Select("SELECT LU.USER_ID as userId, LU.PW_STATUS_CODE as pwStatus, LU.LOGIN_NAME as loginName, " +
            "LU.USER_ACCOUNT_STATUS as userAccountStatus, LU.PASSWORD as password, LU.EXPIRATION_DATE as expirationDate, " +
            "LU.CREATION_DATE as creationDate, LU.LAST_ACCESS as lastAccess, LU.LOGIN_FAILURE as loginFailure, " +
            "LU.FIRST_FAILURE firstFailure, LU.LAST_LEGAL_AGREEMENT_ID as lastLegalAgreementId, LU.LAST_LEGAL_AGREEMENT_DATE as lastLegalAgreementDate, " +
            "LU.FIRST_NAME firstName, LU.SURNAME as surname, LU.MIDDLE_NAME as middleName, np.name as companyName, LU.EMAIL_ADDRESS as emailAddress, " +
            "LU.PRIMARY_PHONE as primaryPhone, LU.MOBILE_PHONE as mobilePhone, LU.FAX as fax, LU.`POSITION` as position, " +
            "LU.DEPARTMENT as department, LU.PREFERRED_LANGUAGE as preferredLanguage, LU.COMPANY_ID as inttraCompanyId, " +
            "npi.networkParticipantId as networkParticipantId FROM Network.LEGACY_USERS LU " +
            "LEFT OUTER JOIN Network.Identifier npi on npi.value = LU.COMPANY_ID and npi.type = 'inttraCompanyId' " +
            "LEFT OUTER JOIN Network.NetworkParticipant np on np.id = npi.networkParticipantId " +
            "where LU.LOGIN_NAME COLLATE utf8mb4_bin = #{loginName}")
    PTUIUserDetails getUserDetailsByLogin(String loginName);

    @Select("SELECT LU.USER_ID as userId, LU.PW_STATUS_CODE as pwStatus, LU.LOGIN_NAME as loginName, " +
            "LU.USER_ACCOUNT_STATUS as userAccountStatus, LU.PASSWORD as password, LU.EXPIRATION_DATE as expirationDate, " +
            "LU.CREATION_DATE as creationDate, LU.LAST_ACCESS as lastAccess, LU.LOGIN_FAILURE as loginFailure, " +
            "LU.FIRST_FAILURE firstFailure, LU.LAST_LEGAL_AGREEMENT_ID as lastLegalAgreementId, LU.LAST_LEGAL_AGREEMENT_DATE as lastLegalAgreementDate, " +
            "LU.FIRST_NAME firstName, LU.SURNAME as surname, LU.MIDDLE_NAME as middleName, np.name as companyName, LU.EMAIL_ADDRESS as emailAddress, " +
            "LU.PRIMARY_PHONE as primaryPhone, LU.MOBILE_PHONE as mobilePhone, LU.FAX as fax, LU.`POSITION` as position, " +
            "LU.DEPARTMENT as department, LU.PREFERRED_LANGUAGE as preferredLanguage, LU.COMPANY_ID as inttraCompanyId, " +
            "npi.networkParticipantId as networkParticipantId FROM Network.LEGACY_USERS LU " +
            "LEFT OUTER JOIN Network.Identifier npi on npi.value = LU.COMPANY_ID and npi.type = 'inttraCompanyId' " +
            "LEFT OUTER JOIN Network.NetworkParticipant np on np.id = npi.networkParticipantId " +
            "where LU.USER_ID = #{userId}")
    PTUIUserDetails getUserDetailsById(int userId);

    @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
            "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
            "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);

    @Insert("UPDATE Network.LEGACY_USERS SET LAST_LEGAL_AGREEMENT_ID = #{lastLegalAgreementId}, LAST_LEGAL_AGREEMENT_DATE = #{lastLegalAgreementDate} where USER_ID = #{userId} ")
    void updatePTUIUserLegalAgreement(PTUIUserDetails ptuiUserDetails);

    @Select("SELECT LU.USER_ID as userId from Network.LEGACY_USERS LU where LU.COMPANY_ID = #{inttraCompanyId}")
    List<Integer> listUsersOfCompany(String inttraCompanyId);

    @Update("Update Network.LEGACY_USERS set LAST_ACCESS = #{lastAccess} where LOGIN_NAME COLLATE utf8mb4_bin = #{loginName}")
    void updateLastLoginDate(PTUIUserDetails ptuiUserDetails);

    @Update("Update Network.LEGACY_USERS set LOGIN_FAILURE = LOGIN_FAILURE + 1 where LOGIN_NAME COLLATE utf8mb4_bin = #{loginName}")
    void incrementLoginFailCounter(String loginName);

    @Update("Update Network.LEGACY_USERS set LOGIN_FAILURE = 0 where LOGIN_NAME COLLATE utf8mb4_bin = #{loginName}")
    void resetLoginFailCounter(String loginName);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'ACT' where LOGIN_NAME COLLATE utf8mb4_bin = #{loginName}")
    void activateUser(String loginName);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'SUS' where LOGIN_NAME COLLATE utf8mb4_bin = #{loginName}")
    void suspendUser(String loginName);

    @Update("Update Network.LEGACY_USERS set USER_ACCOUNT_STATUS = 'LKD' where LOGIN_NAME COLLATE utf8mb4_bin = #{loginName} and LOGIN_FAILURE >= 10")
    void lockUser(String loginName);

    @Update("Update Network.LEGACY_USERS set PASSWORD = #{newPassword}, PW_STATUS_CODE = 'PERM' where LOGIN_NAME COLLATE utf8mb4_bin = #{loginName}")
    void setPassword(ChangePasswordRequest changePasswordRequest);

    @SelectProvider(type = PTUIUserSearchSQLBuilder.class, method = "buildUserSearchQuery")
    List<PTUIUserDetails> searchUsers(UserSearchRequest userSearchRequest);
}

