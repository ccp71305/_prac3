package com.inttra.mercury.oceanschedules.client.external.hmm;

import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.client.external.hmm.model.HmmRequest;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HmmPortpairBuilder implements PortPairRequestBuilder {
    public static final String HMM = "hmm";

    @Override
    public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {
        Map<String, Object> requestPayload = new HashMap<>();
        HmmRequest hmmRequest = new HmmRequest();
        hmmRequest.setFromLocationCode(portPair.getLoadPortUnCode());
        hmmRequest.setReceiveTermCode("CY");
        hmmRequest.setToLocationCode(portPair.getDestinationPortUnCode());
        hmmRequest.setDeliveryTermCode("CY");
        requestPayload.put(HMM, hmmRequest);
        return requestPayload;
    }

    @Override
    public List<String> getScacs() {
        return List.of("HDMU");
    }

    @Override
    public String buildJsonRequestFromPortPair(PortPair portPair) {
        Map<String, Object> request = buildRequestFromPortPair(portPair);

        return (request == null && request.get(HMM) != null)
                ? null
                : SharedUtil.toJsonString(request.get(HMM));
    }
}
