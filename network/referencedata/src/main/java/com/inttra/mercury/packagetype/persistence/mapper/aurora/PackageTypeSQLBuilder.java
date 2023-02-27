package com.inttra.mercury.packagetype.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.packagetype.model.DGSPackageType;
import com.inttra.mercury.packagetype.model.PackageType;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

public class PackageTypeSQLBuilder {

    public String buildPackageTypeSearchQuery(PackageType packageType) {

        return new SQL(){{
            SELECT("`Id`, `standardName`, `shortName`, `description`, `edifactCode`, `x12Code`, `xmlCode`, `statusCode`, `lastModifiedDate`, `lastModifiedBy`" )
                    .FROM ("PackageType pt");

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

    public String buildDGSPackageTypeSearchQuery(DGSPackageType packageType) {

        StringBuilder queryBuilder =  new StringBuilder();
        queryBuilder.append("SELECT `Id`, `standardName`, `shortName`, `description`, `imoCode`, `edifactCode`,")
                .append("`x12Code`, `xmlCode`, `statusCode`, `lastModifiedDate`, `lastModifiedBy`, `type`" )
                .append (" from DGSPackageType dpt WHERE ");

            if (!Strings.isNullOrEmpty(packageType.getType())) {
                queryBuilder.append("dpt.type = #{type}");
            } else {
                queryBuilder.append("dpt.type = 'outer'");
            }

            if (!Strings.isNullOrEmpty(packageType.getImoCode())) {
                queryBuilder.append(" AND dpt.imoCode = #{imoCode}");
            }

            if (!Strings.isNullOrEmpty(packageType.getStandardName())) {
                queryBuilder.append(" AND dpt.standardName = #{standardName}");
            }

            if (!Strings.isNullOrEmpty(packageType.getShortName())) {
                queryBuilder.append(" AND dpt.shortName = #{shortName}");
            }

            if (!Strings.isNullOrEmpty(packageType.getDescription())) {
                queryBuilder.append(" AND dpt.description = #{description}");
            }

            if (!Strings.isNullOrEmpty(packageType.getEdifactCode())) {
                queryBuilder.append(" AND dpt.edifactCode = #{edifactCode}");
            }

            if (!Strings.isNullOrEmpty(packageType.getX12Code())) {
                queryBuilder.append(" AND dpt.x12Code = #{x12Code}");
            }

            if (!Strings.isNullOrEmpty(packageType.getXmlCode())) {
                queryBuilder.append(" AND dpt.xmlCode = #{xmlCode}");
            }

            if (packageType.getStatusCode() != null) {
                queryBuilder.append(" AND pt.statusCode = #{statusCode}");
            }

            if (!"inner".equals(packageType.getType()) && StringUtils.isBlank(packageType.getImoCode())) {
                queryBuilder.append(" UNION ");
                queryBuilder.append("SELECT `Id`, `standardName`, `shortName`, `description`, null as `imoCode`, `edifactCode`,")
                        .append("`x12Code`, `xmlCode`, `statusCode`, `lastModifiedDate`, `lastModifiedBy`, null as `type`" )
                        .append (" from PackageType pt ");
                boolean conditionsPresent = false;
                boolean whereClauseAbsent = false;

                if (!Strings.isNullOrEmpty(packageType.getStandardName())) {

                   queryBuilder.append(" WHERE ");
                   whereClauseAbsent = true;

                    queryBuilder.append(" pt.standardName = #{standardName}");
                    conditionsPresent = true;
                }

                if (!Strings.isNullOrEmpty(packageType.getShortName())) {
                    if (!whereClauseAbsent) {
                        queryBuilder.append(" WHERE ");
                        whereClauseAbsent = true;
                    }
                    if (conditionsPresent) {
                        queryBuilder.append(" AND ");
                    }
                    queryBuilder.append(" pt.shortName = #{shortName}");
                    conditionsPresent = true;
                }

                if (!Strings.isNullOrEmpty(packageType.getDescription())) {
                    if (!whereClauseAbsent) {
                        queryBuilder.append(" WHERE ");
                        whereClauseAbsent = true;
                    }
                    if (conditionsPresent) {
                        queryBuilder.append(" AND ");
                    }
                    queryBuilder.append(" pt.description = #{description}");
                    conditionsPresent = true;
                }

                if (!Strings.isNullOrEmpty(packageType.getEdifactCode())) {
                    if (!whereClauseAbsent) {
                        queryBuilder.append(" WHERE ");
                        whereClauseAbsent = true;
                    }
                    if (conditionsPresent) {
                        queryBuilder.append(" AND ");
                    }
                    queryBuilder.append(" pt.edifactCode = #{edifactCode}");
                    conditionsPresent = true;
                }

                if (!Strings.isNullOrEmpty(packageType.getX12Code())) {
                    if (!whereClauseAbsent) {
                        queryBuilder.append(" WHERE ");
                        whereClauseAbsent = true;
                    }
                    if (conditionsPresent) {
                        queryBuilder.append(" AND ");
                    }
                    queryBuilder.append(" pt.x12Code = #{x12Code}");
                    conditionsPresent = true;
                }

                if (!Strings.isNullOrEmpty(packageType.getXmlCode())) {
                    if (!whereClauseAbsent) {
                        queryBuilder.append(" WHERE ");
                        whereClauseAbsent = true;
                    }
                    if (conditionsPresent) {
                        queryBuilder.append(" AND ");
                    }
                    queryBuilder.append(" pt.xmlCode = #{xmlCode}");
                    conditionsPresent = true;
                }

                if (packageType.getStatusCode() != null) {
                    if (!whereClauseAbsent) {
                        queryBuilder.append(" WHERE ");
                    }
                    if (conditionsPresent) {
                        queryBuilder.append(" AND ");
                    }
                    queryBuilder.append(" pt.statusCode = #{statusCode}");
                }

                if (!whereClauseAbsent) {
                    queryBuilder.append(" WHERE ");
                }

                if (conditionsPresent) {
                    queryBuilder.append(" AND ");
                }

                queryBuilder.append(" (pt.edifactCode not in (SELECT imoCode from DGSPackageType where imoCode is not" +
                        " null) or pt.edifactCode is null)");
            }

        return queryBuilder.toString();
    }
}