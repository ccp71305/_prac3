package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import org.apache.ibatis.jdbc.SQL;

import java.time.LocalDate;


public class GeographySqlBuilder {
    public GeographySqlBuilder() {
    }

    public String buildLocationCodeQuery(final String locationCode, final LocalDate effectiveDate) {
        String sql = new SQL() {{
            SELECT("l.id, c.standardname as countryName, s.standardName as subdivisionName, li.id as identifierId, " +
                    "l.standardName as locationName, l.statusCode as status ")
                    .FROM("Location l")
                    .LEFT_OUTER_JOIN("Network.Country c on  c.Id = l.countryReferenceId",
                            "Subdivision s on s.Id = l.subdivisionReferenceId",
                            "LocationIdentifier li on li.locationReferenceId  = l.id")
                    .WHERE(" li.value = '" + locationCode + "'");
            if (effectiveDate != null) {
                WHERE(" date(li.effectiveFrom) <= date('" + effectiveDate + "') and  IFNULL(li.effectiveUntil, now()) > date('" + effectiveDate + "')");
            }
        }}.toString();
        System.out.println(sql);
        return sql;
    }

    public String buildCompositeSearchQuery(String standardName, String status, String ISO3166Alpha2,
                                            String ISO3166Alpha3, String ISO3166Alpha5, String alternativeName) {
        return new SQL() {{
            SELECT("l.id, c.standardname as countryName, s.standardName as subdivisionName, " +
                    "l.standardName as locationName, l.statusCode as status  ")
                    .FROM("Network.Location l")
                    .LEFT_OUTER_JOIN("Network.Country c on  c.Id = l.countryReferenceId",
                            "Network.Subdivision s on s.Id = l.subdivisionReferenceId");

            if (!Strings.isNullOrEmpty(standardName)) {
                WHERE("l.standardName = #{standardName}");
            }

            if (!Strings.isNullOrEmpty(status)) {
                WHERE("s.statusCode = #{status}");
            }

            if (!Strings.isNullOrEmpty(ISO3166Alpha2)) {
                WHERE("exists (select 1 from LocationIdentifier li where type='"
                        + LocationIdentifierType.ISO3166Alpha3 + "' and value='" + ISO3166Alpha2
                        + "' and li.locationReferenceId = s.id)");
            }

            if (!Strings.isNullOrEmpty(ISO3166Alpha3)) {
                WHERE("exists (select 1 from LocationIdentifier li where type='"
                        + LocationIdentifierType.ISO3166Alpha3 + "' and value='" + ISO3166Alpha3
                        + "' and li.locationReferenceId = s.id)");
            }

            if (!Strings.isNullOrEmpty(ISO3166Alpha5)) {
                WHERE("exists (select 1 from LocationIdentifier li where type='"
                        + LocationIdentifierType.ISO3166Alpha5 + "' and value='" + ISO3166Alpha5
                        + "' and li.locationReferenceId = s.id)");
            }

            if (!Strings.isNullOrEmpty(alternativeName)) {
                WHERE("exists (select 1 from LocationAKA ca where alternativeName='"
                        + alternativeName + "' and ca.locationReferenceId = s.id)");
            }
        }}.toString();
    }

}
