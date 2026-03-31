package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.database.DatabaseUtils;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import jakarta.validation.constraints.NotNull;
import lombok.extern.java.Log;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Log
public class NetworkParticipantSQLBuilder {

    private final String WILDCARD = "%";

    private static final Map<String, String> FIELD_COLUMN_NAMES_MAPPINGS = Map.ofEntries(
            Map.entry("name", "n.name"),
            Map.entry("inttraCompanyId", "n.inttraCompanyId"),
            Map.entry("country", "a.country"),
            Map.entry("city", "a.city")
    );

    public String buildNetworkParticipantQuery(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt) {

        SQL querySQL = new SQL() {
            {
                SELECT("n.Id, n.inttraCompanyId, n.globalId, n.name, n.name1, n.name2, n.registered,  n.headquarter, n.globalParentId, n.status, " +
                        "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy ").FROM("NetworkParticipant n");
                JOIN(" Address a on a.networkParticipantId = n.Id and a.type = 'Primary' ");

                addNetworkParticipantQueryWhereClause(this, npSearchAtt);
                // Pagination is considered only when batchsize is non zero value
                if(npSearchAtt.getBatchSize() != null && npSearchAtt.getBatchSize() > 0) {
                    LIMIT(npSearchAtt.getBatchSize());
                    OFFSET(npSearchAtt.getOffSet() == null ? 0 : npSearchAtt.getOffSet());
                }
            }
        };

        if(npSearchAtt.getSortFieldNames() != null && !npSearchAtt.getSortFieldNames().isEmpty()) {
            List<String> dbColumnFieldNames = npSearchAtt.getSortFieldNames().stream()
                    .filter(Objects::nonNull)
                    .map(fieldName -> FIELD_COLUMN_NAMES_MAPPINGS.getOrDefault(fieldName, "n.name"))  // default the sort order to name
                    .collect(Collectors.toList());
            return DatabaseUtils.addSortFeatureAndGenerateSQLString(querySQL, dbColumnFieldNames, npSearchAtt.getSortOrder());
        }
        return querySQL.toString();
    }

    public String buildNetworkParticipantQueryUMS(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt) {

        SQL querySQL = new SQL() {
            {
                SELECT("n.Id, n.inttraCompanyId, n.name, n.status, " +
                    " n.lastModifiedDate, n.lastModifiedBy ")
                    .FROM("NetworkParticipant n")
                    .WHERE("n.inttraCompanyId is not null and n.inttraCompanyId > 0")
                    .WHERE("n.name is not null")
                    .ORDER_BY("n.inttraCompanyId asc");

                addNetworkParticipantQueryWhereClause(this, npSearchAtt);
                // Add LIKE condition for name if present
                if (!Strings.isNullOrEmpty(npSearchAtt.getName())) {
                    String namePattern = npSearchAtt.getName() + "%";
                    WHERE(String.format("n.name like '%s'", namePattern));
                }

                // Pagination is considered only when batchsize is non zero value
                if(npSearchAtt.getBatchSize() != null && npSearchAtt.getBatchSize() > 0) {
                    LIMIT(npSearchAtt.getBatchSize());
                    OFFSET(npSearchAtt.getOffSet() == null ? 0 : npSearchAtt.getOffSet());
                }
            }
        };
        return querySQL.toString();
    }

