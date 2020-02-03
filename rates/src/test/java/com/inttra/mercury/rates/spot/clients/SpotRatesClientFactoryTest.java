package com.inttra.mercury.rates.spot.clients;

import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.networkservices.participant.model.ParticipantIdentifier;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskSpotRatesClient;
import jersey.repackaged.com.google.common.collect.Sets;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SpotRatesClientFactoryTest {
    private final static String TEST_CARRIER_SCAC = "SCAC";
    private final NetworkParticipant networkParticipant =  createNetworkParticipant(TEST_CARRIER_SCAC);

    @Mocked
    private NetworkParticipantClient networkParticipantClient;

    @Mocked
    private MaerskSpotRatesClient maerskSpotRatesClient;

    private SpotRatesClientFactory spotRatesClientFactory;


    @Before
    public void setUp() throws Exception {
        new Expectations() {{
            maerskSpotRatesClient.getScacs(); result = Sets.newHashSet(TEST_CARRIER_SCAC);
            networkParticipantClient.getByScacCode(TEST_CARRIER_SCAC); result = networkParticipant;
        }};
        spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
    }

    @Test
    public void factoryWithoutScacsGetSpotRatesClientFromScac() {
        new Expectations() {{
            maerskSpotRatesClient.getScacs(); result = null;
        }};
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        SpotRatesClient actualValue = spotRatesClientFactory.getSpotRatesClientFromScac(TEST_CARRIER_SCAC);
        assertNull(actualValue);
    }

    @Test
    public void factoryWithoutScacsGetNetworkParticipantsWithSpotRates() {
        new Expectations() {{
            maerskSpotRatesClient.getScacs(); result = null;
        }};
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        Collection<NetworkParticipant> actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRates();
        assertTrue(actualValue.isEmpty());
    }

    @Test
    public void factoryWithoutScacsGetNetworkParticipantsWithSpotRatesByScac() {
        new Expectations() {{
            maerskSpotRatesClient.getScacs(); result = null;
        }};
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        NetworkParticipant actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(TEST_CARRIER_SCAC);
        assertNull(actualValue);
    }

    @Test
    public void factoryWithInvalidScacsGetSpotRatesClientFromScac() {
        new Expectations() {{
            maerskSpotRatesClient.getScacs(); result = Sets.newHashSet(TEST_CARRIER_SCAC);;
            networkParticipantClient.getByScacCode(TEST_CARRIER_SCAC); result = null;
        }};
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        SpotRatesClient actualValue = spotRatesClientFactory.getSpotRatesClientFromScac(TEST_CARRIER_SCAC);
        assertNull(actualValue);
    }

    @Test
    public void factoryWithInvalidScacsGetNetworkParticipantsWithSpotRates() {
        new Expectations() {{
            maerskSpotRatesClient.getScacs(); result = Sets.newHashSet(TEST_CARRIER_SCAC);;
            networkParticipantClient.getByScacCode(TEST_CARRIER_SCAC); result = null;
        }};
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        Collection<NetworkParticipant> actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRates();
        assertTrue(actualValue.isEmpty());
    }

    @Test
    public void factoryWithInvalidScacsGetNetworkParticipantsWithSpotRatesByScac() {
        new Expectations() {{
            maerskSpotRatesClient.getScacs(); result = Sets.newHashSet(TEST_CARRIER_SCAC);;
            networkParticipantClient.getByScacCode(TEST_CARRIER_SCAC); result = null;
        }};
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        NetworkParticipant actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(TEST_CARRIER_SCAC);
        assertNull(actualValue);
    }

    @Test
    public void getClientMatchingScac() {
        SpotRatesClient actualValue = spotRatesClientFactory.getSpotRatesClientFromScac(TEST_CARRIER_SCAC);
        assertEquals(maerskSpotRatesClient, actualValue);
    }

    @Test
    public void getClientUnknownScac() {
        SpotRatesClient actualValue = spotRatesClientFactory.getSpotRatesClientFromScac("APPLE");
        assertNull(actualValue);
    }

    @Test
    public void getNetworkParticipantsWithSpotRates() {
        Collection<NetworkParticipant> actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRates();
        for (NetworkParticipant actualNetworkParticipant : actualValue) {
            assertEquals(networkParticipant, actualNetworkParticipant);
        }
    }

    @Test
    public void getNetworkParticipantsWithSpotRatesByScac() {
        NetworkParticipant actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(TEST_CARRIER_SCAC);
        assertEquals(networkParticipant, actualValue);
    }

    @Test
    public void getNetworkParticipantsWithSpotRatesByScacWithInvalidScac() {
        NetworkParticipant actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac("APPLE");
        assertNull(actualValue);
    }

    private NetworkParticipant createNetworkParticipant(String scac) {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setScacCode(scac);
        networkParticipant.setId(scac.hashCode());
        networkParticipant.setInttraCompanyId(scac.hashCode());
        networkParticipant.setName(scac);
        List<ParticipantIdentifier> identifiers = Arrays.asList(new ParticipantIdentifier(), new ParticipantIdentifier());
        identifiers.get(0).setType("scacCode");
        identifiers.get(0).setValue(scac);
        identifiers.get(1).setType("inttraCompanyId");
        identifiers.get(1).setValue(String.valueOf(scac.hashCode()));
        networkParticipant.setIdentifier(identifiers);
        return networkParticipant;
    }
}