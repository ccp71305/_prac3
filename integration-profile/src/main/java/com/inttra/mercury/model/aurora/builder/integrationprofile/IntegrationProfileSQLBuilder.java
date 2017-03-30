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

        return new SQL(){{
            SELECT ("Id, networkParticipantId, name, integrationProtocolCode, status, " +
                  "createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM ("Network.IntegrationProfile ip");

            if (integrationProfile.getIntegrationProfileId() != 0) {
                WHERE("ip.Id = #{integrationProfileId}");
            }
            if (!Strings.isNullOrEmpty(integrationProfile.getNetworkParticipantId())) {
                WHERE("ip.networkParticipantId = #{networkParticipantId}");
            }
            if (!Strings.isNullOrEmpty(integrationProfile.getName())) {
                WHERE("ip.name = #{name}");
            }
            if (!Strings.isNullOrEmpty(integrationProfile.getIntegrationProtocolCode())) {
                WHERE("ip.integrationProtocolCode = #{integrationProtocolCode}");
            }
            if (!Strings.isNullOrEmpty(integrationProfile.getStatus())) {
                WHERE("ip.status = #{status}");
            }
            if (integrationProfile.getIntegrationProfileAttributes() != null) {
                for (IntegrationProfileAttribute integrationProfileAttribute : integrationProfile.getIntegrationProfileAttributes()) {
                    WHERE("exists (select 1 from IntegrationProfileAttribute ipa where integrationProfileAttrTypeCode='"+ integrationProfileAttribute.getCode() + "' and value='" + integrationProfileAttribute.getValue() + "' and ipa.integrationProfileId = ip.id)");
                }
            }

        }}.toString();
    }

}
