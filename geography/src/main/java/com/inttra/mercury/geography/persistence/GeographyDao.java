package com.inttra.mercury.geography.persistence;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import org.apache.ibatis.jdbc.SQL;

import java.io.IOException;
import java.util.List;

/**
 * {@inheritDoc}
 */
public class GeographyDao {

    @Inject
    private GeographyMapper mapper;

    public List<Geography> getAllGeography() throws IOException {
        return mapper.selectAll();
    }

    public List<Geography> getGeography(String standardName, String status, String ISO3166Alpha2,
                                        String ISO3166Alpha3, String ISO3166Alpha5, String alternativeName) throws IOException {
        return mapper.select(standardName, status, ISO3166Alpha2,
                ISO3166Alpha3, ISO3166Alpha5, alternativeName);
    }

    public class GeographySqlBuilder {
        public String buildCompositeSearchQuery (String standardName, String status, String ISO3166Alpha2,
                String ISO3166Alpha3, String ISO3166Alpha5, String alternativeName){
            return new SQL() {{
                SELECT("select l.id, c.standardname as countryName, s.standardName as subdivisionName, " +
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

}