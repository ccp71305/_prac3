package com.inttra.mercury.oceanschedules.client.external.marfret;

import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MarfretPortpairBuilder implements PortPairRequestBuilder {
    @Override
    public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {

        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put("originPort", portPair.getLoadPortUnCode());
        requestPayload.put("destinationPort", portPair.getDestinationPortUnCode());
        requestPayload.put("scac", "MFUS");
        requestPayload.put("weeksOut", "6");
        return requestPayload;
    }

    @Override
    public List<String> getScacs() {
        //TODO Fetch from config
        return List.of("MFUS");
    }

    @Override
    public String buildJsonRequestFromPortPair(PortPair portPair) {
        Map<String, Object> request = buildRequestFromPortPair(portPair);
        return (request == null)
                ? null
                : SharedUtil.toJsonString(request);
    }
}

