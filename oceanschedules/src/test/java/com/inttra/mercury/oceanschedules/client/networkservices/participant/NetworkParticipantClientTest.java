package com.inttra.mercury.oceanschedules.client.networkservices.participant;

import com.inttra.mercury.TestHelper;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.persistence.portpair.PortPairDao;
import com.inttra.mercury.oceanschedules.persistence.portpair.SchedulesProStagingDao;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.RootAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class NetworkParticipantClientTest {
    private TestHelper testHelper = new TestHelper();

    @Mock
    ServiceDefinition participantServiceDefinition;

    @Mock
    NetworkServiceClient networkServiceClient;

    OceanSchedulesConfig oceanSchedulesConfig = testHelper.createConfig();

    @Mock
    JestClient jestClient;

    @Mock
    PortPairDao portPairDao;

    @Mock
    SchedulesProStagingDao  schedulesProStagingDao;

    NetworkParticipantClient networkParticipantClient;
    List<NetworkParticipant> voCarriers;
    List<NetworkParticipant> nvoCarriers;

    @BeforeEach
    public void setUp() throws Exception {
        voCarriers = testHelper.createNetworkParticipantList();
        nvoCarriers = Collections.emptyList();
    }

    @Test
    public void testGetCarrierDataByScacCode_ValidScac() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        CarrierData result = networkParticipantClient.getCarrierDataByScacCode(TestHelper.MAEU);
        
        assertEquals(TestHelper.MAEU, result.getScacCode());
        assertEquals(TestHelper.MAEU_ID, result.getCarrierId());
    }

    @Test
    public void testGetCarrierDataByScacCode_NullScac() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        CarrierData result = networkParticipantClient.getCarrierDataByScacCode(null);
        
        assertEquals(null, result);
    }

    @Test
    public void testGetCarrierDataByScacCode_EmptyScac() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        CarrierData result = networkParticipantClient.getCarrierDataByScacCode("");
        
        assertEquals(null, result);
    }

    @Test
    public void testGetCarrierDataByScacCode_LowercaseScac() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        CarrierData result = networkParticipantClient.getCarrierDataByScacCode("maeu");
        
        assertEquals(TestHelper.MAEU, result.getScacCode());
        assertEquals(TestHelper.MAEU_ID, result.getCarrierId());
    }

    @Test
    public void testGetCarrierDataByCarrierId_ValidId() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        CarrierData result = networkParticipantClient.getCarrierDataByCarrierId(TestHelper.CMDU_ID);
        
        assertEquals(TestHelper.CMDU, result.getScacCode());
        assertEquals(TestHelper.CMDU_ID, result.getCarrierId());
    }

    @Test
    public void testGetCarrierDataByCarrierId_NullId() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        CarrierData result = networkParticipantClient.getCarrierDataByCarrierId(null);
        
        assertEquals(null, result);
    }

    @Test
    public void testGetCarrierDataByCarrierId_EmptyId() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        CarrierData result = networkParticipantClient.getCarrierDataByCarrierId("");
        
        assertEquals(null, result);
    }

    @Test
    public void testGetCarrierDataByScacs_ValidScacs() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        List<String> requestedScacs = Arrays.asList(TestHelper.MAEU, TestHelper.CMDU);
        List<CarrierData> result = networkParticipantClient.getCarrierDataByScacs(requestedScacs);
        
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(cd -> cd.getScacCode().equals(TestHelper.MAEU)));
        assertTrue(result.stream().anyMatch(cd -> cd.getScacCode().equals(TestHelper.CMDU)));
    }

    @Test
    public void testGetCarrierDataByScacs_EmptyList() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        List<CarrierData> result = networkParticipantClient.getCarrierDataByScacs(Collections.emptyList());
        
        assertEquals(0, result.size());
    }

    @Test
    public void testGetCarrierDataByScacs_NullList() throws Exception {
        setupMocksForOsCarrierData();
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        
        List<CarrierData> result = networkParticipantClient.getCarrierDataByScacs(null);
        
        assertEquals(0, result.size());
    }

    @Test
    public void testGetOsCarrierData_NetworkServiceReturnsEmpty() throws Exception {
        SearchResult searchResult = org.mockito.Mockito.mock(SearchResult.class);
        TermsAggregation aggregateTerm = new TermsAggregation("scac", new com.google.gson.JsonObject());
        RootAggregation aggregations = org.mockito.Mockito.mock(RootAggregation.class);
        
        TermsAggregation.Entry entry1 = new TermsAggregation("test", new com.google.gson.JsonObject()).new Entry(new com.google.gson.JsonObject(), TestHelper.MAEU, 0L);
        List<TermsAggregation.Entry> buckets = Arrays.asList(entry1);
        java.lang.reflect.Field bucketsField = TermsAggregation.class.getDeclaredField("buckets");
        bucketsField.setAccessible(true);
        bucketsField.set(aggregateTerm, buckets);
        
        Set<String> emptyCarriers = Set.of();
        lenient().when(portPairDao.getScacsFromPortpair()).thenReturn(emptyCarriers);
        lenient().when(schedulesProStagingDao.getExistingAPICarrierScacCodes(any(Set.class))).thenReturn(emptyCarriers);
        lenient().when(networkServiceClient.get(nullable(String.class), any(MultivaluedHashMap.class), any(GenericType.class))).thenReturn(Collections.emptyList(), Collections.emptyList());
        lenient().when(jestClient.execute(any(Search.class))).thenReturn(searchResult);
        lenient().when(searchResult.isSucceeded()).thenReturn(true, true);
        lenient().when(searchResult.getAggregations()).thenReturn(aggregations);
        lenient().when(aggregations.getTermsAggregation(anyString())).thenReturn(aggregateTerm);
        
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient, portPairDao, schedulesProStagingDao);
        List<CarrierData> osCarriers = networkParticipantClient.getOsCarrierData();
        
        assertEquals(0, osCarriers.size());
    }

    private void setupMocksForOsCarrierData() throws Exception {
        SearchResult searchResult = org.mockito.Mockito.mock(SearchResult.class);
        TermsAggregation aggregateTerm = new TermsAggregation("scac", new com.google.gson.JsonObject());
        RootAggregation aggregations = org.mockito.Mockito.mock(RootAggregation.class);
        
        // Mock ES carriers (2 EDI carriers: MAEU, CMDU) - using SCAC codes as keys
        TermsAggregation.Entry entry1 = new TermsAggregation("test", new com.google.gson.JsonObject()).new Entry(new com.google.gson.JsonObject(), TestHelper.MAEU, 0L);
        TermsAggregation.Entry entry2 = new TermsAggregation("test", new com.google.gson.JsonObject()).new Entry(new com.google.gson.JsonObject(), TestHelper.CMDU, 0L);
        List<TermsAggregation.Entry> buckets = Arrays.asList(entry1, entry2);
        java.lang.reflect.Field bucketsField = TermsAggregation.class.getDeclaredField("buckets");
        bucketsField.setAccessible(true);
        bucketsField.set(aggregateTerm, buckets);
        
        // Mock API carriers (3 carriers: APLU, SUDU, CMDU)
        Set<String> apiCarriers = Set.of("APLU", "SUDU", "CMDU");
        lenient().when(portPairDao.getScacsFromPortpair()).thenReturn(apiCarriers);
        lenient().when(schedulesProStagingDao.getExistingAPICarrierScacCodes(any(Set.class))).thenReturn(apiCarriers);
        lenient().when(networkServiceClient.get(nullable(String.class), any(MultivaluedHashMap.class), any(GenericType.class))).thenReturn(voCarriers, voCarriers);
        lenient().when(jestClient.execute(any(Search.class))).thenReturn(searchResult);
        lenient().when(searchResult.isSucceeded()).thenReturn(true, true);
        lenient().when(searchResult.getErrorMessage()).thenReturn(null);
        lenient().when(searchResult.getAggregations()).thenReturn(aggregations);
        lenient().when(aggregations.getTermsAggregation(anyString())).thenReturn(aggregateTerm);
    }

}