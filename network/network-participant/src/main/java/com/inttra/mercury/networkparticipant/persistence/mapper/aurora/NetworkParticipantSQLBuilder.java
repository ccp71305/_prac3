package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import lombok.extern.java.Log;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Log
public class NetworkParticipantSQLBuilder {

    private final String WILDCARD = "%";

    public String buildNetworkParticipantQuery(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt) {

        return new SQL() {
            {
                SELECT("n.Id, n.inttraCompanyId, n.globalId, n.name, n.name1, n.name2, n.registered,  n.headquarter, n.globalParentId, n.status, " +
                        "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy ").FROM("NetworkParticipant n");

                addNetworkParticipantQueryWhereClause(this, npSearchAtt);
                // Pagination is considered only when batchsize is non zero value
                if(npSearchAtt.getBatchSize() != null && npSearchAtt.getBatchSize() > 0) {
                    LIMIT(npSearchAtt.getBatchSize());
                    OFFSET(npSearchAtt.getOffSet() == null ? 0 : npSearchAtt.getOffSet());
                }
            }
        }.toString();
    }

    public String buildNetworkParticipantQueryForTotalCount(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt) {
        return new SQL() {
            {
                SELECT(" count(1) ").FROM("NetworkParticipant n");
                addNetworkParticipantQueryWhereClause(this, npSearchAtt);
            }
        }.toString();
    }

    private SQL addNetworkParticipantQueryWhereClause(@NotNull SQL sqlStatement, @NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt) {

        if(!npSearchAtt.isInttraLogin() &&
                npSearchAtt.getNetworkParticipantIdsWithAccess() != null &&
                npSearchAtt.getNetworkParticipantIdsWithAccess().size() > 0) {
            List<String> values = npSearchAtt.getNetworkParticipantIdsWithAccess().stream().filter(Objects::nonNull)
                    .filter(val -> val > 0)
                    .map(val -> String.valueOf(val))
                    .collect(Collectors.toList());
            sqlStatement.WHERE("n.id in ( " + String.join(", ", values) + " )" );
        }

        //only 1 function code at a time coming in (Refer NetworkParticipantResource)
        if (npSearchAtt.getNetworkFunctions() != null && npSearchAtt.getNetworkFunctions().size() > 0) {
            String functionSubQuery = "";
            for (NetworkFunction networkFunction : npSearchAtt.getNetworkFunctions()) {
                functionSubQuery = functionSubQuery + " and functionCode='" + networkFunction.getFunctionCode() + "'";
            }
            sqlStatement.JOIN ("NetworkFunction i on i.networkParticipantId = n.Id " + functionSubQuery) ;
        }

        if (!Strings.isNullOrEmpty(npSearchAtt.getCarrierId())) {
            sqlStatement.JOIN ("Identifier j on j.networkParticipantId = n.Id and j.type = 'carrierId' and j.value = '" + npSearchAtt.getCarrierId() + "'");
        }

        if (!Strings.isNullOrEmpty(npSearchAtt.getScacCode())) {
            sqlStatement.JOIN ("Identifier k on k.networkParticipantId = n.Id and k.type = 'scacCode' and k.value = '" + npSearchAtt.getScacCode() + "'");
        }

        if (npSearchAtt.getInttraCompanyId() != null) {
            sqlStatement.WHERE(String.format("n.inttraCompanyId = %s",npSearchAtt.getInttraCompanyId()));
        }

        if (!Strings.isNullOrEmpty(npSearchAtt.getGlobalId())) {
            sqlStatement.WHERE(String.format("n.globalId = %s", npSearchAtt.getGlobalId()));
        }

        if (!Strings.isNullOrEmpty(npSearchAtt.getName())) {
            if(npSearchAtt.isMatchExactName()) {
                sqlStatement.WHERE(String.format("n.name = '%s'", npSearchAtt.getName()));
            }
            else {
                String name = WILDCARD + npSearchAtt.getName() + WILDCARD;
                sqlStatement.WHERE(String.format("n.name like '%s'", name));
            }
        }

        if(!npSearchAtt.isIncludeInactive()) {
            sqlStatement.WHERE("n.status = 'Active'");
        }

        if (!Strings.isNullOrEmpty(npSearchAtt.getStatus())) {
            sqlStatement.WHERE(String.format("n.status = '%s'", npSearchAtt.getStatus()));
        }

        if (npSearchAtt.getGlobalParentId() != null) {
            sqlStatement.WHERE(String.format("n.globalParentId = %s", npSearchAtt.getGlobalParentId()));
        }

        if(!Strings.isNullOrEmpty(npSearchAtt.getCity()) || !Strings.isNullOrEmpty(npSearchAtt.getCountry())) {
            sqlStatement.JOIN(" Address a on a.networkParticipantId = n.Id and a.type = 'Primary' ");

            if(!Strings.isNullOrEmpty(npSearchAtt.getCity())) {
                String cityName = WILDCARD + npSearchAtt.getCity() + WILDCARD;
                sqlStatement.WHERE(String.format("a.city like '%s'", cityName));
            }

            if(!Strings.isNullOrEmpty(npSearchAtt.getCountry())) {
                sqlStatement.WHERE(String.format("a.country = '%s'", npSearchAtt.getCountry()));
            }
        }
        sqlStatement.WHERE("registered = 1");
        return sqlStatement.getSelf();
    }

}
