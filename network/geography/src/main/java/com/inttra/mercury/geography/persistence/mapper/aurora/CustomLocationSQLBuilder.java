package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CustomLocationIdentifier;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

@Log
public class CustomLocationSQLBuilder {

    public String buildCustomLocationSearchQuery(CustomLocationIdentifier customLocationIdentifier) {
        return new SQL(){{
            SELECT ("Id, unloCode, countryReferenceId, subdivisionReferenceId, standardName, " +
                    "statusCode, createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM ("CustomLocationIdentifier s");

            if (customLocationIdentifier.getId() != 0) {
                WHERE("s.Id = #{id}");
            }
            if (customLocationIdentifier.getUnloCode() != null) {
                WHERE("s.unloCode = #{unloCode}");
            }

        }}.toString();
    }

}
