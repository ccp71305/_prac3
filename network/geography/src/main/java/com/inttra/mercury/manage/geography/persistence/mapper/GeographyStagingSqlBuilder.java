package com.inttra.mercury.manage.geography.persistence.mapper;

import com.google.common.base.Strings;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import javax.validation.constraints.NotNull;

public class GeographyStagingSqlBuilder {

    public String buildGeographyStagingSearchQuery(@NotNull @Param("type") GeographyType type,
                                                   @Param("fileName") String fileName,
                                                   @Param("importStatus") GeographyImportStatus importStatus,
                                                   int limit, int offset) {
        return new SQL(){{
            SELECT("id, geographyType, standardName, importStatus, importStatusReason, countryId, subdivisionId, " +
                    " locationId, geographyActionType, importFileLocation, fileName, createdDate, createdBy, lastModifiedDate, " +
                    " lastModifiedBy ").FROM("Network.GeographyStagingDetail ");
            WHERE("geographyType = #{type} ");

            if(!Strings.isNullOrEmpty(fileName)) {
                WHERE("fileName = #{fileName}");
            }

            if(importStatus != null) {
                WHERE("importStatus = #{importStatus}");
            } else {
                WHERE("importStatus = '" + GeographyImportStatus.PENDING_APPROVAL + "'");
            }

            if(limit > 0) {
                LIMIT(limit);
                OFFSET(offset);
            }

        }}.toString();
    }

    public String buildGeographyStagingTotalCountQuery(@NotNull @Param("type") GeographyType type,
                                                       @Param("fileName") String fileName,
                                                       @Param("importStatus") GeographyImportStatus importStatus) {
        return new SQL(){{
            SELECT("COUNT(1) ").FROM("Network.GeographyStagingDetail ");
            WHERE("geographyType = #{type} ");

            if(!Strings.isNullOrEmpty(fileName)) {
                WHERE("fileName = #{fileName}");
            } else {
                WHERE("importStatus = '" + GeographyImportStatus.PENDING_APPROVAL + "'");
            }

            if(importStatus != null) {
                WHERE("importStatus = #{importStatus}");
            }
        }}.toString();
    }

    public String buildInsertGeographyStagingDetailAttributeQuery(@Param("gsd") GeographyStagingDetail geographyStagingDetail) {
         return new SQL(){{


             INSERT_INTO("Network.GeographyStagingDetail");

             for (GeographyIdentifier identifier: geographyStagingDetail.getIdentifiers()) {
                 VALUES("stagingId, attribute_type, attribute_value", "#{id}, #{gsd.identifier.type}, #{gsd.identifier.value}");
             }

             for (FunctionCode fCode : geographyStagingDetail.getFunctionCodes()) {
                 VALUES("stagingId, attribute_type, attribute_value", "#{id}, 'FunctionCode', " + fCode.getCode());
             }

             for (String alternateName : geographyStagingDetail.getAlternateNames()) {
                 if(Strings.isNullOrEmpty(alternateName)) {
                     VALUES("stagingId, attribute_type, attribute_value", "#{id}, 'AlternateName', " + alternateName);
                 }
             }

         }}.toString();
    }
}
