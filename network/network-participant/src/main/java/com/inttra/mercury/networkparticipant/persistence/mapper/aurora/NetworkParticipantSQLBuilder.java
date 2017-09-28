package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Log
public class NetworkParticipantSQLBuilder {

    public static final String WILDCARD = "%";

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

    public String buildNetworkParticipantSearchQuery(String globalId, String name, String status,
                                                     List<Identifier> identifiers, List<NetworkFunction> networkFunctions,
                                                     Integer globalParentId, boolean includeUnregistered) {

        return new SQL() {
            {
                SELECT("Id, globalId, name, name1, name2, registered,  headquarter, globalParentId, status, " +
                        "createdDate, createdBy, lastModifiedDate, lastModifiedBy ").FROM("Network.NetworkParticipant n");

                if (!Strings.isNullOrEmpty(globalId)) {
                    WHERE("n.globalId = #{globalId}");
                }

                if (!Strings.isNullOrEmpty(name)) {
                    WHERE("n.name = #{name}");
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
                                + identifier.getType() + "' and value='" + identifier.getValue()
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
