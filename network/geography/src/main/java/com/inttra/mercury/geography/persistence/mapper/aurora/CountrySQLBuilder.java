package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

/**
 *
 */
@Log
public class CountrySQLBuilder {

    public String buildCountrySearchQuery(Country country) {

        return new SQL(){{
            SELECT ("c.Id, c.standardName, c.latitude, c.longitude, c.statusCode as status, c.statusDate as statusDateUtc, c.statusBy, c.createdDate as createdDateUtc,"+
                    "c.createdBy, c.lastModifiedDate as lastModifiedDateUtc, c.lastModifiedBy").FROM ("Country c ")
                    .LEFT_OUTER_JOIN("EmbargoedCountry ec ON c.Id = ec.countryId")
                    .WHERE("ec.id IS NULL ");

            if (country.getId() != 0) {
                WHERE("c.Id = #{id}");
            }
            if (!Strings.isNullOrEmpty(country.getStandardName())) {
                WHERE("c.standardName = #{standardName}");
            }
            if (!Strings.isNullOrEmpty(country.getLatitude())) {
                WHERE("c.latitude = #{latitude}");
            }
            if (!Strings.isNullOrEmpty(country.getLongitude())) {
                WHERE("c.longitude = #{longitude}");
            }
            if (!Strings.isNullOrEmpty(country.getStatus())) {
                WHERE("c.statusCode = #{status}");
            }
            if (country.getIdentifiers() != null && country.getIdentifiers().size() > 0) {
                for (GeographyIdentifier<CountryIdentifierType> identifier : country.getIdentifiers()) {
                    WHERE("exists (select 1 from CountryIdentifier ci where type='"
                          + identifier.getType() + "' and value='" + identifier.getValue()
                          + "' and ci.countryReferenceId = c.id)");
                }
            }

            if (country.getAka() != null && country.getAka().size() > 0 ) {
                for (Aka aka : country.getAka()) {
                    WHERE("exists (select 1 from CountryAKA ca where alternativeName='"
                          + aka.getValue() + "' and ca.countryReferenceId = c.id)");
                }
            }

        }}.toString();
    }

}
