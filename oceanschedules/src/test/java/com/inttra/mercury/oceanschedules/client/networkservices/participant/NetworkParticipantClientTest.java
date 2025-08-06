package com.inttra.mercury.oceanschedules.client.networkservices.participant;

import com.inttra.mercury.TestHelper;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.persistence.portpair.PortPairDao;
import com.inttra.mercury.oceanschedules.persistence.portpair.SchedulesProStagingDao;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.TermsAggregation;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.when;

public class NetworkParticipantClientTest {
    private TestHelper testHelper = new TestHelper();

    @Mocked
    ServiceDefinition participantServiceDefinition;

    @Mocked
    NetworkServiceClient networkServiceClient;

    OceanSchedulesConfig oceanSchedulesConfig = testHelper.createConfig();

    @Mocked
    JestClient jestClient;

    @Mocked
    PortPairDao portPairDao;

    @Mocked
    SchedulesProStagingDao  schedulesProStagingDao;

    NetworkParticipantClient networkParticipantClient;
    List<NetworkParticipant> voCarriers;
    List<NetworkParticipant> nvoCarriers;

    @Before
    public void setUp() throws Exception {
        voCarriers = testHelper.createNetworkParticipantList();
        nvoCarriers = Collections.emptyList();
    }

    @Test
    public void validGetOsCarrierData(@Mocked SearchResult searchResult,
                                      @Mocked TermsAggregation aggregateTerm) throws IOException {
        GenericType<List<NetworkParticipant>> PARTICIPANT_LIST_TYPE = new GenericType<List<NetworkParticipant>>() {};

        // mock ES carriers (2 EDI carriers)
        TermsAggregation.Entry entry1 = new TermsAggregation("test", null).new Entry(null, TestHelper.MAEU_ID, 0L);
        TermsAggregation.Entry entry2 = new TermsAggregation("test", null).new Entry(null, TestHelper.CMDU_ID, 0L);
        List<TermsAggregation.Entry> buckets = Arrays.asList(entry1, entry2);

        new Expectations() {{
            networkServiceClient.get(anyString, (MultivaluedHashMap<String, Object>) any, PARTICIPANT_LIST_TYPE); result = voCarriers;
            jestClient.execute((Search) any); result = searchResult;
            searchResult.isSucceeded(); result = true;
            searchResult.getAggregations().getTermsAggregation(anyString); result = aggregateTerm;
            aggregateTerm.getBuckets(); result = buckets;
        }};
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient,portPairDao,schedulesProStagingDao);
        List<CarrierData> osCarriers = networkParticipantClient.getOsCarrierData();
        // 4 out of 5 carriers are OS carreirs
        // 2 from ES, 3 from Config
        assertEquals(4, osCarriers.size());

