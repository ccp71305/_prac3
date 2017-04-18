package com.inttra.mercury.subdivision.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.country.model.CountryIdentifierType;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.subdivision.model.Subdivision;
import com.inttra.mercury.subdivision.model.SubdivisionIdentifierType;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

/**
 *
 */
@Log
public class SubdivisionSQLBuilder {

    public String buildSubdivisionSearchQuery(Subdivision subdivision) {

        return new SQL(){{
            SELECT ("Id, countryReferenceId, standardName, latitude, longitude, statusCode, statusDate, statusBy, " +
                  "createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM ("Network.Subdivision s");

            if (subdivision.getId() != 0) {
                WHERE("s.Id = #{id}");
            }
            if (subdivision.getCountryReference() != 0) {
                WHERE("s.countryReferenceId = #{countryReference}");
            }
            if (!Strings.isNullOrEmpty(subdivision.getStandardName())) {
                WHERE("s.standardName = #{standardName}");
            }
            if (!Strings.isNullOrEmpty(subdivision.getLatitude())) {
                WHERE("s.latitude = #{latitude}");
            }
            if (!Strings.isNullOrEmpty(subdivision.getLongitude())) {
                WHERE("s.longitude = #{longitude}");
            }
            if (!Strings.isNullOrEmpty(subdivision.getStatus())) {
                WHERE("s.status = #{status}");
            }
            if (subdivision.getIdentifiers() != null) {
                for (Identifier<SubdivisionIdentifierType> identifier : subdivision.getIdentifiers()) {
                    WHERE("exists (select 1 from SubdivisionIdentifier si where type='"
                          + identifier.getType() + "' and value='" + identifier.getValue()
                          + "' and ca.subdivisionReferenceId = s.id)");
                }
            }

            if (subdivision.getAka() != null) {
                for (Aka aka : subdivision.getAka()) {
                    WHERE("exists (select 1 from SubdivisionAka ca where alternativeName='"
                          + aka.getValue() + "' and ca.subdivisionReferenceId = s.id)");
                }
            }

        }}.toString();
    }

}
