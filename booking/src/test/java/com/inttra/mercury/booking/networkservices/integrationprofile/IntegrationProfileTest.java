package com.inttra.mercury.booking.networkservices.integrationprofile;

import com.inttra.mercury.booking.networkservices.Status;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegrationProfileTest {

    @Test
    void testNoArgsConstructorAndSetters() {
        IntegrationProfile profile = new IntegrationProfile();
        profile.setIntegrationProfileId(1);
        profile.setNetworkParticipantId("NPID");
        profile.setName("TestName");
        profile.setIntegrationProtocolCode("CODE");
        profile.setIntegrationProfileAttributes(new ArrayList<>());
        profile.setStatus(Status.Active);
        profile.setCreatedBy("creator");
        profile.setCreatedDateUtc("2024-01-01T00:00:00Z");
        profile.setLastModifiedBy("modifier");
        profile.setLastModifiedByDateUtc("2024-01-02T00:00:00Z");
        profile.setVersion("v1");

        assertEquals(1, profile.getIntegrationProfileId());
        assertEquals("NPID", profile.getNetworkParticipantId());
        assertEquals("TestName", profile.getName());
        assertEquals("CODE", profile.getIntegrationProtocolCode());
        assertNotNull(profile.getIntegrationProfileAttributes());
        assertEquals(Status.Active, profile.getStatus());
        assertEquals("creator", profile.getCreatedBy());
        assertEquals("2024-01-01T00:00:00Z", profile.getCreatedDateUtc());
        assertEquals("modifier", profile.getLastModifiedBy());
        assertEquals("2024-01-02T00:00:00Z", profile.getLastModifiedByDateUtc());
        assertEquals("v1", profile.getVersion());
    }

    @Test
    void testAllArgsConstructor() {
        List<IntegrationProfileAttribute> attrs = new ArrayList<>();
        Map<String, Object> props = new HashMap<>();
        props.put("key", "value");
        IntegrationProfile profile = new IntegrationProfile(
                2, "NPID2", "Name2", "CODE2", attrs, Status.Inactive,
                "creator2", "2024-02-01T00:00:00Z", "modifier2", "2024-02-02T00:00:00Z", "v2", props
        );
        assertEquals(2, profile.getIntegrationProfileId());
        assertEquals("NPID2", profile.getNetworkParticipantId());
        assertEquals("Name2", profile.getName());
        assertEquals("CODE2", profile.getIntegrationProtocolCode());
        assertEquals(attrs, profile.getIntegrationProfileAttributes());
        assertEquals(Status.Inactive, profile.getStatus());
        assertEquals("creator2", profile.getCreatedBy());
        assertEquals("2024-02-01T00:00:00Z", profile.getCreatedDateUtc());
        assertEquals("modifier2", profile.getLastModifiedBy());
        assertEquals("2024-02-02T00:00:00Z", profile.getLastModifiedByDateUtc());
        assertEquals("v2", profile.getVersion());
        assertEquals(props, profile.getAdditionalProperties());
    }

    @Test
    void testBuilder() {
        IntegrationProfile profile = IntegrationProfile.builder()
                .integrationProfileId(3)
                .networkParticipantId("NPID3")
                .name("Name3")
                .integrationProtocolCode("CODE3")
                .integrationProfileAttributes(null)
                .status(Status.Active)
                .createdBy("creator3")
                .createdDateUtc("2024-03-01T00:00:00Z")
                .lastModifiedBy("modifier3")
                .lastModifiedByDateUtc("2024-03-02T00:00:00Z")
                .version("v3")
                .build();
        assertEquals(3, profile.getIntegrationProfileId());
        assertEquals("NPID3", profile.getNetworkParticipantId());
        assertEquals("Name3", profile.getName());
        assertEquals("CODE3", profile.getIntegrationProtocolCode());
        assertNull(profile.getIntegrationProfileAttributes());
        assertEquals(Status.Active, profile.getStatus());
        assertEquals("creator3", profile.getCreatedBy());
        assertEquals("2024-03-01T00:00:00Z", profile.getCreatedDateUtc());
        assertEquals("modifier3", profile.getLastModifiedBy());
        assertEquals("2024-03-02T00:00:00Z", profile.getLastModifiedByDateUtc());
        assertEquals("v3", profile.getVersion());
    }

    @Test
    void testAdditionalProperties() {
        IntegrationProfile profile = new IntegrationProfile();
        assertTrue(profile.getAdditionalProperties().isEmpty());
        profile.setAdditionalProperty("foo", 123);
        assertEquals(123, profile.getAdditionalProperties().get("foo"));
        Map<String, Object> map = new HashMap<>();
        map.put("bar", "baz");
        profile.setAdditionalProperties(map);
        assertEquals("baz", profile.getAdditionalProperties().get("bar"));
    }

    @Test
    void testEqualsAndHashCode() {
        IntegrationProfile p1 = IntegrationProfile.builder().integrationProfileId(1).build();
        IntegrationProfile p2 = IntegrationProfile.builder().integrationProfileId(1).build();
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    void testToString() {
        IntegrationProfile profile = IntegrationProfile.builder().integrationProfileId(42).build();
        String str = profile.toString();
        assertTrue(str.contains("integrationProfileId=42"));
    }
}