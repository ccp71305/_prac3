package com.inttra.mercury.rates.spot.clients.maersk;

import static com.inttra.mercury.rates.SharedTestUtil.createCanonicalContainer;
import static com.inttra.mercury.rates.SharedTestUtil.createNetworkParticipant;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.mockito.internal.util.collections.Sets;

import com.inttra.mercury.rates.common.ExternalClient;
import com.inttra.mercury.rates.common.ExternalRequest;
import com.inttra.mercury.rates.config.ExternalServiceDefinition;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.spot.dynamodb.SpotRatesDao;
import com.inttra.mercury.rates.spot.mapping.ContainerMapper;
import com.inttra.mercury.rates.spot.mapping.MaerskRateMapper;
import com.inttra.mercury.rates.spot.model.Audit;
import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

public class MaerskSpotRatesClientTest {

    private MaerskRateMapper maerskRateMapper;

    private ExternalClient client;

    private ContainerMapper containerMapper;

    private SpotRatesDao spotRatesDao;

    private Audit audit;

    private Container container;

    ExternalRequest externalRequest;

    private Set<String> scacs = Sets.newSet("SCAC1", "SCAC2");

    @BeforeEach
    public void setUp() {
        maerskRateMapper = mock(MaerskRateMapper.class);
        client = mock(ExternalClient.class);
        containerMapper = mock(ContainerMapper.class);
        spotRatesDao = mock(SpotRatesDao.class);
        audit = mock(Audit.class);
        container = mock(Container.class);
        externalRequest = mock(ExternalRequest.class);
        when(client.createRequest(Mockito.any())).thenReturn(externalRequest);
    }
    @Test
    public void nullHeader() {
        assertThrows(IllegalArgumentException.class, () -> {
            ExternalServiceDefinition spotRatesDefinition = createExternalServiceDefinition();
            spotRatesDefinition.setHeaders(null);
            MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(spotRatesDefinition, maerskRateMapper, client, containerMapper, spotRatesDao);
        });
    }
    @Test
    public void withHeaderNullKey() {
        assertThrows(IllegalArgumentException.class, () -> {
            Map<String, String> map = new HashMap<>();
            map.put(null, "value");
            ExternalServiceDefinition spotRatesDefinition = createExternalServiceDefinition();
            spotRatesDefinition.setHeaders(map);
            MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(spotRatesDefinition, maerskRateMapper, client, containerMapper, spotRatesDao);
        });
    }
    @Test
    public void withHeaderNullValue() {
        assertThrows(IllegalArgumentException.class, () -> {
            Map<String, String> map = new HashMap<>();
            map.put("key", null);
            ExternalServiceDefinition spotRatesDefinition = createExternalServiceDefinition();
            spotRatesDefinition.setHeaders(map);
            MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(spotRatesDefinition, maerskRateMapper, client, containerMapper, spotRatesDao);
        });
    }

    @Test
    public void getScacs() {
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        assertEquals(scacs, maerskSpotRatesClient.getScacs());
    }

    @Test
    public void nullServiceUrl() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = "2020-01-01";
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Set<Container> containers = Sets.newSet(container);
        ExternalServiceDefinition spotRatesDefinition = createExternalServiceDefinition();
        spotRatesDefinition.setUri(null);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(spotRatesDefinition, maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
        assertNull(actualSpotRates);
    }

    @Test
    public void emptyServiceUrl() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = "2020-01-01";
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Set<Container> containers = Sets.newSet(container);
        ExternalServiceDefinition spotRatesDefinition = createExternalServiceDefinition();
        spotRatesDefinition.setUri("");
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(spotRatesDefinition, maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
        assertNull(actualSpotRates);
    }

