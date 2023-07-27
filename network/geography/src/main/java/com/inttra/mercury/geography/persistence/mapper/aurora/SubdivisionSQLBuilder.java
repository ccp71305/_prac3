package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

/**
 *
 */
@Log
public class SubdivisionSQLBuilder {

    public String buildSubdivisionSearchQuery(Subdivision subdivision) {

        return new SQL(){{
            SELECT ("s.Id, s.countryReferenceId, s.standardName, s.latitude, s.longitude, s.statusCode, s.statusDate, s.statusBy," +
                    "s.createdDate, s.createdBy, s.lastModifiedDate, s.lastModifiedBy")
                    .FROM ("Subdivision s")
                    .LEFT_OUTER_JOIN("Country c on  c.Id = s.countryReferenceId")
                    .LEFT_OUTER_JOIN("EmbargoedCountry ec ON c.Id = ec.countryId")
                    .WHERE("ec.Id is NULL");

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
                WHERE("s.statusCode = #{status}");
            }
            if (subdivision.getIdentifiers() != null && subdivision.getIdentifiers().size() > 0) {
                for (GeographyIdentifier<SubdivisionIdentifierType> identifier : subdivision.getIdentifiers()) {
                    WHERE("exists (select 1 from SubdivisionIdentifier si where type='"
                          + identifier.getType() + "' and value='" + identifier.getValue()
                          + "' and si.subdivisionReferenceId = s.id)");
                }
            }

            if (subdivision.getAka() != null && subdivision.getAka().size() > 0) {
                for (Aka aka : subdivision.getAka()) {
                    WHERE("exists (select 1 from SubdivisionAKA ca where alternativeName='"
                          + aka.getValue() + "' and ca.subdivisionReferenceId = s.id)");
                }
            }

        }}.toString();
    }

}
