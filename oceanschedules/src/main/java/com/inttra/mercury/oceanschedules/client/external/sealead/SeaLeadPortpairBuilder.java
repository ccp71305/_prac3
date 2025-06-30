package com.inttra.mercury.oceanschedules.client.external.sealead;

import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class SeaLeadPortpairBuilder implements PortPairRequestBuilder {
    public static final String SEALEAD_FILTER = "$filter";
    @Override
    public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {

        StringBuilder filter = new StringBuilder(String.format("Originunloc eq '%s' and Destinationunloc eq '%s'",portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode()));
        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put(SEALEAD_FILTER, filter);
        return requestPayload;
    }

    @Override
    public List<String> getScacs() {
        //TODO Fetch from config
        return List.of("SJHH");
    }

    @Override
    public String buildJsonRequestFromPortPair(PortPair portPair) {
        Map<String, Object> request = buildRequestFromPortPair(portPair);
        return (request == null)
                ? null
                : SharedUtil.toJsonString(request);
    }
}