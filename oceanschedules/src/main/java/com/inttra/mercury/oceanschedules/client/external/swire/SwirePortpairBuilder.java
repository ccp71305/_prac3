package com.inttra.mercury.oceanschedules.client.external.swire;

import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.client.external.swire.model.request.SwireRequest;
import com.inttra.mercury.oceanschedules.client.external.swire.model.request.SwireRequestValues;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SwirePortpairBuilder implements PortPairRequestBuilder {
    @Override
    public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {
        Map<String, Object> requestPayload = new HashMap<>();
        SwireRequest swireRequest = new SwireRequest();
        SwireRequestValues swireRequestValues = new SwireRequestValues();
        swireRequestValues.setMode("portpair");
        swireRequestValues.setOrigin(portPair.getLoadPortUnCode());
        swireRequestValues.setDelivery(portPair.getDestinationPortUnCode());
        swireRequest.setValues(swireRequestValues);
        requestPayload.put("swire", swireRequest);
        return requestPayload;
    }

    @Override
    public List<String> getScacs() {
        return List.of("CHVW");
    }

    @Override
    public String buildJsonRequestFromPortPair(PortPair portPair) {
        Map<String, Object> request = buildRequestFromPortPair(portPair);


        return (request == null && request.get("swire") != null)
                ? null
                : SharedUtil.toJsonString(request.get("swire"));
    }
}
