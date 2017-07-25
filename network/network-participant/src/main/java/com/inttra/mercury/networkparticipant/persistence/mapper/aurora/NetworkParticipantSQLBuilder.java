package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import lombok.extern.java.Log;
import org.apache.ibatis.jdbc.SQL;

/**
 *
 */
@Log
public class NetworkParticipantSQLBuilder {

    public String buildNetworkParticipantSearchQuery(NetworkParticipant networkParticipant) {

        return new SQL(){{
            SELECT ("Id, type, globalId, name, name1, name2, status, statusDate, statusBy, " +
                  "createdDate, createdBy, lastModifiedDate, lastModifiedBy ").FROM ("Network.NetworkParticipant n");

            if (!Strings.isNullOrEmpty(networkParticipant.getType())) {
                WHERE("n.type = #{type}");
            }
            if (!Strings.isNullOrEmpty(networkParticipant.getGlobalId())) {
                WHERE("n.globalId = #{globalId}");
            }
            if (!Strings.isNullOrEmpty(networkParticipant.getName())) {
                WHERE("n.name = #{name}");
            }
            if (!Strings.isNullOrEmpty(networkParticipant.getName1())) {
                WHERE("n.name1 = #{name1}");
            }
            if (!Strings.isNullOrEmpty(networkParticipant.getName2())) {
                WHERE("n.name2 = #{name2}");
            }
            if (!Strings.isNullOrEmpty(networkParticipant.getStatus())) {
                WHERE("n.status = #{status}");
            }
            if (networkParticipant.getIdentifier() != null && networkParticipant.getIdentifier().size() > 0) {
                for (Identifier<NetworkParticipantIdentifierType> identifier : networkParticipant.getIdentifier()) {
                    WHERE("exists (select 1 from Identifier i where type='"
                          + identifier.getType() + "' and value='" + identifier.getValue()
                          + "' and i.networkParticipantId = n.Id)");
                }
            }
            if (networkParticipant.getNetworkFunction() != null && networkParticipant.getNetworkFunction().size() > 0) {
                for (NetworkFunction networkFunction : networkParticipant.getNetworkFunction()) {
                    WHERE("exists (select 1 from NetworkFunction i where functionCode='"
                          + networkFunction.getFunctionCode() + "' and i.networkParticipantId = n.Id)");
                }
            }
        }}.toString();
    }

}
