package com.inttra.mercury.rates.spot.clients;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.networkservices.participant.model.ParticipantIdentifier;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskSpotRatesClient;

public class SpotRatesClientFactoryTest {
    private final static String TEST_CARRIER_SCAC = "SCAC";
    private final NetworkParticipant networkParticipant =  createNetworkParticipant(TEST_CARRIER_SCAC);

    private NetworkParticipantClient networkParticipantClient;

    private MaerskSpotRatesClient maerskSpotRatesClient;

    private SpotRatesClientFactory spotRatesClientFactory;


    @BeforeEach
    public void setUp() throws Exception {
        networkParticipantClient = mock(NetworkParticipantClient.class);
        maerskSpotRatesClient = mock(MaerskSpotRatesClient.class);
        when(maerskSpotRatesClient.getScacs()).thenReturn(Collections.singleton(TEST_CARRIER_SCAC));
        when(networkParticipantClient.getByScacCode(ArgumentMatchers.eq(TEST_CARRIER_SCAC))).thenReturn(networkParticipant);
        spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
    }

    @Test
    public void factoryWithoutScacsGetSpotRatesClientFromScac() {
        when(maerskSpotRatesClient.getScacs()).thenReturn(null);
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        SpotRatesClient actualValue = spotRatesClientFactory.getSpotRatesClientFromScac(TEST_CARRIER_SCAC);
        assertNull(actualValue);
    }

    @Test
    public void factoryWithoutScacsGetNetworkParticipantsWithSpotRates() {
        when(maerskSpotRatesClient.getScacs()).thenReturn(null);
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        Collection<NetworkParticipant> actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRates();
        assertTrue(actualValue.isEmpty());
    }

    @Test
    public void factoryWithoutScacsGetNetworkParticipantsWithSpotRatesByScac() {
        when(maerskSpotRatesClient.getScacs()).thenReturn(null);
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        NetworkParticipant actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRatesByScac(TEST_CARRIER_SCAC);
        assertNull(actualValue);
    }

    @Test
    public void factoryWithInvalidScacsGetSpotRatesClientFromScac() {
        when(maerskSpotRatesClient.getScacs()).thenReturn(Collections.singleton(TEST_CARRIER_SCAC));
        when(networkParticipantClient.getByScacCode(ArgumentMatchers.eq(TEST_CARRIER_SCAC))).thenReturn(null);
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        SpotRatesClient actualValue = spotRatesClientFactory.getSpotRatesClientFromScac(TEST_CARRIER_SCAC);
        assertNull(actualValue);
    }

    @Test
    public void factoryWithInvalidScacsGetNetworkParticipantsWithSpotRates() {
        when(maerskSpotRatesClient.getScacs()).thenReturn(Collections.singleton(TEST_CARRIER_SCAC));
        when(networkParticipantClient.getByScacCode(ArgumentMatchers.eq(TEST_CARRIER_SCAC))).thenReturn(null);
        SpotRatesClientFactory spotRatesClientFactory = new SpotRatesClientFactory(networkParticipantClient, maerskSpotRatesClient);
        Collection<NetworkParticipant> actualValue = spotRatesClientFactory.getNetworkParticipantsWithSpotRates();
        assertTrue(actualValue.isEmpty());
    }

    @Test
    public void factoryWithInvalidScacsGetNetworkParticipantsWithSpotRatesByScac() {
        when(maerskSpotRatesClient.getScacs()).thenReturn(Collections.singleton(TEST_CARRIER_SCAC));
        when(networkParticipantClient.getByScacCode(ArgumentMatchers.eq(TEST_CARRIER_SCAC))).thenReturn(null);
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