package com.inttra.mercury.oceanschedules.client.external;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedUtil;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PortPairBuilderFactoryTest {
    private PortPairBuilderFactory factory;
    private final PortPairRequestBuilder builder1 = new PortPairRequestBuilder() {
        @Override
        public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {
            Map<String, Object> request = new HashMap<>();
            request.put("FLD-1", "VAL-1");
            request.put("FLD-2", "VAL-2");
            return request;
        }

        @Override
        public List<String> getScacs() {
            return List.of("SCAC-1", "SCAC-2");
        }

        @Override
        public String buildJsonRequestFromPortPair(PortPair portPair) {
            return SharedUtil.toJsonString(buildRequestFromPortPair(portPair));
        }
    };
    private final PortPairRequestBuilder builder2 = new PortPairRequestBuilder() {
        @Override
        public Map<String, Object> buildRequestFromPortPair(PortPair portPair) {
            Map<String, Object> request = new HashMap<>();
            request.put("FLD-3", "VAL-3");
            request.put("FLD-4", "VAL-4");
            return request;
        }

        @Override
        public List<String> getScacs() {
            return List.of("SCAC-3", "SCAC-4");
        }

        @Override
        public String buildJsonRequestFromPortPair(PortPair portPair) {
            return SharedUtil.toJsonString(buildRequestFromPortPair(portPair));
        }
    };

    @Before
    public void setup() {
        factory = new PortPairBuilderFactory(getPortPairRequestBuilders());
    }
    @Test
    public void getValidBuilder() {
        PortPairRequestBuilder builder = factory.getBuilder("SCAC-1");
        assertEquals(builder, builder1);
    }

    @Test
    public void getInvalidBuilder() {
        PortPairRequestBuilder builder = factory.getBuilder("SCAC-10");
        assertNull(builder);
    }

    @Test
    public void getNullBuilder() {
        PortPairRequestBuilder builder = factory.getBuilder(null);
        assertNull(builder);
    }

    @Test
    public void getValidScac() {
        assertTrue(factory.containsScac("SCAC-3"));
    }

    @Test
    public void getInvalidScac() {
        assertFalse(factory.containsScac("SCAC-30"));
    }

    @Test
    public void getNullScac() {
        assertFalse(factory.containsScac(null));
    }

    private Set<PortPairRequestBuilder> getPortPairRequestBuilders() {
        return Set.of(builder1, builder2);
    }
}