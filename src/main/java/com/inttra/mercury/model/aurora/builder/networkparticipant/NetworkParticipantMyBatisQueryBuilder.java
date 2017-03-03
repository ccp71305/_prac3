package com.inttra.mercury.model.aurora.builder.networkparticipant;

import com.google.common.base.Strings;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Generate MyBatis Query Parameters
 */
public class NetworkParticipantMyBatisQueryBuilder implements IMyBatisQueryBuilder<NetworkParticipant> {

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
    public String getInsertQuery() { return INSERT_INTO_NetworkParticipant; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getUpdateQuery() { return UPDATE_NetworkParticipant; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDeleteQuery() { return DELETE_NetworkParticipant; }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPrimaryKey(NetworkParticipant networkParticipant) {
        return networkParticipant.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getObjectMap(NetworkParticipant networkParticipant) {
        HashMap<String, Object> objectMap = new HashMap<String, Object>();
        objectMap.put("id", networkParticipant.getId());
        objectMap.put("type", networkParticipant.getType());
        objectMap.put("globalId", networkParticipant.getGlobalId());
        objectMap.put("name", networkParticipant.getName());
        objectMap.put("name1", networkParticipant.getName1());
        objectMap.put("name2", networkParticipant.getName2());
        objectMap.put("status", networkParticipant.getStatus());
        objectMap.put("statusDateUtc", networkParticipant.getStatusDateUtc());
        objectMap.put("statusBy", networkParticipant.getStatusBy());
        objectMap.put("createdDateUtc", networkParticipant.getCreatedDateUtc());
        objectMap.put("createdBy", networkParticipant.getCreatedBy());
        objectMap.put("lastModifiedDateUtc", networkParticipant.getLastModifiedDateUtc());
        objectMap.put("lastModifiedBy", networkParticipant.getLastModifiedBy());
        objectMap.put("address_id", networkParticipant.getAddress().getId());
        objectMap.put("address_type", networkParticipant.getAddress().getType());
        objectMap.put("address_street1", networkParticipant.getAddress().getStreet1());
        objectMap.put("address_street2", networkParticipant.getAddress().getStreet2());
        objectMap.put("address_street3", networkParticipant.getAddress().getStreet3());
        objectMap.put("address_street4", networkParticipant.getAddress().getStreet4());
        objectMap.put("address_city", networkParticipant.getAddress().getCity());
        objectMap.put("address_subdivision", networkParticipant.getAddress().getSubdivision());
        objectMap.put("address_country", networkParticipant.getAddress().getCountry());
        objectMap.put("address_latitude", networkParticipant.getAddress().getLatitude());
        objectMap.put("address_longitude", networkParticipant.getAddress().getLongitude());
        objectMap.put("address_geoLocationId", networkParticipant.getAddress().getGeoLocationId());
        objectMap.put("address_url", networkParticipant.getAddress().getUrl());
        objectMap.put("address_createdDateUtc", networkParticipant.getAddress().getCreatedDateUtc());
        objectMap.put("address_createdBy", networkParticipant.getAddress().getCreatedBy());
        objectMap.put("address_lastModifiedDateUtc", networkParticipant.getAddress().getLastModifiedDateUtc());
        objectMap.put("address_lastModifiedBy", networkParticipant.getAddress().getLastModifiedBy());
        return objectMap;
    }

}
