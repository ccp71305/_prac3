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

        String attributesMap = buildAttributesMap(integrationProfileFormat);

        return new SQL(){{
            SELECT ("Id, integrationProfileId, formatId, transformerName, active, " +
                  "createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM ("Network.IntegrationProfileFormat");

            if (integrationProfileFormat.getIntegrationProfileFormatId() != 0) {
                WHERE("Id = #{integrationProfileFormatId}");
            }
            if (integrationProfileFormat.getIntegrationProfileId() != 0) {
                WHERE("integrationProfileId = #{integrationProfileId}");
            }
            if (integrationProfileFormat.getFormatId() != 0) {
                WHERE("formatId = #{formatId}");
            }
            if (!Strings.isNullOrEmpty(integrationProfileFormat.getTransformer())) {
                WHERE("transformerName = #{transformer}");
            }

            if (integrationProfileFormat.isActive()) {
                WHERE("active = #{active}");
            }

            if (!Strings.isNullOrEmpty(attributesMap)) {
                WHERE("Id in (Select integrationProfileFormatId from IntegrationProfileFormatAttribute where " + attributesMap + ")");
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

    private String buildAttributesMap(IntegrationProfileFormat integrationProfileFormat) {
        StringBuffer attributesMap = new StringBuffer();

        if (integrationProfileFormat.getIntegrationProfileFormatAttributes() != null) {
            for (IntegrationProfileFormatAttribute integrationProfileFormatAttribute : integrationProfileFormat.getIntegrationProfileFormatAttributes()) {
                attributesMap.append("integrationProfileFormatAttrTypeCode='")
                      .append(integrationProfileFormatAttribute.getCode())
                      .append("' and ")
                      .append("value='" )
                      .append(integrationProfileFormatAttribute.getValue())
                      .append("'");
            }
        }

        return attributesMap.toString();
    }

}
