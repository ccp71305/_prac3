package com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.users.model.UserSearchRequest;
import org.apache.ibatis.jdbc.SQL;

import java.util.stream.Collectors;

public class PTUIUserSearchSQLBuilder {

    public final static String SELECT_LEGACY_USER = "SELECT LU.USER_ID as userId, LU.NEW_USER_ID as newUserId, LU.MIGRATED as migrated, LU.PW_STATUS_CODE as pwStatus, LU.LOGIN_NAME as loginName, " +
            "LU.USER_ACCOUNT_STATUS as userAccountStatus, LU.PASSWORD as password, LU.EXPIRATION_DATE as expirationDate, " +
            "LU.CREATION_DATE as creationDate, LU.LAST_ACCESS as lastAccess, LU.LOGIN_FAILURE as loginFailure, " +
            "LU.FIRST_FAILURE firstFailure, LU.LAST_LEGAL_AGREEMENT_ID as lastLegalAgreementId, LU.LAST_LEGAL_AGREEMENT_DATE as lastLegalAgreementDate, " +
            "LU.FIRST_NAME firstName, LU.SURNAME as surname, LU.MIDDLE_NAME as middleName, np.name as companyName, LU.EMAIL_ADDRESS as emailAddress, " +
            "LU.PRIMARY_PHONE as primaryPhone, LU.MOBILE_PHONE as mobilePhone, LU.FAX as fax, LU.`POSITION` as position, " +
            "LU.DEPARTMENT as department, LU.PREFERRED_LANGUAGE as preferredLanguage, LU.COMPANY_ID as inttraCompanyId, " +
            "np.Id as networkParticipantId, np.globalId as globalId, LU.ADMIN as admin, LU.FORCE_MIGRATION as forceMigration, LU.PREFERRED_LANGUAGE as preferredLanguage " +
            "FROM Network.LEGACY_USERS LU " +
            "JOIN Network.NetworkParticipant np on np.inttraCompanyId = LU.COMPANY_ID and np.status = 'Active' ";

    public String buildUserSearchQuery(UserSearchRequest userSearchRequest) {
        return new SQL() {
            { SELECT("LU.USER_ID as userId, LU.NEW_USER_ID, LU.MIGRATED, LU.PW_STATUS_CODE as pwStatus, LU.LOGIN_NAME as loginName, " +
                "LU.USER_ACCOUNT_STATUS as userAccountStatus, LU.PASSWORD as password, LU.EXPIRATION_DATE as expirationDate, " +
                        "LU.CREATION_DATE as creationDate, LU.LAST_ACCESS as lastAccess, LU.LOGIN_FAILURE as loginFailure, " +
                        "LU.FIRST_FAILURE firstFailure, LU.LAST_LEGAL_AGREEMENT_ID as lastLegalAgreementId, LU.LAST_LEGAL_AGREEMENT_DATE as lastLegalAgreementDate, " +
                        "LU.FIRST_NAME as firstName, LU.SURNAME as surname, LU.MIDDLE_NAME as middleName, np.name as companyName, LU.EMAIL_ADDRESS as emailAddress, " +
                        "LU.PRIMARY_PHONE as primaryPhone, LU.MOBILE_PHONE as mobilePhone, LU.FAX as fax, LU.`POSITION` as position, " +
                        "LU.DEPARTMENT as department, LU.PREFERRED_LANGUAGE as preferredLanguage, LU.COMPANY_ID as inttraCompanyId, " +
                        "np.Id as networkParticipantId, np.globalId as globalId, uos.ofacStatus as userOfacStatus, LU.ADMIN as admin, LU.FORCE_MIGRATION as forceMigration, LU.PREFERRED_LANGUAGE as preferredLanguage ")
                    .FROM ("Network.LEGACY_USERS LU ")
                    .JOIN("Network.NetworkParticipant np on np.inttraCompanyId = LU.COMPANY_ID and np.status = 'Active' ")
                    .LEFT_OUTER_JOIN("UserOfacStatus uos on uos.userId = LU.USER_ID and uos.lastModifiedDate = (select MAX(lastModifiedDate) from UserOfacStatus where userId = LU.USER_ID) ");

                if (!Strings.isNullOrEmpty(userSearchRequest.getLoginName())) {
                    WHERE("LU.LOGIN_NAME like #{loginName}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getFirstName())) {
                    WHERE("LU.FIRST_NAME like #{firstName}");
                }

/*                if (!Strings.isNullOrEmpty(middleName)) {
                    WHERE("u.middleName like #{middleName}");
                }*/

                if (!Strings.isNullOrEmpty(userSearchRequest.getSurName())) {
                    WHERE("LU.SURNAME like #{surName}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getEmailAddress())) {
                    WHERE("LU.EMAIL_ADDRESS like #{emailAddress}");
                }

                if (userSearchRequest.getCompanyId() != null && (!userSearchRequest.getCompanyId().equals(0))) {
                    WHERE("LU.COMPANY_ID IN ( " +
                            userSearchRequest.getInttraCompanyIdList().stream()
                                    .map(String::valueOf)
                                    .filter(Objects::nonNull)
                                    .distinct()
                                    .collect(Collectors.joining(",")) +
                            ")");
                }

                if (userSearchRequest.getGlobalId() != null && (!userSearchRequest.getGlobalId().equals(0))) {
                    WHERE("np.globalId = #{globalId}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getStatus())) {
                    WHERE("LU.USER_ACCOUNT_STATUS = #{status}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getOfacStatus())) {
                    WHERE("uos.ofacStatus = #{ofacStatus}");
                }

                WHERE("LU.MIGRATED = 0");
                ORDER_BY("LU.FIRST_NAME");
                ORDER_BY("LU.SURNAME");

                if(userSearchRequest.getLegacyUser() != null && userSearchRequest.getLegacyUser() && userSearchRequest.getOffset() != null){
                    LIMIT(400);
                    OFFSET(userSearchRequest.getOffset());
                }else{
                    LIMIT(200);
                }

                if(userSearchRequest.getOffset() != null) {
                    OFFSET(userSearchRequest.getOffset());
                }
            }
        }.toString();

    }
}
