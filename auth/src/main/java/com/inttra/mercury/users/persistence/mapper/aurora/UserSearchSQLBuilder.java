package com.inttra.mercury.users.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.users.model.UserSearchRequest;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

@Log
public class UserSearchSQLBuilder {

    public String buildUserSearchQuery(UserSearchRequest userSearchRequest) {
        return new SQL() {
            {
                SELECT("u.userId, LU.USER_ID as legacyUserId, u.login as loginName, " +
                        "u.networkParticipantId, npi.value as companyId, np.name as companyName, " +
                        "u.firstName, u.middleName, u.surName, " +
                        "u.emailAddress, u.secondaryEmailAddress, u.primaryPhone, u.mobilePhone, u.fax, " +
                        "u.createdDate as createdDateUtc, u.lastModifiedDate as lastModifiedDateUtc, u.createdBy, u.lastModifiedBy, " +
                        "u.lastLegalAgreementId, u.lastLegalAgreementDate, uos.ofacStatus as userOfacStatus, " +
                        "u.userStatus, u.lastLogin, u.loginFailure, u.firstFailure, u.userType ")
                        .FROM("`User` u")
                        .LEFT_OUTER_JOIN("Identifier npi on npi.networkParticipantId = u.networkParticipantId and npi.type = 'inttraCompanyId'")
                        .LEFT_OUTER_JOIN("UserCompany uc on u.userId = uc.userId and uc.preferred = 1")
                        .LEFT_OUTER_JOIN("UserOfacStatus uos on uos.userId = u.userId and uos.lastModifiedDate = (select MAX(lastModifiedDate) from UserOfacStatus where userId = u.userId) ")
                        .LEFT_OUTER_JOIN("LEGACY_USERS LU on LU.NEW_USER_ID = u.userId and LU.COMPANY_ID = npi.value ")
                        .LEFT_OUTER_JOIN("NetworkParticipant np on np.id = u.networkParticipantId ");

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

                if (!Strings.isNullOrEmpty(userSearchRequest.getStatus())) {
                    WHERE("u.userStatus = #{status}");
                }

                if (!Strings.isNullOrEmpty(userSearchRequest.getOfacStatus())) {
                    WHERE("uos.ofacStatus = #{ofacStatus}");
                }

                ORDER_BY("u.firstName");
                ORDER_BY("u.surName");
            }
        }.toString() + " LIMIT 100";

    }

}
