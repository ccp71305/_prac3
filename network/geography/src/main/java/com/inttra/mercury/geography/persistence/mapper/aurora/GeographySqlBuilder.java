package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class GeographySqlBuilder {
    public GeographySqlBuilder() {
    }

    public String buildLocationCodeQuery(final String locationCode, final LocalDate effectiveDate) {
        String sql = new SQL() {{
            SELECT("l.id, c.Id as countryId, c.standardname as countryName, s.standardName as subdivisionName, li.id as identifierId, " +
                    "l.standardName as locationName, li.value as unLocode, l.statusCode as status ")
                    .FROM("Location l")
                    .LEFT_OUTER_JOIN("Country c on  c.Id = l.countryReferenceId",
                            "Subdivision s on s.Id = l.subdivisionReferenceId",
                            "LocationIdentifier li on li.locationReferenceId  = l.id")
                    .LEFT_OUTER_JOIN("EmbargoedCountry ec ON c.Id = ec.countryId")
                    .WHERE(" li.value = '" + locationCode + "'")
                    .WHERE( " li.type = '" + LocationIdentifierType.UNLOCODE + "'")
                    .WHERE("ec.Id  is NULL");
            if (effectiveDate != null) {
                WHERE(" date(li.effectiveFrom) <= date('" + effectiveDate + "') and  IFNULL(li.effectiveUntil, now()) > date('" + effectiveDate + "')");
            }
        }}.toString();
        return sql;
    }

    public String buildLocationCodesQuery(Map<String, Object> params) {
        final List<String> locationCodes = (List<String>) params.get("locationCodes");
        final String locationCodesAsString = "(" + locationCodes.stream()
                .map(s -> '\''+ s +'\'')
                .collect(Collectors.joining(",")) + ")";

        final String sql = new SQL() {{
            SELECT("l.id, c.standardname as countryName, s.standardName as subdivisionName, li.id as identifierId, " +
                    "l.standardName as locationName, li.value as unLocode, l.statusCode as status ")
                    .FROM("Location l")
                    .LEFT_OUTER_JOIN("Country c on  c.Id = l.countryReferenceId",
                            "Subdivision s on s.Id = l.subdivisionReferenceId",
                            "LocationIdentifier li on li.locationReferenceId  = l.id")
                    .LEFT_OUTER_JOIN("EmbargoedCountry ec ON c.Id = ec.countryId")
                    .WHERE(" li.value in " + locationCodesAsString + "")
                    .WHERE( " li.type = '" + LocationIdentifierType.UNLOCODE + "'")
                    .WHERE("ec.Id  is NULL");
        }}.toString();
        return sql;
    }

    public String buildCompositeSearchQuery(String standardName, String status, String unlocode, String alternativeName) {
        return new SQL() {{
            SELECT("l.id, c.standardname as countryName, s.standardName as subdivisionName, " +
                    "l.standardName as locationName, l.statusCode as status  ")
                    .FROM("Location l")
                    .LEFT_OUTER_JOIN("Country c on  c.Id = l.countryReferenceId",
                            "Subdivision s on s.Id = l.subdivisionReferenceId")
                    .LEFT_OUTER_JOIN("EmbargoedCountry ec ON c.Id = ec.countryId")
                    .WHERE("ec.Id  is NULL");

            if (!Strings.isNullOrEmpty(standardName)) {
                WHERE("l.standardName = #{standardName}");
            }

            if (!Strings.isNullOrEmpty(status)) {
                WHERE("s.statusCode = #{status}");
            }

            if (!Strings.isNullOrEmpty(unlocode)) {
                WHERE("exists (select 1 from LocationIdentifier li where type='"
                        + LocationIdentifierType.UNLOCODE + "' and value='" + unlocode
                        + "' and li.locationReferenceId = s.id)");
            }

            if (!Strings.isNullOrEmpty(alternativeName)) {
                WHERE("exists (select 1 from LocationAKA ca where alternativeName='"
                        + alternativeName + "' and ca.locationReferenceId = s.id)");
            }
        }}.toString();
    }

    public String buildLocationQueryByCountryAndSubdivision(@Param("countryReferenceId") Integer countryReferenceId, @Param("subdivisionReferenceId") Integer subdivisionReferenceId) {
        return new SQL() {{
            SELECT("l.id, c.Id as countryId, c.standardname as countryName, s.standardName as subdivisionName, " +
                    "l.standardName as locationName, l.statusCode as status , " +
                    " (select li.value from LocationIdentifier li where li.locationReferenceId = l.id and li.`type` = 'UNLOCODE' order by effectiveFrom desc limit 1) unLocode ")
                    .FROM("Location l")
                    .LEFT_OUTER_JOIN("Country c on  c.Id = l.countryReferenceId",
                            "Subdivision s on s.Id = l.subdivisionReferenceId")
                    .LEFT_OUTER_JOIN("EmbargoedCountry ec ON c.Id = ec.countryId")
                    .WHERE("ec.id is NULL ");

            if (countryReferenceId != null && countryReferenceId > 0) {
                WHERE("c.Id = #{countryReferenceId}");
            }

            if (subdivisionReferenceId != null && subdivisionReferenceId > 0) {
                WHERE("s.Id = #{subdivisionReferenceId}");
            }
        }}.toString();
    }

}
