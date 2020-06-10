package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocation;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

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

    public String buildPartnerCustomLocationSearchQuery(@Param("inttraCompanyIds") String inttraCompanyIds, @Param("unlocCode") String unlocCode) {
        return new SQL() {{
            SELECT("cl.`Id` as Id, cl.`unlocCode` as unlocCode, cl.`countryReferenceId` as countryReferenceId," +
                    " cl.`subdivisionReferenceId` as subdivisionReferenceId, cl.`standardName` as standardName, " +
                    "cl.`statusCode` as statusCode, cl.`createdDate` as createdDate, cl.`createdBy` as createdBy, " +
                    "cl.`lastModifiedDate` as lastModifiedDate, cl.`lastModifiedBy` as lastModifiedBy")
                    .FROM("CustomLocation cl", "PartnerCustomLocation pcl");
                WHERE("cl.statusCode='Active' AND pcl.customLocationId=cl.Id AND cl.unlocCode =#{unlocCode} AND pcl.inttraCompanyId IN ("+inttraCompanyIds+")");

        }}.toString();
    }

}
