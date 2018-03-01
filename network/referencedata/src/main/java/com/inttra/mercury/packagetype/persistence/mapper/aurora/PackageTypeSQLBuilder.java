package com.inttra.mercury.packagetype.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.packagetype.model.PackageType;
import org.apache.ibatis.jdbc.SQL;

public class PackageTypeSQLBuilder {

    public String buildPackageTypeSearchQuery(PackageType packageType) {

        return new SQL(){{
            SELECT("`Id`, `standardName`, `shortName`, `description`, `edifactCode`, `x12Code`, `xmlCode`, `statusCode`, `lastModifiedDate`, `lastModifiedBy`" )
                    .FROM ("Network.PackageType pt");

            if (!Strings.isNullOrEmpty(packageType.getStandardName())) {
                WHERE("pt.standardName = #{standardName}");
            }

            if (!Strings.isNullOrEmpty(packageType.getShortName())) {
                WHERE("pt.shortName = #{shortName}");
            }

            if (!Strings.isNullOrEmpty(packageType.getDescription())) {
                WHERE("pt.description = #{description}");
            }

            if (!Strings.isNullOrEmpty(packageType.getEdifactCode())) {
                WHERE("pt.edifactCode = #{edifactCode}");
            }

            if (!Strings.isNullOrEmpty(packageType.getX12Code())) {
                WHERE("pt.x12Code = #{x12Code}");
            }

            if (!Strings.isNullOrEmpty(packageType.getXmlCode())) {
                WHERE("pt.xmlCode = #{xmlCode}");
            }

            if (packageType.getStatusCode() != null) {
                WHERE("pt.statusCode = #{statusCode}");
            }

        }}.toString();
    }
}