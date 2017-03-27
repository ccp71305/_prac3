package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

import java.util.HashMap;
import java.util.Map;

/**
 * Generate MyBatis Query Parameters
 */
public class IntegrationProfileMyBatisQueryBuilder implements IMyBatisQueryBuilder<IntegrationProfile> {

    //TODO: Extract namespace out separately

    // <select id="SelectNetworkParticipantById" from NetworkMapper.xml (MyBatis Configuration)
    private static String SELECT_BY_ID_QUERY = "com.inttra.mercury.model.networkparticipant.NetworkParticipantMapper.SelectNetworkParticipant";

    // <insert id="InsertIntoNetworkParticipant" from NetworkMapper.xml (MyBatis Configuration)
    private static String INSERT_INTO_NetworkParticipant = "com.inttra.mercury.model.networkparticipant.NetworkParticipantMapper.InsertIntoNetworkParticipant";

    // <update id="UpdateNetworkParticipant" from NetworkMapper.xml (MyBatis Configuration)
    private static String UPDATE_NetworkParticipant = "com.inttra.mercury.model.networkparticipant.NetworkParticipantMapper.UpdateNetworkParticipant";

    // <update id="UpdateNetworkParticipant" from NetworkMapper.xml (MyBatis Configuration)
    private static String DELETE_NetworkParticipant = "com.inttra.mercury.model.networkparticipant.NetworkParticipantMapper.DeleteNetworkParticipant";


    /**
     * {@inheritDoc}
     */
    @Override
    public String getSelectByPrimaryKeyQuery() {
        return SELECT_BY_ID_QUERY;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getInsertQuery() {
        return INSERT_INTO_NetworkParticipant;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getUpdateQuery() {
        return UPDATE_NetworkParticipant;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDeleteQuery() {
        return DELETE_NetworkParticipant;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPrimaryKey(IntegrationProfile networkParticipant) {
        return String.valueOf(networkParticipant.getIntegrationProfileId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getObjectMap(IntegrationProfile networkParticipant) {
        HashMap<String, Object> objectMap = new HashMap<String, Object>();
        objectMap.put("id", networkParticipant.getIntegrationProfileId());
        objectMap.put("name", networkParticipant.getName());
        return objectMap;
    }

}
