package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

/**
 *
 */
@Log
public class LocationSQLBuilder {

    public String buildLocationSearchQuery(Location location) {

        return new SQL(){{
            SELECT ("SELECT s.Id, s.countryReferenceId, s.subdivisionReferenceId, s.standardName, s.latitude, s.longitude, s.statusCode, s.statusDate, s.statusBy, " +
                  "s.createdDate, s.createdBy, s.lastModifiedDate, s.lastModifiedBy").FROM ("Location s")
                    .LEFT_OUTER_JOIN("Country c on  c.Id = s.countryReferenceId ")
                    .LEFT_OUTER_JOIN("EmbargoedCountry ec ON c.Id = ec.countryId ")
                    .WHERE("ec.Id  is NULL");

            if (location.getId() != 0) {
                WHERE("s.Id = #{id}");
            }
            if (location.getCountryReference() != 0) {
                WHERE("s.countryReferenceId = #{countryReference}");
            }
            if (location.getSubdivisionReference() != null && location.getSubdivisionReference() != 0) {
                WHERE("s.subdivisionReferenceId = #{subdivisionReference}");
            }
            if (!Strings.isNullOrEmpty(location.getStandardName())) {
                WHERE("s.standardName = #{standardName}");

            }
            if (!Strings.isNullOrEmpty(location.getLatitude())) {
                WHERE("s.latitude = #{latitude}");
            }
            if (!Strings.isNullOrEmpty(location.getLongitude())) {
                WHERE("s.longitude = #{longitude}");
            }
            if (!Strings.isNullOrEmpty(location.getStatus())) {
                WHERE("s.statusCode = #{status}");
            }
            if (location.getIdentifiers() != null && location.getIdentifiers().size() > 0) {
                for (GeographyIdentifier<LocationIdentifierType> identifier : location.getIdentifiers()) {
                    WHERE("exists (select 1 from LocationIdentifier li where type='"
                          + identifier.getType() + "' and value='" + identifier.getValue()
                          + "' and li.locationReferenceId = s.id)");
                }
            }

            if (location.getAka() != null && location.getAka().size() > 0) {
                for (Aka aka : location.getAka()) {
                    WHERE("exists (select 1 from LocationAKA ca where alternativeName='"
                          + aka.getValue() + "' and ca.locationReferenceId = s.id)");
                }
            }

        }}.toString();
    }

}
