package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import lombok.extern.java.Log;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

@Log
public class NetworkParticipantSQLBuilder {

    public static final String WILDCARD = "%";

    public String buildNetworkParticipantQuery(@Param("inttraCompanyId") final Integer inttraCompanyId,
                                               @Param("globalId") final String globalId,
                                               @Param("name") final String name,
                                               @Param("status") final String status,
                                               @Param("identifiers") final List<Identifier> identifiers,
                                               @Param("networkFunctions") final List<NetworkFunction> networkFunctions,
                                               @Param("globalParentId") final Integer globalParentId,
                                               final boolean includeUnregistered) {

        return new SQL() {
            {
                SELECT("Id, inttraCompanyId, globalId, name, name1, name2, registered,  headquarter, globalParentId, status, " +
                        "createdDate, createdBy, lastModifiedDate, lastModifiedBy ").FROM("NetworkParticipant n");

                if ((inttraCompanyId != null) && (!inttraCompanyId.equals(0))) {
                    WHERE("n.inttraCompanyId = #{inttraCompanyId}");
                }

                if (!Strings.isNullOrEmpty(globalId)) {
                    WHERE("n.globalId = #{globalId}");
                }

                if (!Strings.isNullOrEmpty(name)) {
                    WHERE("n.name like #{name}");
                }

                if (!Strings.isNullOrEmpty(status)) {
                    WHERE("n.status = #{status}");
                }
                if (globalParentId != null) {
                    WHERE("n.globalParentId = #{globalParentId}");
                }
                if (identifiers != null) {
                    for (Identifier<NetworkParticipantIdentifierType> identifier : identifiers) {
                        WHERE("exists (select 1 from Identifier i where type='"
                                + identifier.getType() + "' and value = '" + identifier.getValue()
                                + "' and i.networkParticipantId = n.Id)");
                    }
                }
                if (networkFunctions != null) {
                    for (NetworkFunction networkFunction : networkFunctions) {
                        WHERE("exists (select 1 from NetworkFunction i where functionCode='"
                                + networkFunction.getFunctionCode() + "' and i.networkParticipantId = n.Id)");
                    }
                }

                if (!includeUnregistered) {
                    WHERE("registered = 1");
                }

            }
        }.toString();
    }

}
