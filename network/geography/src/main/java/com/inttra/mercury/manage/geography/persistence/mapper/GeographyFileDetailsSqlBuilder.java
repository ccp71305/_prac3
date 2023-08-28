package com.inttra.mercury.manage.geography.persistence.mapper;

import org.apache.ibatis.jdbc.SQL;


public class GeographyFileDetailsSqlBuilder {

    public String buildGeographyFileDetailsSearchQuery(int batchSize, int offset) {
        return new SQL(){{
            SELECT("fileId, fileName, fileDisplayName, fileS3Path, importUser, importDate, status ")
            .FROM("Network.GeographyFileDetails ");

            if(batchSize > 0) {
                LIMIT(batchSize);
                OFFSET(offset);
            }

        }}.toString();
    }

    public String buildGeographyFileDetailsTotalCountQuery() {
        return new SQL(){{
            SELECT("COUNT(1) ").FROM("Network.GeographyFileDetails ");
        }}.toString();
    }
}
