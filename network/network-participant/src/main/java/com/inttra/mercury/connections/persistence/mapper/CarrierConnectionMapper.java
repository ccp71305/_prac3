package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CarrierConnectionMapper {

    // Get Minimal NetworkParticipant Details
    @Select("SELECT np.Id, np.inttraCompanyId, np.globalId, np.name, np.name1, np.name2, np.registered, np.headquarter, " +
            " np.globalParentId, np.status, np.createdDate, np.createdBy, np.lastModifiedDate, np.lastModifiedBy FROM " +
            " Network.NetworkParticipant np WHERE " +
                // Exclude all the Networks Participants which has customer country as excluded countries.
                // And Connection Rules Enabled (if disabled all countries are applied)
            "     (NOT EXISTS " +
            "          ( SELECT 1 FROM ParticipantAttributes pa INNER JOIN Country c ON pa.name = 'CARRIER_CONNECTION_RULE_EXCLUDED_COUNTRY' " +
            "            AND c.Id = CAST(pa.value AS UNSIGNED) WHERE c.standardName = #{customerRegisteredCountry} " +
            "            AND np.Id = pa.networkParticipantId " +
            "            AND IFNULL(Network.udf_getNetworkParticipantAttribute(np.Id, 'REQUIRES_LOA'), 'true') = 'true' " +
            "           )" +
            "     ) " +
            "       AND " +
                // Filter out only Carriers
            "    EXISTS (SELECT 1 FROM NetworkFunction nf WHERE nf.networkParticipantId = np.Id AND nf.functionCode " +
            "           IN ('Carrier_VO', 'Carrier_NVO')" +
            "           ) ORDER BY 1")
    @Results(id = "MinimalNetworkParticipantResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "globalId", property = "globalId"),
            @Result(column = "name", property = "name"),
            @Result(column = "name1", property = "name1"),
            @Result(column = "name2", property = "name2"),
            @Result(column = "registered", property = "registered", javaType = Boolean.class),
            @Result(column = "globalParentId", property = "globalParentId"),
            @Result(column = "status", property = "status"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<NetworkParticipant> getAvailableCarriers(@Param("customerRegisteredCountry") String customerRegisteredCountry);
}
