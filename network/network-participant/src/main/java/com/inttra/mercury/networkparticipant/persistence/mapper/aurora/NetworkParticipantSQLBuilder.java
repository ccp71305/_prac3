package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.List;

@Log
public class NetworkParticipantSQLBuilder {

    public static final String WILDCARD = "%";

    public String buildNetworkParticipantQuery(@Param("inttraCompanyId") final Integer inttraCompanyId,
                                               @Param("carrierId") final String carrierId,
                                               @Param("scacCode") final String scacCode,
                                               @Param("globalId") final String globalId,
                                               @Param("name") final String name,
                                               @Param("status") final String status,
                                               @Param("networkFunctions") final List<NetworkFunction> networkFunctions,
                                               @Param("globalParentId") final Integer globalParentId,
                                               final boolean includeInactive, @Param("matchExactName") final boolean matchExactName) {

        return new SQL() {
            {
                SELECT("n.Id, n.inttraCompanyId, n.globalId, n.name, n.name1, n.name2, n.registered,  n.headquarter, n.globalParentId, n.status, " +
                        "n.createdDate, n.createdBy, n.lastModifiedDate, n.lastModifiedBy ").FROM("NetworkParticipant n");

                //only 1 function code at a time coming in (Refer NetworkParticipantResource)
                if (networkFunctions != null && networkFunctions.size() > 0) {
                    String functionSubQuery = "";
                    for (NetworkFunction networkFunction : networkFunctions) {
                        functionSubQuery = functionSubQuery + " and functionCode='" + networkFunction.getFunctionCode() + "'";
                    }
                    JOIN ("NetworkFunction i on i.networkParticipantId = n.Id " + functionSubQuery) ;
                }

                if (!Strings.isNullOrEmpty(carrierId)) {
                    JOIN ("Identifier j on j.networkParticipantId = n.Id and j.type = 'carrierId' and j.value = '" + carrierId + "'");
                }

                if (!Strings.isNullOrEmpty(scacCode)) {
                    JOIN ("Identifier k on k.networkParticipantId = n.Id and k.type = 'scacCode' and k.value = '" + scacCode + "'");
                }

                if (inttraCompanyId != null) {
                    WHERE("n.inttraCompanyId = #{inttraCompanyId}");
                }

                if (!Strings.isNullOrEmpty(globalId)) {
                    WHERE("n.globalId = #{globalId}");
                }

                if (!Strings.isNullOrEmpty(name)) {
                    if(matchExactName) {
                        WHERE("n.name = #{name}");
                    }
                    else {
                        WHERE("n.name like #{name}");
                    }

                }

                if (!Strings.isNullOrEmpty(status)) {
                    WHERE("n.status = #{status}");
                }

                if (globalParentId != null) {
                    WHERE("n.globalParentId = #{globalParentId}");
                }

                WHERE("registered = 1");

            }
        }.toString();
    }



    public String buildIdentifierQuery(@Param("type") final String type,
                                               @Param("active") final String active,
                                               @Param("networkFunction") final String networkFunction){

        return new SQL() {
            {
                SELECT("i.NetworkParticipantId,i.value,i.`type`,np.name").FROM("Identifier i");

                //only 1 function code at a time coming in (Refer NetworkParticipantResource)
                if (StringUtils.isNotBlank(networkFunction)) {
                    JOIN ("NetworkFunction nf on nf.networkParticipantId = i.NetworkParticipantId and nf.functionCode = #{networkFunction} and  nf.active=1") ;
                }

                String activeSubQuery = "";
                if (StringUtils.isNotBlank(active) && "1".equalsIgnoreCase(active)) {
                    activeSubQuery = " and np.status='Active'" ;
                }
                JOIN ("NetworkParticipant np on np.Id = i.NetworkParticipantId" + activeSubQuery) ;

                WHERE("i.`type` =  #{type}");

            }
        }.toString();
    }


}