    @Test
    public void nullDepartureDate() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = null;
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Set<Container> containers = Sets.newSet(container);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
        assertNull(actualSpotRates);
    }

    @Test
    public void emptyDepartureDate() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = "";
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Set<Container> containers = Sets.newSet(container);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
        assertNull(actualSpotRates);
    }

    @Test
    public void nullParameters() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = "2020-01-01";
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Set<Container> containers = Sets.newSet(container);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, null, null, null, null);
        verify(externalRequest, times(1)).apply(Mockito.any(),Mockito.isNull(),Mockito.any(),Mockito.anyInt(),Mockito.any(GenericType.class));
    }

    @Test
    public void onlyDestinationParameters() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = "2020-01-01";
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Set<Container> containers = Sets.newSet(container);
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("destinationUnLocCode", destinationUnloc);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, null, null, destinationUnloc, language);
        verify(externalRequest, times(1)).apply(Mockito.any(), Mockito.any(),Mockito.any(),Mockito.anyInt(),Mockito.any(GenericType.class));
    }

    @Test
    public void onlyLocationParameters() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = "2020-01-01";
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Set<Container> containers = Sets.newSet(container);
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("destinationUnLocCode", destinationUnloc);
        params.add("originUnLocCode", originUnloc);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, null, originUnloc, destinationUnloc, language);
        verify(externalRequest, times(1)).apply(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyInt(),Mockito.any(GenericType.class));
    }

    @Test
    public void allParameters() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = "2020-01-01";
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Container container = createCanonicalContainer(1,"A");
        Set<Container> containers = Sets.newSet(container);

        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("containers", container.getCount() + "x" + container.getIsoCode());
        params.add("includeContainerInfo", "true");
        params.add("destinationUnLocCode", destinationUnloc);
        params.add("originUnLocCode", originUnloc);

        when(containerMapper.getContainerNameFromIsoType(ArgumentMatchers.eq(container.getIsoCode()))).thenReturn(container.getIsoCode());
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
        verify(externalRequest, times(1)).apply(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyInt(),Mockito.any(GenericType.class));
        verify(maerskRateMapper,times(1)).map(Mockito.any(), ArgumentMatchers.eq(language));
        verify(spotRatesDao,times(0)).saveSpotRates(Mockito.any(), ArgumentMatchers.eq(audit), Mockito.any(), Mockito.any(SpotRates.class));
    }

    @Test
    public void nullResponse() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = "2020-01-01";
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Container container = createCanonicalContainer(1,"A");
        Set<Container> containers = Sets.newSet(container);

        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.add("containers", container.getCount() + "x" + container.getIsoCode());
        params.add("includeContainerInfo", "true");
        params.add("destinationUnLocCode", destinationUnloc);
        params.add("originUnLocCode", originUnloc);

        when(containerMapper.getContainerNameFromIsoType(ArgumentMatchers.eq(container.getIsoCode()))).thenReturn(container.getIsoCode());
          when(externalRequest.apply(Mockito.any(), ArgumentMatchers.eq(params),Mockito.any(),Mockito.anyInt(),Mockito.any(GenericType.class))).thenReturn(null);
        when(maerskRateMapper.map(Mockito.isNull(), ArgumentMatchers.eq(language))).thenReturn(null);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
        verify(spotRatesDao,times(0)).saveSpotRates(Mockito.any(), ArgumentMatchers.eq(audit), Mockito.any(), Mockito.any(SpotRates.class));
    }
    @Test
    public void failedRequest() {
        assertThrows(WebApplicationException.class, () -> {
            NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
            String departureDate = "2020-01-01";
            String originUnloc = "USNYC";
            String destinationUnloc = "AUMEL";
            String language = "en";
            Container container = createCanonicalContainer(1,"A");
            Set<Container> containers = Sets.newSet(container);

            MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
            params.add("containers", container.getCount() + "x" + container.getIsoCode());
            params.add("includeContainerInfo", "true");
            params.add("destinationUnLocCode", destinationUnloc);
            params.add("originUnLocCode", originUnloc);

            when(containerMapper.getContainerNameFromIsoType(ArgumentMatchers.eq(container.getIsoCode()))).thenReturn(container.getIsoCode());
            when(externalRequest.apply(Mockito.any(), ArgumentMatchers.eq(params),Mockito.any(),Mockito.anyInt(),Mockito.any(GenericType.class))).thenThrow(new WebApplicationException("mocked error"));
            MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
            SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
            verify(maerskRateMapper,times(0)).map(Mockito.any(), ArgumentMatchers.eq(language));
            verify(spotRatesDao,times(0)).saveSpotRates(Mockito.any(), ArgumentMatchers.eq(audit), Mockito.any(), Mockito.any(SpotRates.class));
        });
    }

    private ExternalServiceDefinition createExternalServiceDefinition() {
        ExternalServiceDefinition spotRatesDefinition = new ExternalServiceDefinition();
        spotRatesDefinition.setConnectTimeout(1);
        spotRatesDefinition.setReadTimeout(1);
        spotRatesDefinition.setMethod("GET");
        spotRatesDefinition.setHeaders(Map.of("hdr", "token"));
        spotRatesDefinition.setScacs(scacs);
        spotRatesDefinition.setUri("some address");
        return spotRatesDefinition;
    }
}