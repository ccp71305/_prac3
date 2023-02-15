package com.inttra.mercury.oceanschedules.client.external;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;

import javax.ws.rs.core.MultivaluedMap;
import java.util.List;

public interface PortPairRequestBuilder {
    public MultivaluedMap<String, Object> buildRequestFromPortPair(PortPair portPair);
    public List<String> getScacs();

    public String buildJsonRequestFromPortPair(PortPair portPair);
}
