package com.inttra.mercury.rates.spot.clients.maersk;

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
import com.inttra.mercury.rates.spot.model.maersk.Offers;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Test;
import org.mockito.internal.util.collections.Sets;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.inttra.mercury.rates.SharedTestUtil.createCanonicalContainer;
import static com.inttra.mercury.rates.SharedTestUtil.createNetworkParticipant;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MaerskSpotRatesClientTest {

    @Mocked
    private MaerskRateMapper maerskRateMapper;

    @Mocked
    private ExternalClient client;

    @Mocked
    private ContainerMapper containerMapper;

    @Mocked
    private SpotRatesDao spotRatesDao;


    private Set<String> scacs = Sets.newSet("SCAC1", "SCAC2");

    @Test(expected = IllegalArgumentException.class)
    public void nullHeader() {
        ExternalServiceDefinition spotRatesDefinition = createExternalServiceDefinition();
        spotRatesDefinition.setHeaders(null);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(spotRatesDefinition, maerskRateMapper, client, containerMapper, spotRatesDao);
    }

    @Test(expected = IllegalArgumentException.class)
    public void withHeaderNullKey() {
        Map<String, String> map = new HashMap<>();
        map.put(null, "value");
        ExternalServiceDefinition spotRatesDefinition = createExternalServiceDefinition();
        spotRatesDefinition.setHeaders(map);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(spotRatesDefinition, maerskRateMapper, client, containerMapper, spotRatesDao);
    }

    @Test(expected = IllegalArgumentException.class)
    public void withHeaderNullValue() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        ExternalServiceDefinition spotRatesDefinition = createExternalServiceDefinition();
        spotRatesDefinition.setHeaders(map);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(spotRatesDefinition, maerskRateMapper, client, containerMapper, spotRatesDao);
    }

    @Test
    public void getScacs() {
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        assertEquals(scacs, maerskSpotRatesClient.getScacs());
    }

    @Test
    public void nullServiceUrl(@Mocked Audit audit,
                               @Mocked Container container) {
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
    public void emptyServiceUrl(@Mocked Audit audit,
                               @Mocked Container container) {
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
    public void nullDepartureDate(@Mocked Audit audit,
                                @Mocked Container container) {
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
    public void emptyDepartureDate(@Mocked Audit audit,
                                   @Mocked Container container) {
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
    public void nullParameters(@Mocked Audit audit,
                               @Mocked Container container,
                               @Mocked ExternalRequest<Offers> externalRequest) {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        String departureDate = "2020-01-01";
        String originUnloc = "USNYC";
        String destinationUnloc = "AUMEL";
        String language = "en";
        Set<Container> containers = Sets.newSet(container);
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, null, null, null, null);
        new Verifications() {{
            externalRequest.apply(anyString, null, (MultivaluedMap<String, Object>)any, anyInt, (GenericType< Offers >)any);
        }};
    }

    @Test
    public void onlyDestinationParameters(@Mocked Audit audit,
                                          @Mocked Container container,
                                          @Mocked ExternalRequest<Offers> externalRequest) {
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
        new Verifications() {{
            externalRequest.apply(anyString, params, (MultivaluedMap<String, Object>)any, anyInt, (GenericType< Offers >)any);
        }};
    }

    @Test
    public void onlyLocationParameters(@Mocked Audit audit,
                                       @Mocked Container container,
                                       @Mocked ExternalRequest<Offers> externalRequest) {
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
        new Verifications() {{
            externalRequest.apply(anyString, params, (MultivaluedMap<String, Object>)any, anyInt, (GenericType< Offers >)any);
        }};
    }

    @Test
    public void allParameters(@Mocked Audit audit,
                              @Mocked ExternalRequest<Offers> externalRequest) {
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

        new Expectations() {{
            containerMapper.getContainerNameFromIsoType(container.getIsoCode()); result = container.getIsoCode();
        }};
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
        new Verifications() {{
            externalRequest.apply(anyString, params, (MultivaluedMap<String, Object>)any, anyInt, (GenericType< Offers >)any);
            maerskRateMapper.map((Offers)any, language);
            spotRatesDao.saveSpotRates(anyString, audit, anyString, (SpotRates)any);
        }};
    }

    @Test
    public void nullResponse(@Mocked Audit audit,
                             @Mocked ExternalRequest<Offers> externalRequest) {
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

        new Expectations() {{
            containerMapper.getContainerNameFromIsoType(container.getIsoCode()); result = container.getIsoCode();
            externalRequest.apply(anyString, (MultivaluedMap<String, String>)any, (MultivaluedMap<String, Object>)any, anyInt, (GenericType< Offers >)any); result = null;
            maerskRateMapper.map(null, language); result = null;
        }};
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
        new Verifications() {{
            spotRatesDao.saveSpotRates(anyString, audit, anyString, (SpotRates)any); times = 0;
        }};
    }

    @Test(expected = WebApplicationException.class)
    public void failedRequest(@Mocked Audit audit,
                              @Mocked ExternalRequest<Offers> externalRequest) {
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

        new Expectations() {{
            containerMapper.getContainerNameFromIsoType(container.getIsoCode()); result = container.getIsoCode();
            externalRequest.apply(anyString, (MultivaluedMap<String, String>)any, (MultivaluedMap<String, Object>)any, anyInt, (GenericType< Offers >)any); result = new WebApplicationException("mocked error");
        }};
        MaerskSpotRatesClient maerskSpotRatesClient = new MaerskSpotRatesClient(createExternalServiceDefinition(), maerskRateMapper, client, containerMapper, spotRatesDao);
        SpotRates actualSpotRates = maerskSpotRatesClient.getSpotRates(networkParticipant, audit, departureDate, containers, originUnloc, destinationUnloc, language);
        new Verifications() {{
            maerskRateMapper.map((Offers)any, language); times = 0;
            spotRatesDao.saveSpotRates(anyString, audit, anyString, (SpotRates)any); times = 0;
        }};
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