        // MAEU carrier has EDI only
        CarrierData maeu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.MAEU)).findFirst().get();
        assertTrue(maeu.getOsDataSourceType().contains(SharedConstants.EDI));
        assertFalse(maeu.getOsDataSourceType().contains(SharedConstants.API));

        // SUDU carrier has API only
        CarrierData sudu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.SUDU)).findFirst().get();
        assertTrue(sudu.getOsDataSourceType().contains(SharedConstants.API));
        assertFalse(sudu.getOsDataSourceType().contains(SharedConstants.EDI));

        // APLU carrier has API only
        CarrierData aplu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.APLU)).findFirst().get();
        assertTrue(aplu.getOsDataSourceType().contains(SharedConstants.API));
        assertFalse(aplu.getOsDataSourceType().contains(SharedConstants.EDI));

        // CMDU carrier has both EDI and API connections
        CarrierData cmdu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.CMDU)).findFirst().get();
        assertTrue(cmdu.getOsDataSourceType().contains(SharedConstants.API));
        assertTrue(cmdu.getOsDataSourceType().contains(SharedConstants.EDI));

        // CA20 is not an OS carrier
        Optional<CarrierData> ca20 = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.CA20)).findFirst();
        assertFalse(ca20.isPresent());
    }

    @Test
    public void noAPIConfig(@Mocked SearchResult searchResult,
                            @Mocked TermsAggregation aggregateTerm) throws IOException {
        oceanSchedulesConfig.setExternalServiceDefinitions(null);
        GenericType<List<NetworkParticipant>> PARTICIPANT_LIST_TYPE = new GenericType<List<NetworkParticipant>>() {};

        // mock ES carriers (2 EDI carriers)
        TermsAggregation.Entry entry1 = new TermsAggregation("test", null).new Entry(null, TestHelper.MAEU_ID, 0L);
        TermsAggregation.Entry entry2 = new TermsAggregation("test", null).new Entry(null, TestHelper.CMDU_ID, 0L);
        List<TermsAggregation.Entry> buckets = Arrays.asList(entry1, entry2);

        new Expectations() {{
            networkServiceClient.get(anyString, (MultivaluedHashMap<String, Object>) any, PARTICIPANT_LIST_TYPE); result = voCarriers;
            jestClient.execute((Search) any); result = searchResult;
            searchResult.isSucceeded(); result = true;
            searchResult.getAggregations().getTermsAggregation(anyString); result = aggregateTerm;
            aggregateTerm.getBuckets(); result = buckets;
        }};
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient,portPairDao,schedulesProStagingDao);
        List<CarrierData> osCarriers = networkParticipantClient.getOsCarrierData();
        // 2 out of 5 carriers are OS carreirs
        // 2 from ES, 3 from Config
        assertEquals(2, osCarriers.size());

        // MAEU carrier has EDI only
        CarrierData maeu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.MAEU)).findFirst().get();
        assertTrue(maeu.getOsDataSourceType().contains(SharedConstants.EDI));
        assertFalse(maeu.getOsDataSourceType().contains(SharedConstants.API));

        // SUDU carrier has API only - null
        Optional<CarrierData> sudu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.SUDU)).findFirst();
        assertFalse(sudu.isPresent());

        // APLU carrier has API only - null
        Optional<CarrierData> aplu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.APLU)).findFirst();
        assertFalse(aplu.isPresent());

        // CMDU carrier has both EDI only
        CarrierData cmdu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.CMDU)).findFirst().get();
        assertTrue(cmdu.getOsDataSourceType().contains(SharedConstants.EDI));
        assertFalse(cmdu.getOsDataSourceType().contains(SharedConstants.API));

        // CA20 is not an OS carrier
        Optional<CarrierData> ca20 = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.CA20)).findFirst();
        assertFalse(ca20.isPresent());
    }

    @Test
    public void noEdiGetOsCarrierData(@Mocked SearchResult searchResult,
                                      @Mocked TermsAggregation aggregateTerm) throws IOException {
        GenericType<List<NetworkParticipant>> PARTICIPANT_LIST_TYPE = new GenericType<List<NetworkParticipant>>() {};

        new Expectations() {{
            networkServiceClient.get(anyString, (MultivaluedHashMap<String, Object>) any, PARTICIPANT_LIST_TYPE); result = voCarriers;
            jestClient.execute((Search) any); result = searchResult;
            searchResult.isSucceeded(); result = false;
        }};
        Set<String> apiCarriers = Set.of("MAEU","CMDU","APLU");
        new Expectations() {{
            portPairDao.getScacsFromPortpair(); result = apiCarriers;
        }};
        new Expectations() {{
            schedulesProStagingDao.getExistingAPICarrierScacCodes((Set<String>) withInstanceOf(Set.class)); result = apiCarriers;
        }};

        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient,portPairDao,schedulesProStagingDao);
        List<CarrierData> osCarriers = networkParticipantClient.getOsCarrierData();
        // 3 out of 5 carriers are OS carreirs
        // 0 from ES, 3 from Config
        assertEquals(3, osCarriers.size());

        // MAEU carrier has EDI only
        Optional<CarrierData> maeu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.MAEU)).findFirst();
        assertTrue(maeu.isPresent());

        // SUDU carrier has API only
        CarrierData sudu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.SUDU)).findFirst().get();
        assertTrue(sudu.getOsDataSourceType().contains(SharedConstants.API));
        assertFalse(sudu.getOsDataSourceType().contains(SharedConstants.EDI));

        // APLU carrier has API only
        CarrierData aplu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.APLU)).findFirst().get();
        assertTrue(aplu.getOsDataSourceType().contains(SharedConstants.API));
        assertFalse(aplu.getOsDataSourceType().contains(SharedConstants.EDI));

        // CMDU carrier has API only
        CarrierData cmdu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.CMDU)).findFirst().get();
        assertTrue(cmdu.getOsDataSourceType().contains(SharedConstants.API));
        assertFalse(cmdu.getOsDataSourceType().contains(SharedConstants.EDI));

        // CA20 is not an OS carrier
        Optional<CarrierData> ca20 = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase(TestHelper.CA20)).findFirst();
        assertFalse(ca20.isPresent());
    }

    @Test
    public void getCarrierDataByScacs(@Mocked SearchResult searchResult,
                                      @Mocked TermsAggregation aggregateTerm) throws IOException {
        GenericType<List<NetworkParticipant>> PARTICIPANT_LIST_TYPE = new GenericType<List<NetworkParticipant>>() {};

        // mock ES carriers (2 EDI carriers)
        TermsAggregation.Entry entry1 = new TermsAggregation("test", null).new Entry(null, TestHelper.MAEU_ID, 0L);
        TermsAggregation.Entry entry2 = new TermsAggregation("test", null).new Entry(null, TestHelper.CMDU_ID, 0L);
        List<TermsAggregation.Entry> buckets = Arrays.asList(entry1, entry2);

        new Expectations() {{
            networkServiceClient.get(anyString, (MultivaluedHashMap<String, Object>) any, PARTICIPANT_LIST_TYPE); result = voCarriers;
            jestClient.execute((Search) any); result = searchResult;
            searchResult.isSucceeded(); result = true;
            searchResult.getAggregations().getTermsAggregation(anyString); result = aggregateTerm;
            aggregateTerm.getBuckets(); result = buckets;
        }};
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient,portPairDao,schedulesProStagingDao);
        List<CarrierData> osCarriers = networkParticipantClient.getOsCarrierData();
        // 4 out of 5 carriers are OS carreirs
        // 2 from ES, 3 from Config
        List<String> scacCodes = Arrays.asList(TestHelper.CMDU, TestHelper.CA20);
        List<CarrierData> carrierDataList = networkParticipantClient.getCarrierDataByScacs(scacCodes);
        assertEquals(1, carrierDataList.size());
        assertEquals(TestHelper.CMDU, carrierDataList.get(0).getScacCode());
    }

}