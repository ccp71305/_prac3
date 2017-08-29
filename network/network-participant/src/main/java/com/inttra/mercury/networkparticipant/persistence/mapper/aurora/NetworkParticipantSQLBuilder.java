package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Log
public class NetworkParticipantSQLBuilder {

    public static final String WILDCARD = "%";

    public String buildNetworkParticipantSearchQuery(NetworkParticipant networkParticipant) {

        return new SQL() {
            {
                SELECT("Id, globalId, name, name1, name2, registered, globalParentId, status, " +
                        "createdDate, createdBy, lastModifiedDate, lastModifiedBy ").FROM("Network.NetworkParticipant n");

                if (!Strings.isNullOrEmpty(networkParticipant.getGlobalId())) {
                    WHERE("n.globalId = #{globalId}");
                }

                disjunctionSearchByName(networkParticipant);

                if (!Strings.isNullOrEmpty(networkParticipant.getStatus())) {
                    WHERE("n.status = #{status}");
                }
                if (networkParticipant.getGlobalParentId() != null) {
                    if (networkParticipant.getGlobalParentId() < 0) {
                        WHERE("n.globalParentId IS NULL");
                    } else {
                        WHERE("n.globalParentId = #{globalParentId}");
                    }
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
            }

            private void disjunctionSearchByName(NetworkParticipant networkParticipant) {
                String condition1 = nameSearch("name", networkParticipant.getName());
                String condition2 = nameSearch("name1", networkParticipant.getName1());
                String condition3 = nameSearch("name2", networkParticipant.getName2());
                String conditions = Stream.of(condition1, condition2, condition3)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining(" OR "));
                if (StringUtils.isNotBlank(conditions)) {
                    WHERE("(" + conditions + ")");
                }
            }

        }.toString();
    }

    private static String nameSearch(String fieldName, String value) {
        if (!Strings.isNullOrEmpty(value)) {
            if (value.contains(WILDCARD)) {
                return "n." + fieldName + " LIKE #{" + fieldName + "}";
            } else {
                return "n." + fieldName + " = #{" + fieldName + "}";
            }
        }
        return null;
    }

}
