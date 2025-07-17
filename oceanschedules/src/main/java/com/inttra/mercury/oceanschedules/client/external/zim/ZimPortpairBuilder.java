package com.inttra.mercury.oceanschedules.client.external.zim;

import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ZimPortpairBuilder implements PortPairRequestBuilder {
    @Override
    public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {

        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put("originCode", portPair.getLoadPortUnCode());
        requestPayload.put("destCode", portPair.getDestinationPortUnCode());
        return requestPayload;
    }

    @Override
    public List<String> getScacs() {
        //TODO Fetch from config
        return List.of("ZIMU");
    }

    @Override
    public String buildJsonRequestFromPortPair(PortPair portPair) {
        Map<String, Object> request = buildRequestFromPortPair(portPair);
        return (request == null)
                ? null
                : SharedUtil.toJsonString(request);
    }
}
