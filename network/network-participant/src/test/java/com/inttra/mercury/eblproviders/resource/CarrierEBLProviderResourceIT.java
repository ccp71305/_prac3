package com.inttra.mercury.eblproviders.resource;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.util.List;

@Category(IntegrationTest.class)
public class CarrierEBLProviderResourceIT extends NetworkParticipantIntegrationTestBase {

    static CarrierEBLProviderResource instance;

    @BeforeClass
    public static void before() {
        instance = getInstance(CarrierEBLProviderResource.class);
    }

    /**
     * Happy path: get carrier eBL provider info for valid participant
     */
    @Test
    public void testFindCarrierEblProviderInfo() {
        // 120L is a valid carrierNetworkParticipantId in test data
        List<CarrierEblProviderInfo> result = instance.findCarrierEblProviderInfo(120L);
        assertNotNull(result);
        assertEquals(1, result.size());
        CarrierEblProviderInfo info = result.get(0);
        assertNotNull(info);
        // carrierScac may be null or set by your test DB, skip if not available
        assertNotNull(info.getEblProviders());
        assertEquals(1, info.getEblProviders().size());
        var provider = info.getEblProviders().get(0);
        assertEquals("WaveBL", provider.getName());
        assertEquals("WL", provider.getInttraCode());
        assertEquals("DCSA-WL", provider.getDcsaCode());
        // PreferredEblCodeType may be INTTRA or DCSA depending on your schema, skip if not set in test data
    }

    /**
     * Negative path: get carrier eBL provider info for invalid participant
     */
    @Test(expected = WebApplicationException.class)
    public void testFindCarrierEblProviderInfoNotFound() {
        // -999L assumed to be invalid
        instance.findCarrierEblProviderInfo(-999L);
    }

    // Additional happy path: get carrier eBL provider info for another valid participant
    @Test
    public void testFindCarrierEblProviderInfo_AnotherValid() {
        // 124L is another valid carrierNetworkParticipantId in test data
        List<CarrierEblProviderInfo> result = instance.findCarrierEblProviderInfo(124L);
        assertNotNull(result);
        assertEquals(1, result.size());
        CarrierEblProviderInfo info = result.get(0);
        assertNotNull(info);
        assertNotNull(info.getEblProviders());
        assertEquals(1, info.getEblProviders().size());
        var provider = info.getEblProviders().get(0);
        assertEquals("IQAX", provider.getName());
        assertEquals("IQ", provider.getInttraCode());
        assertEquals("DCSA-IQ", provider.getDcsaCode());
    }

    
    @Test
    public void testFindCarrierEblProviderInfo_NullId() {
        try {
            instance.findCarrierEblProviderInfo(null);
            fail("Expected WebApplicationException for null carrierNetworkParticipantId");
        } catch (WebApplicationException e) {
            assertEquals(400, e.getResponse().getStatus());
        }
    }
}
