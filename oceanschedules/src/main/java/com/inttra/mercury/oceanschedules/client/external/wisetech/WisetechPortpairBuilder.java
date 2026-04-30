package com.inttra.mercury.oceanschedules.client.external.wisetech;

import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WisetechPortpairBuilder implements PortPairRequestBuilder {
    @Override
    public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {

        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put("LoadPort", portPair.getLoadPortUnCode());
        requestPayload.put("DischargePort", portPair.getDestinationPortUnCode());
        return requestPayload;
    }

    @Override
    public List<String> getScacs() {
        return List.of("OOLU", "ECUW", "WAIC", "NAQA", "WECC", "NCLU", "SMLM", "LMCU", "BGFU", "GETU", "TRBR", "SLSD", "SMLU", "SBLF", "MAEU");
    }

    @Override
    public String buildJsonRequestFromPortPair(PortPair portPair) {
        Map<String, Object> request = buildRequestFromPortPair(portPair);
        return (request == null)
                ? null
                : SharedUtil.toJsonString(request);
    }
}

