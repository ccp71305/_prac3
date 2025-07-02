package com.inttra.mercury.oceanschedules.client.external.neptune;

import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.client.external.neptune.model.request.NeptuneRequest;
import com.inttra.mercury.oceanschedules.client.external.neptune.model.request.NeptuneRequestValues;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NeptunePortpairBuilder implements PortPairRequestBuilder {
    public static final String NEPTUNE = "neptune";

    @Override
    public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {
        Map<String, Object> requestPayload = new HashMap<>();
        NeptuneRequestValues values = new NeptuneRequestValues();
        values.setMode("portpair");
        values.setOrigin(portPair.getLoadPortUnCode());
        values.setDelivery(portPair.getDestinationPortUnCode());
        values.setType("");
        values.setService("");
        values.setVessel("");
        NeptuneRequest neptuneRequest = new NeptuneRequest();
        neptuneRequest.setValues(values);
        requestPayload.put(NEPTUNE, neptuneRequest);
        return requestPayload;
    }

    @Override
    public List<String> getScacs() {
        return List.of("NPDT");
    }

    @Override
    public String buildJsonRequestFromPortPair(PortPair portPair) {
        Map<String, Object> request = buildRequestFromPortPair(portPair);


        return (request == null && request.get(NEPTUNE) != null)
                ? null
                : SharedUtil.toJsonString(request.get(NEPTUNE));
    }
}
