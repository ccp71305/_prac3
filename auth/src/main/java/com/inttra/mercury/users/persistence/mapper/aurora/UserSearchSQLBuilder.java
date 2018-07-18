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
                SELECT("u.userId, u.login as loginName, u.networkParticipantId, npi.value as companyId, " +
                        "u.firstName, u.surName, u.companyName, u.emailAddress, u.primaryPhone, u.lastModifiedDate, " +
                        "u.lastModifiedBy, u.lastLegalAgreementId, u.lastLegalAgreementDate, uos.ofacStatus as userOfacStatus ")
                        .FROM("`User` u")
                        .LEFT_OUTER_JOIN("Identifier npi on npi.networkParticipantId = u.networkParticipantId and npi.type = 'inttraCompanyId'")
                        .LEFT_OUTER_JOIN("UserCompany uc on u.userId = uc.userId")
                        .LEFT_OUTER_JOIN("UserOfacStatus uos on uos.userId = uc.userId and uos.lastModifiedDate = (select MAX(lastModifiedDate) from UserOfacStatus where userId = uos.userId) ");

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

                ORDER_BY("u.firstName");
                ORDER_BY("u.surName");
            }
        }.toString() + " LIMIT 100";

    }

}
