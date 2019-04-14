package com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

/**
 *
 */
@Log
public class IntegrationProfileFormatSQLBuilder {

    public String buildIntegrationProfileFormatSearchQuery(IntegrationProfileFormat integrationProfileFormat) {

        return new SQL(){{
            SELECT ("Id, integrationProfileId, formatId, transformerName, active, " +
                  "createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM ("IntegrationProfileFormat ipf");

            if (integrationProfileFormat.getIntegrationProfileId() != 0) {
                WHERE("ipf.integrationProfileId = #{integrationProfileId}");
            }
            if (integrationProfileFormat.getFormatId() != 0) {
                WHERE("ipf.formatId = #{formatId}");
            }
            if (!Strings.isNullOrEmpty(integrationProfileFormat.getTransformer())) {
                WHERE("ipf.transformerName = #{transformer}");
            }
            if (integrationProfileFormat.getActive() != null) {
                WHERE("ipf.active = #{active}");
            }
            if (integrationProfileFormat.getIntegrationProfileFormatAttributes() != null) {
                for (IntegrationProfileFormatAttribute integrationProfileFormatAttribute : integrationProfileFormat.getIntegrationProfileFormatAttributes()) {
                    WHERE("exists (select 1 from IntegrationProfileFormatAttribute ipfa where integrationProfileFormatAttrTypeCode='"+ integrationProfileFormatAttribute.getCode() + "' and value='" + integrationProfileFormatAttribute.getValue() + "' and ipfa.integrationProfileFormatId = ipf.id)");
                }
            }
            if ((!Strings.isNullOrEmpty(integrationProfileFormat.getFormat())) ||
                  (!Strings.isNullOrEmpty(integrationProfileFormat.getEnvelopeVersion())) ||
                  (!Strings.isNullOrEmpty(integrationProfileFormat.getDirectionCode())) ||
                  (!Strings.isNullOrEmpty(integrationProfileFormat.getFormatCode()))) {
                WHERE("formatId in (" + buildFormatSubQuery(integrationProfileFormat) + ")");
            }

        }}.toString();
    }

    private String buildFormatSubQuery(IntegrationProfileFormat integrationProfileFormat) {
        return new SQL() {{
            SELECT ("Id").FROM("Format");
            if (!Strings.isNullOrEmpty(integrationProfileFormat.getFormatCode())) {
                WHERE("code = #{formatCode}");
            }
            if (!Strings.isNullOrEmpty(integrationProfileFormat.getFormat())) {
                WHERE("format = #{format}");
            }
            if (!Strings.isNullOrEmpty(integrationProfileFormat.getEnvelopeVersion())) {
                WHERE("envelopeVersion = #{envelopeVersion}");
            }
            if (!Strings.isNullOrEmpty(integrationProfileFormat.getDirectionCode())) {
                WHERE("directionCode = #{directionCode}");
            }
        }}.toString();

    }

}