    public String buildNetworkParticipantQueryForTotalCount(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt) {
        return new SQL() {
            {
                SELECT(" count(1) ").FROM("NetworkParticipant n");
                JOIN(" Address a on a.networkParticipantId = n.Id and a.type = 'Primary' ");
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


    public String buildNetworkParticipantDetailQuery(@NotNull @Param("npSearchAtt") NetworkParticipantSearchAttributes npSearchAtt) {

        SQL querySQL = new SQL() {
            {

                SELECT("n.Id, n.inttraCompanyId, n.globalId, n.name, n.name1, n.name2, n.registered,  n.headquarter, n.globalParentId, n.status, " +
                        "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy, " +
                        "CONCAT_WS( ', ', a.street1, a.street2, a.street3, a.city, a.postalCode, a.subdivision, a.country) as companyAddress, " +
                        "(SELECT i.value FROM Network.Identifier i WHERE i.networkParticipantId = n.Id AND i.type = 'governmentTaxId') as governmentTaxID, " +
                        "(SELECT GROUP_CONCAT(DISTINCT (nf.functionCode) SEPARATOR ', ') FROM Network.NetworkFunction nf WHERE nf.networkParticipantId = n.Id) as primaryRole, " +
                        "(SELECT CONCAT_WS(', ', CONCAT_WS(' ', 'Name:', pc.firstName, pc.surname), CONCAT_WS(' ', 'Phone:', pc.primaryPhone), CONCAT_WS(' ', 'Fax:', pc.fax), CONCAT_WS(' ', 'Email:', pc.emailAddress)) FROM Network.ParticipantContact pc WHERE pc.NetworkParticipantId = n.Id) as companyContact, " +
                        "(SELECT CONCAT(gc.globalCompanyName, ' (', gc.id ,')') FROM Network.GlobalCompany gc WHERE gc.id = n.globalId) as globalCompanyNameId, " +
                        "(SELECT CONCAT(gpnp.name, ' (', gpnp.inttraCompanyId,')') FROM Network.NetworkParticipant gpnp WHERE gpnp.id = n.globalParentId ) as globalParentCompanyNameId, " +
                        "(SELECT CONCAT(vnph.parentCompanyname, ' (', vnph.parentInttraCompanyId,')') FROM Network.V_NetworkParticipant_Hierarchy vnph WHERE childNetworkParticipantId = n.id order by vnph.companyLevel ASC limit 1 ) as parentCompanyNameId," +
                        "(SELECT GROUP_CONCAT(DISTINCT (pa.status) SEPARATOR ', ') FROM Network.ParticipantAddOns pa WHERE pa.networkParticipantId = n.Id) as participantAddOnStatus," +
                        "(SELECT GROUP_CONCAT(DISTINCT (e.module) SEPARATOR ', ') from Entitlement e WHERE e.networkParticipantId = n.Id) as entitlements," +
                        "(SELECT GROUP_CONCAT(DISTINCT (sm.submodule) SEPARATOR ', ') from Network.SubModuleEntitlement sme INNER JOIN Network.SubModule sm ON sme.submoduleId = sm.id " +
                        " WHERE sme.networkParticipantId in (SELECT n.Id as id FROM NetworkParticipant np WHERE np.Id = n.Id UNION SELECT n.globalParentId as id FROM NetworkParticipant np WHERE np.Id = n.Id AND n.globalParentId IS NOT NULL)) as subEntitlements ")
                        .FROM("NetworkParticipant n");
                JOIN(" Address a on a.networkParticipantId = n.Id and a.type = 'Primary' ");

                addNetworkParticipantQueryWhereClause(this, npSearchAtt);
                // Pagination is considered only when batchsize is non zero value
                if(npSearchAtt.getBatchSize() != null && npSearchAtt.getBatchSize() > 0) {
                    LIMIT(npSearchAtt.getBatchSize());
                    OFFSET(npSearchAtt.getOffSet() == null ? 0 : npSearchAtt.getOffSet());
                }
            }
        };

        if(npSearchAtt.getSortFieldNames() != null && !npSearchAtt.getSortFieldNames().isEmpty()) {
            List<String> dbColumnFieldNames = npSearchAtt.getSortFieldNames().stream()
                    .filter(Objects::nonNull)
                    .map(fieldName -> FIELD_COLUMN_NAMES_MAPPINGS.getOrDefault(fieldName, "n.name"))  // default the sort order to name
                    .collect(Collectors.toList());
            return DatabaseUtils.addSortFeatureAndGenerateSQLString(querySQL, dbColumnFieldNames, npSearchAtt.getSortOrder());
        }
        return querySQL.toString();
    }

}
