package com.inttra.mercury.user.persistence.mercury;

public class UserConstant {

    public static final String INTTRA_IDPPROVIDER = "INTTRA";

    public static final String SELECT_USER = "SELECT u.userId, LU.USER_ID as legacyUserId, u.login as loginName, u.password, " +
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


    public final static String SELECT_LEGACY_USER = "SELECT LU.USER_ID as userId, LU.NEW_USER_ID as newUserId, LU.MIGRATED as migrated, LU.PW_STATUS_CODE as pwStatus, LU.LOGIN_NAME as loginName, " +
            "LU.USER_ACCOUNT_STATUS as userAccountStatus, LU.PASSWORD as password, LU.EXPIRATION_DATE as expirationDate, " +
            "LU.CREATION_DATE as creationDate, LU.LAST_ACCESS as lastAccess, LU.LOGIN_FAILURE as loginFailure, " +
            "LU.FIRST_FAILURE firstFailure, LU.LAST_LEGAL_AGREEMENT_ID as lastLegalAgreementId, LU.LAST_LEGAL_AGREEMENT_DATE as lastLegalAgreementDate, " +
            "LU.FIRST_NAME firstName, LU.SURNAME as surname, LU.MIDDLE_NAME as middleName, np.name as companyName, LU.EMAIL_ADDRESS as emailAddress, " +
            "LU.PRIMARY_PHONE as primaryPhone, LU.MOBILE_PHONE as mobilePhone, LU.FAX as fax, LU.`POSITION` as position, " +
            "LU.DEPARTMENT as department, LU.PREFERRED_LANGUAGE as preferredLanguage, LU.COMPANY_ID as inttraCompanyId, " +
            "np.Id as networkParticipantId, LU.ADMIN as admin, LU.FORCE_MIGRATION as forceMigration, LU.PREFERRED_LANGUAGE as preferredLanguage " +
            "FROM Network.LEGACY_USERS LU " +
            "JOIN Network.NetworkParticipant np on np.inttraCompanyId = LU.COMPANY_ID and np.status = 'Active' ";
    
    public final static String SELECT_COMPANY_ADMINS = "SELECT " +
            "u.userId, " +
            "LU.USER_ID AS legacyUserId, " +
            "u.login AS loginName, " +
            "u.password, " +
            "np.id AS networkParticipantId, " +
            "np.inttraCompanyId AS companyId, " +
            "np.name AS companyName, " +
            "u.firstName, " +
            "u.middleName, " +
            "u.surName, " +
            "u.emailAddress, " +
            "u.secondaryEmailAddress, " +
            "u.primaryPhone, " +
            "u.mobilePhone, " +
            "u.fax, " +
            "u.createdDate AS createdDateUtc, " +
            "u.lastModifiedDate AS lastModifiedDateUtc, " +
            "u.createdBy, " +
            "u.lastModifiedBy, " +
            "u.lastLegalAgreementId, " +
            "u.lastLegalAgreementDate, " +
            "uos.ofacStatus AS userOfacStatus, " +
            "u.userStatus, " +
            "u.lastLogin, " +
            "u.loginFailure, " +
            "u.firstFailure, " +
            "u.userType, " +
            "u.preferredLanguage, " +
            "u.idpProvider, " +
            "np.globalId AS globalId " +
            "FROM Network.`User` u " +
            "JOIN Network.UserCompany uc ON u.userId = uc.userId AND uc.preferred = 1 " +
            "JOIN NetworkParticipant np ON np.inttraCompanyId = uc.inttraCompanyId AND np.status = 'Active' " +
            "LEFT OUTER JOIN Network.UserOfacStatus uos ON uos.userId = u.userId AND uos.lastModifiedDate = ( " +
            "SELECT MAX(lastModifiedDate) FROM Network.UserOfacStatus WHERE userId = uos.userId) " +
            "LEFT OUTER JOIN LEGACY_USERS LU ON LU.NEW_USER_ID = u.userId AND LU.COMPANY_ID = np.inttraCompanyId " +
            "INNER JOIN UserRole ur ON u.userId = ur.userId AND ur.`role` = 'COMPANY_USER_ADMIN' " +
            "WHERE np.id = #{networkParticipantId} " +
            "UNION ALL " +
            "SELECT " +
            "LU.NEW_USER_ID userId, " +
            "LU.USER_ID AS legacyUserId, " +
            "LU.LOGIN_NAME AS loginName, " +
            "LU.password, " +
            "np.Id AS networkParticipantId, " +
            "np.inttraCompanyId companyId, " +
            "np.name AS companyName, " +
            "LU.FIRST_NAME AS firstName, " +
            "LU.MIDDLE_NAME AS middleName, " +
            "LU.SURNAME AS surname, " +
            "LU.EMAIL_ADDRESS AS emailAddress, " +
            "NULL AS secondaryEmailAddress, " +
            "LU.PRIMARY_PHONE AS primaryPhone, " +
            "LU.MOBILE_PHONE AS mobilePhone, " +
            "LU.FAX AS fax, " +
            "LU.CREATION_DATE AS creationDate, " +
            "LU.CREATION_DATE AS lastModifiedDateUtc, " +
            "LU.LAST_MODIFIED_BY createdBy, " +
            "LU.LAST_MODIFIED_BY lastModifiedBy, " +
            "LU.LAST_LEGAL_AGREEMENT_ID AS lastLegalAgreementId, " +
            "LU.LAST_LEGAL_AGREEMENT_DATE AS lastLegalAgreementDate, " +
            "uos.ofacStatus AS userOfacStatus, " +
            "LU.USER_ACCOUNT_STATUS AS userAccountStatus, " +
            "LU.LAST_ACCESS AS lastLogin, " +
            "LU.LOGIN_FAILURE AS loginFailure, " +
            "LU.FIRST_FAILURE firstFailure, " +
            "'Legacy' AS userType, " +
            "LU.PREFERRED_LANGUAGE AS preferredLanguage, " +
            "'INTTRA' AS idpProvider, " +
            "np.globalId AS globalId " +
            "FROM " +
            "Network.LEGACY_USERS LU " +
            "INNER JOIN Network.NetworkParticipant np ON np.inttraCompanyId = LU.COMPANY_ID AND np.status = 'Active' " +
            "LEFT OUTER JOIN Network.UserOfacStatus uos ON uos.userId = LU.USER_ID AND uos.lastModifiedDate = ( " +
            "SELECT MAX(lastModifiedDate) FROM Network.UserOfacStatus WHERE userId = LU.USER_ID) " +
            "INNER JOIN Network.Legacy_UserRole lur ON LU.USER_ID = lur.userId " +
            "INNER JOIN Network.Legacy_Role lr ON lur.role_id = lr.role_id AND lr.name = 'Customer Security Administrator' " +
            "WHERE LU.USER_ACCOUNT_STATUS = 'ACT' AND LU.MIGRATED = 0 " +
            "AND np.id = #{networkParticipantId} ";
}
