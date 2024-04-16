package com.inttra.mercury.users.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.users.model.UserSearchRequest;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

import java.util.stream.Collectors;

@Log
public class UserSearchSQLBuilder {

    public static final String SELECT_USER = "SELECT u.userId, LU.USER_ID as legacyUserId, u.login as loginName, u.password, " +
            "u.networkParticipantId, np.inttraCompanyId as companyId, np.name as companyName, " +
            "u.firstName, u.middleName, u.surName, " +
            "u.emailAddress, u.secondaryEmailAddress, u.primaryPhone, u.mobilePhone, u.fax, " +
            "u.createdDate as createdDateUtc, u.lastModifiedDate as lastModifiedDateUtc, u.createdBy, u.lastModifiedBy, " +
            "u.lastLegalAgreementId, u.lastLegalAgreementDate, uos.ofacStatus as userOfacStatus, " +
            "u.userStatus, u.lastLogin, u.loginFailure, u.firstFailure, u.userType, u.preferredLanguage, u.idpProvider, np.globalId as globalId " +
            "FROM `User` u " +
            "JOIN UserCompany uc on u.userId = uc.userId and uc.preferred = 1 " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId and np.status = 'Active' " +
            "LEFT OUTER JOIN UserOfacStatus uos on uos.userId = u.userId and uos.lastModifiedDate = (select MAX(lastModifiedDate) from UserOfacStatus where userId = uos.userId) " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = u.userId and LU.COMPANY_ID = np.inttraCompanyId ";

    public String buildUserSearchQuery(UserSearchRequest userSearchRequest) {
        return new SQL() {
            {
                if (!userSearchRequest.isChildIncluded) {
                    SELECT("u.userId, LU.USER_ID as legacyUserId, u.login as loginName, " +
                            "u.networkParticipantId, np.inttraCompanyId as companyId, np.name as companyName, " +
                            "u.firstName, u.middleName, u.surName, " +
                            "u.emailAddress, u.secondaryEmailAddress, u.primaryPhone, u.mobilePhone, u.fax, " +
                            "u.createdDate as createdDateUtc, u.lastModifiedDate as lastModifiedDateUtc, u.createdBy, u.lastModifiedBy, " +
                            "u.lastLegalAgreementId, u.lastLegalAgreementDate, uos.ofacStatus as userOfacStatus, " +
                            "u.userStatus, u.lastLogin, u.loginFailure, u.firstFailure, u.userType, u.preferredLanguage, u.idpProvider, np.globalId as globalId ")
                            .FROM("`User` u")
                            .JOIN("UserCompany uc on u.userId = uc.userId and uc.preferred = 1")
                            .JOIN("NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId and np.status = 'Active' ")
                            .LEFT_OUTER_JOIN("UserOfacStatus uos on uos.userId = u.userId and uos.lastModifiedDate = (select MAX(lastModifiedDate) from UserOfacStatus where userId = u.userId) ")
                            .LEFT_OUTER_JOIN("LEGACY_USERS LU on LU.NEW_USER_ID = u.userId and LU.COMPANY_ID = np.inttraCompanyId ");
                } else {
                    SELECT("u.userId, LU.USER_ID as legacyUserId, u.login as loginName, " +
                            "u.networkParticipantId, np.inttraCompanyId as companyId, np.name as companyName, " +
                            "u.firstName, u.middleName, u.surName, " +
                            "u.emailAddress, u.secondaryEmailAddress, u.primaryPhone, u.mobilePhone, u.fax, " +
                            "u.createdDate as createdDateUtc, u.lastModifiedDate as lastModifiedDateUtc, u.createdBy, u.lastModifiedBy, " +
                            "u.lastLegalAgreementId, u.lastLegalAgreementDate, uos.ofacStatus as userOfacStatus, " +
                            "u.userStatus, u.lastLogin, u.loginFailure, u.firstFailure, u.userType, u.preferredLanguage, u.idpProvider, np.globalId as globalId ")
                            .FROM("`User` u")
                            .JOIN("UserCompany uc on u.userId = uc.userId and uc.preferred = 1")
                            .JOIN("NetworkParticipant np on np.inttraCompanyId IN (uc.inttraCompanyId " +
                                    userSearchRequest.getChildrenCompanyIds().stream()
                                            .map(String::valueOf)
                                            .distinct()
                                            .collect(Collectors.joining(",")) +
                                    ") and np.status = 'Active' ")
                            .LEFT_OUTER_JOIN("UserOfacStatus uos on uos.userId = u.userId and uos.lastModifiedDate = (select MAX(lastModifiedDate) from UserOfacStatus where userId = u.userId) ")
                            .LEFT_OUTER_JOIN("LEGACY_USERS LU on LU.NEW_USER_ID = u.userId and LU.COMPANY_ID = np.inttraCompanyId ");

                }
                if (userSearchRequest.getUserId() != null && (!userSearchRequest.getUserId().equals(0))) {
                    WHERE("u.userId = #{userId}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getLoginName())) {
                    WHERE("u.login like #{loginName}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getFirstName())) {
                    WHERE("u.firstName like #{firstName}");
                }

/*                if (!Strings.isNullOrEmpty(middleName)) {
                    WHERE("u.middleName like #{middleName}");
                }*/

                if (!Strings.isNullOrEmpty(userSearchRequest.getSurName())) {
                    WHERE("u.surName like #{surName}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getEmailAddress())) {
                    WHERE("u.surName like #{emailAddress}");
                }

                if (userSearchRequest.getCompanyId() != null && (!userSearchRequest.getCompanyId().equals(0))) {
                    WHERE("uc.inttraCompanyId like #{companyId}");
                }

                if (userSearchRequest.getGlobalId() != null && (!userSearchRequest.getGlobalId().equals(0))) {
                    WHERE("np.globalId = #{globalId}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getStatus())) {
                    WHERE("u.userStatus = #{status}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getOfacStatus())) {
                    WHERE("uos.ofacStatus = #{ofacStatus}");
                }

                ORDER_BY("u.firstName");
                ORDER_BY("u.surName");

                if(userSearchRequest.getLegacyUser() != null && !userSearchRequest.getLegacyUser() && userSearchRequest.getOffset() != null){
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
