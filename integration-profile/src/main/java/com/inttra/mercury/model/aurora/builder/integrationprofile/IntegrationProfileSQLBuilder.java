package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.common.base.Strings;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import org.apache.ibatis.jdbc.SQL;
import org.omg.CORBA.INTERNAL;

/**
 *
 */
public class IntegrationProfileSQLBuilder {

    public String buildIntegrationProfileSearchQuery(IntegrationProfile integrationProfile) {

        String attributesMap = buildAttributesMap(integrationProfile);

        return new SQL(){{
            SELECT ("Id, networkParticipantId, name, integrationProtocolCode, status, " +
                  "createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM ("Network.IntegrationProfile");

            if (integrationProfile.getIntegrationProfileId() != 0) {
                WHERE("Id = #{integrationProfileId}");
            }
            if (!Strings.isNullOrEmpty(integrationProfile.getNetworkParticipantId())) {
                WHERE("networkParticipantId = #{networkParticipantId}");
            }
            if (!Strings.isNullOrEmpty(integrationProfile.getName())) {
                WHERE("name = #{name}");
            }
            if (!Strings.isNullOrEmpty(integrationProfile.getIntegrationProtocolCode())) {
                WHERE("integrationProtocolCode = #{integrationProtocolCode}");
            }
            if (!Strings.isNullOrEmpty(integrationProfile.getStatus())) {
                WHERE("status = #{status}");
            }
            if (!Strings.isNullOrEmpty(attributesMap)) {
                WHERE("Id in (Select integrationProfileId from IntegrationProfileAttribute where " + attributesMap + ")");
            }

        }}.toString();
    }

    private String buildAttributesMap(IntegrationProfile integrationProfile) {
        StringBuffer attributesMap = new StringBuffer();

        if (integrationProfile.getIntegrationProfileAttributes() != null) {
            for (IntegrationProfileAttribute integrationProfileAttribute : integrationProfile.getIntegrationProfileAttributes()) {
                attributesMap.append("integrationProfileAttrTypeCode='")
                      .append(integrationProfileAttribute.getCode())
                      .append("' and ")
                      .append("value='" )
                      .append(integrationProfileAttribute.getValue())
                      .append("'");
            }
        }

        return attributesMap.toString();
    }

}
