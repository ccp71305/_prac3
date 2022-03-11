package com.inttra.mercury.integrationprofile.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

/**
 *
 */
@Log
public class IntegrationProfileSQLBuilder {

    public String buildIntegrationProfileSearchQuery(IntegrationProfile integrationProfile) {

        return new SQL(){{
            SELECT ("Id, networkParticipantId, name, integrationProtocolCode, status, " +
                  "createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM ("IntegrationProfile ip");

            if (integrationProfile.getIntegrationProfileId() != 0) {
                WHERE("ip.Id = #{integrationProfileId}");
            }
            if (integrationProfile.getNetworkParticipantId() != 0) {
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
                    WHERE("exists (select 1 from IntegrationProfileAttribute ipa where integrationProfileAttrTypeCode='"
                          + integrationProfileAttribute.getCode() + "' and value='" + integrationProfileAttribute.getValue()
                          + "' and ipa.integrationProfileId = ip.id)");
                }
            }

        }}.toString();
    }

    public String buildIntegrationProfileSearchQueryByNameOrEdiId(String nameOrEdiId) {
        String wildcardSearch = "*" +  nameOrEdiId + "*";
        return new SQL(){{
            SELECT ("Id, networkParticipantId, name, integrationProtocolCode, status, " +
                    "createdDate, createdBy, lastModifiedDate, lastModifiedBy").FROM ("IntegrationProfile ip");

            WHERE("ip.name like '" + wildcardSearch + "'");
            WHERE("exists (" +
                            " select 1 from IntegrationProfileAttribute ipa " +
                            " where ipa.integrationProfileAttrTypeCode = 'ediId' " +
                            " and ipa.value = '" + wildcardSearch + "' " +
                            " and ipa.integrationProfileId = ip.id)");
        }}.toString();
    }
}
