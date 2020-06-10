package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

@Log
public class CustomLocationSQLBuilder {

    public String buildCustomLocationSearchQuery(CustomLocation customLocation) {
        return new SQL() {{
            SELECT("Id, unlocCode, countryReferenceId, subdivisionReferenceId, standardName, " +
                    "statusCode, createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM("CustomLocation s");

            if (customLocation.getId() != 0) {
                WHERE("s.Id = #{id}");
            }
            if (customLocation.getUnlocCode() != null) {
                WHERE("s.unloCode = #{unloCode}");
            }

        }}.toString();
    }

    public String buildPartnerCustomLocationSearchQuery(String partnerCompanyId, String unlocCode) {
        return new SQL() {{
            SELECT("cl.`Id` as Id, cl.`unlocCode` as unlocCode, cl.`countryReferenceId` as countryReferenceId," +
                    " cl.`subdivisionReferenceId` as subdivisionReferenceId, cl.`standardName` as standardName, " +
                    "cl.`statusCode` as statusCode, cl.`createdDate` as createdDate, cl.`createdBy` as createdBy, " +
                    "cl.`lastModifiedDate` as lastModifiedDate, cl.`lastModifiedBy` as lastModifiedBy")
                    .FROM("CustomLocation cl", "PartnerCustomLocation pcl");

            if (!StringUtils.isBlank(partnerCompanyId)) {
                WHERE("cl.statusCode='Active' AND pcl.customLocationId=cl.Id AND pcl.inttraCompanyId=#{partnerCompanyId}");
            } else if (!StringUtils.isBlank(partnerCompanyId) && !StringUtils.isBlank(unlocCode)) {
                WHERE("cl.statusCode='Active' AND pcl.customLocationId=cl.Id AND pcl.inttraCompanyId=#{partnerCompanyId} AND cl.unlocCode =#{unlocCode}");
            }

        }}.toString();
    }

}
