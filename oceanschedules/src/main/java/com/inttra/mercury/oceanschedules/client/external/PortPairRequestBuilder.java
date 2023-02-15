package com.inttra.mercury.oceanschedules.client.external;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;

import java.util.List;
import java.util.Map;

public interface PortPairRequestBuilder {
    public Map<String, Object> buildRequestFromPortPair(PortPair portPair);
    public List<String> getScacs();

    public String buildJsonRequestFromPortPair(PortPair portPair);
}
