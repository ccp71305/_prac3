package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.common.base.Strings;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormatAttribute;
import org.apache.ibatis.jdbc.SQL;

/**
 *
 */
public class IntegrationProfileFormatSQLBuilder {

    public String buildIntegrationProfileFormatSearchQuery(IntegrationProfileFormat integrationProfileFormat) {

        return new SQL(){{
            SELECT ("Id, integrationProfileId, formatId, transformerName, active, " +
                  "createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM ("Network.IntegrationProfileFormat ipf");

            if (integrationProfileFormat.getIntegrationProfileFormatId() != 0) {
                WHERE("ipf.Id = #{integrationProfileFormatId}");
            }
            if (integrationProfileFormat.getIntegrationProfileId() != 0) {
                WHERE("ipf.integrationProfileId = #{integrationProfileId}");
            }
            if (integrationProfileFormat.getFormatId() != 0) {
                WHERE("ipf.formatId = #{formatId}");
            }
            if (!Strings.isNullOrEmpty(integrationProfileFormat.getTransformer())) {
                WHERE("ipf.transformerName = #{transformer}");
            }

            if (integrationProfileFormat.isActive()) {
                WHERE("ipf.active = #{active}");
            }

            if (integrationProfileFormat.getIntegrationProfileFormatAttributes() != null) {
                for (IntegrationProfileFormatAttribute integrationProfileFormatAttribute : integrationProfileFormat.getIntegrationProfileFormatAttributes()) {
                    WHERE("exists (select 1 from IntegrationProfileFormatAttribute ipfa where integrationProfileFormatAttrTypeCode='"+ integrationProfileFormatAttribute.getCode() + "' and value='" + integrationProfileFormatAttribute.getValue() + "' and ipfa.integrationProfileFormatId = ipf.id)");
                }
            }

            if ((!Strings.isNullOrEmpty(integrationProfileFormat.getFormat())) ||  (!Strings.isNullOrEmpty(integrationProfileFormat.getEnvelopeVersion()))) {
                WHERE("formatId in (" + buildFormatSubQuery(integrationProfileFormat) + ")");
            }

        }}.toString();
    }

    private String buildFormatSubQuery(IntegrationProfileFormat integrationProfileFormat) {
        return new SQL() {{
            SELECT ("Id").FROM("Format");
            if (!Strings.isNullOrEmpty(integrationProfileFormat.getFormat())) {
                WHERE("format = #{format}");
            }
            if (!Strings.isNullOrEmpty(integrationProfileFormat.getEnvelopeVersion())) {
                WHERE("envelopeVersion = #{envelopeVersion}");
            }
        }}.toString();

    }

}
