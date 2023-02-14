package com.inttra.mercury.oceanschedules.client.external;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;

public interface PortPairRequestBuilder {
    public String buildRequestAsJson(PortPair portPair);
}
