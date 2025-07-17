package com.inttra.mercury.oceanschedules.client.external.evergreen;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class EvergreenPortPairBuilder implements PortPairRequestBuilder {

    public static final String PLACEOFRECEIPT = "placeOfReceipt";
    public static final String PLACEOFDELIVERY = "placeOfDelivery";

    @Override
    public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {

        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put(PLACEOFRECEIPT, portPair.getLoadPortUnCode());
        requestPayload.put(PLACEOFDELIVERY, portPair.getDestinationPortUnCode());
        return requestPayload;
    }

    @Override
    public List<String> getScacs() {
        //TODO Fetch from config
        return List.of("EGLV");
    }

    @Override
    public String buildJsonRequestFromPortPair(PortPair portPair) {
        Map<String, Object> request = buildRequestFromPortPair(portPair);
        return (request == null)
                ? null
                : SharedUtil.toJsonString(request);
    }
}

