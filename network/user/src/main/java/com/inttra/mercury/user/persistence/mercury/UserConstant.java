package com.inttra.mercury.user.persistence.mercury;

public class UserConstant {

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
}
