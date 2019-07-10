package com.inttra.mercury.oceanschedules.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.S3Config;
import com.inttra.mercury.oceanschedules.config.ServiceDiscovery;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.util.s3.S3Service;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.TermsAggregation;
import io.searchbox.indices.DeleteIndex;
import lombok.extern.slf4j.Slf4j;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

@Slf4j
@RunWith(JMockit.class)
public class CarrierServiceTest {

    private static final String bucket = "bucket";
    private static final List<String> paths = Arrays.asList("staging/", "current/");
    private static final String purgePath = "purge/";
    private static final String ED_INDEX_NAME = "os";

    private CarrierService carrierService;

    @Mocked
    private NetworkParticipantClient networkParticipantClient;

    @Mocked
    private S3Service s3Service;

    @Mocked
    private JestClient jestClient;

    @Mocked
    private S3ObjectSummary s3ObjectSummary;

    private OceanSchedulesConfig oceanSchedulesConfig;
    private int objectCount = 20;

    @Before
    public void setUp() throws IOException {
        oceanSchedulesConfig = new OceanSchedulesConfig();
        oceanSchedulesConfig.setS3Config(createS3Config());
        oceanSchedulesConfig.setElasticSearchConfig(createEsConfig());
        oceanSchedulesConfig.setServiceDefinitions(createServiceDefinitions());
        oceanSchedulesConfig.setExternalServiceDefinitions(createExternalServiceDefinitions());
        oceanSchedulesConfig.setServiceDiscovery(createServiceDiscovery());

        carrierService = new CarrierService(networkParticipantClient, s3Service, oceanSchedulesConfig, jestClient);
    }

    /**
     * Test initialization of cached OS CarrierData Set
     */
    @Test
    public void testOsCarriers(@Mocked SearchResult searchResult,
                               @Mocked TermsAggregation aggregateTerm) throws IOException {
        // total of 5 carriers
        List<CarrierData> allCarriers = createCarrierDataList();

        // mock ES carriers (2 EDI carriers)
        TermsAggregation.Entry entry1 = new TermsAggregation("test", null).new Entry(null, "1", 0L);
        TermsAggregation.Entry entry2 = new TermsAggregation("test", null).new Entry(null, "2", 0L);
        List<TermsAggregation.Entry> buckets = Arrays.asList(entry1, entry2);

        new Expectations() {{
            networkParticipantClient.getAllCarrierData(); result = allCarriers;
            jestClient.execute((Search) any); result = searchResult;
            searchResult.isSucceeded(); result = true;
            searchResult.getAggregations().getTermsAggregation(anyString); result = aggregateTerm;
            aggregateTerm.getBuckets(); result = buckets;
        }};

        carrierService = new CarrierService(networkParticipantClient, s3Service, oceanSchedulesConfig, jestClient);
        List<CarrierData> osCarriers = carrierService.getCarriers();
        // 4 out of 5 carriers are OS carreirs
        assertEquals(4, osCarriers.size());

        // MAEU carrier has EDI only
        CarrierData maeu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase("MAEU")).findFirst().orElseGet(null);
        assertTrue(maeu.getOsDataSourceType().contains("EDI"));
        assertFalse(maeu.getOsDataSourceType().contains("API"));

        // SUDU carrier has API only
        CarrierData sudu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase("SUDU")).findFirst().get();
        assertTrue(sudu.getOsDataSourceType().contains("API"));
        assertFalse(sudu.getOsDataSourceType().contains("EDI"));

        // APLU carrier has API only
        CarrierData aplu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase("APLU")).findFirst().get();
        assertTrue(aplu.getOsDataSourceType().contains("API"));
        assertFalse(aplu.getOsDataSourceType().contains("EDI"));

        // CMDU carrier has both EDI and API connections
        CarrierData cmdu = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase("CMDU")).findFirst().get();
        assertTrue(cmdu.getOsDataSourceType().contains("API"));
        assertTrue(cmdu.getOsDataSourceType().contains("EDI"));

        // CA20 is not an OS carrier
        Optional<CarrierData> ca20 = osCarriers.stream().filter(carrierData -> carrierData.getScacCode().equalsIgnoreCase("CA20")).findFirst();
        assertFalse(ca20.isPresent());
    }


    /**
     * Test valid retrieval of carrier scacs from S3
     */
    @Test
    public void getCarrierScacCodesByEdiData() {
        List<String> resultPath1 = Arrays.asList("os/staging/SCAC1", "os/staging/SCAC2");
        List<String> resultPath2 = Arrays.asList("os/current/SCAC3", "os/current/SCAC2");
        new Expectations() {{
            s3Service.listSubFolders(bucket, anyString);
            returns(resultPath1, resultPath2);
        }};

        Set<String> scacs = carrierService.getCarrierScacCodesByEdiData();
        assertEquals(3, scacs.size());
        assertTrue(scacs.contains("SCAC1") && scacs.contains("SCAC2") && scacs.contains("SCAC3"));

    }

    /**
     * Test build index name
     */
    @Test
    public void testBuildIndexName() {
        String scac = "SCAC";
        String expectedValue = ED_INDEX_NAME + "-" + scac.toLowerCase() + "-*";
        String actualValue = Deencapsulation.invoke(carrierService,
                "buildIndexName",
                new Class<?>[]{String.class},
                scac);
        assertEquals(expectedValue, actualValue);
    }

    /**
     * Test valid Elastic Search Purge
     */
    @Test
    public void validElasticSearchPurge(@Mocked DeleteIndex indicesToDelete,
                                        @Mocked DeleteIndex.Builder builder,
                                        @Mocked JestResult deleteResult) throws IOException {
        String scac = "SCAC";
        new Expectations() {{
            builder.build();
            result = indicesToDelete;

            jestClient.execute(indicesToDelete);
            result = deleteResult;

            deleteResult.isSucceeded();
            result = true;
        }};
        String passString = Deencapsulation.getField(carrierService, "PURGE_ES_INDEX_SUCCESS");
        String expectedValue = String.format(passString);
        Map<String, String> purgeResult = carrierService.purgeElasticSearchData(scac);
        assertEquals(1, purgeResult.size());
        assertEquals(expectedValue, purgeResult.get( (String)purgeResult.keySet().toArray()[0]));

    }

    /**
     * Test failed Elastic Search Purge
     */
    @Test
    public void failedElasticSearchPurge(@Mocked DeleteIndex indicesToDelete,
                                        @Mocked DeleteIndex.Builder builder,
                                        @Mocked JestResult deleteResult) throws IOException {
        String scac = "SCAC";
        String error = "some error";
        new Expectations() {{
            builder.build();
            result = indicesToDelete;

            jestClient.execute(indicesToDelete);
            result = deleteResult;

            deleteResult.isSucceeded();
            result = false;

            deleteResult.getErrorMessage();
            result = error;
        }};
        String indexName = ED_INDEX_NAME + "-" + scac.toLowerCase() + "-*";
        String failString = Deencapsulation.getField(carrierService, "PURGE_ES_INDEX_FAILURE");
        String expectedValue = String.format(failString, error);
        Map<String, String> purgeResult = carrierService.purgeElasticSearchData(scac);
        assertEquals(1, purgeResult.size());
        assertEquals(expectedValue, purgeResult.get( (String)purgeResult.keySet().toArray()[0]));

    }

    /**
     * Test exception Elastic Search Purge
     */
    @Test
    public void exceptionElasticSearchPurge(@Mocked DeleteIndex indicesToDelete,
                                            @Mocked DeleteIndex.Builder builder,
                                            @Mocked JestResult deleteResult) throws IOException {
        String scac = "SCAC";
        String error = "Mocked exception";
        Exception ex = new Exception(error);
        IOException ioe = new IOException(error, ex);
        new Expectations() {{
            builder.build();
            result = indicesToDelete;

            jestClient.execute(indicesToDelete);
            result = ioe;
        }};
        String failString = Deencapsulation.getField(carrierService, "PURGE_ES_INDEX_FAILURE");
        String expectedValue = String.format(failString, ioe.getCause());
        Map<String, String> purgeResult = carrierService.purgeElasticSearchData(scac);
        assertEquals(1, purgeResult.size());
        assertEquals(expectedValue, purgeResult.get( (String)purgeResult.keySet().toArray()[0]));

    }

    /**
     * Test purgeS3Data - valid purgeS3Data
     */
    @Test
    public void validPurgeS3Data() {
        List<S3ObjectSummary> summaryList = new MockUp<List<S3ObjectSummary>>() {
            @Mock
            boolean isEmpty() {
                return false;
            }
            @Mock
            Stream<S3ObjectSummary> parallelStream() {
                return Arrays.asList(s3ObjectSummary).parallelStream();
            }
            @Mock
            int size() {
                return objectCount;
            }
        }.getMockInstance();

        String scac = "SCAC";
        new Expectations() {{
            s3Service.getS3Objects(anyString, anyString);
            result = summaryList;

            s3Service.deleteFolder(anyString, anyString);
            result = objectCount;
        }};

        int totalExpectedFolder = 2;
        Map<String, String> purgeS3FolderResult = carrierService.purgeS3Data(scac);
        assertEquals(totalExpectedFolder, purgeS3FolderResult.size());

    }

    /**
     * Test purgeS3Data - no data for one folder
     */
    @Test
    public void validPurgeS3DataNoDataOneFolder() {
        AtomicInteger c = new AtomicInteger(0);
        List<S3ObjectSummary> summaryList = new MockUp<List<S3ObjectSummary>>() {
            @Mock
            boolean isEmpty() {
                if (c.getAndIncrement() > 0) {
                    return true;
                }
                return false;
            }
            @Mock
            Stream<S3ObjectSummary> parallelStream() {
                return Arrays.asList(s3ObjectSummary).parallelStream();
            }
            @Mock
            int size() {
                return objectCount;
            }
        }.getMockInstance();
        new Expectations() {{
            s3Service.getS3Objects(anyString, anyString);
            result = summaryList;

        }};

        String scac = "SCAC";

        int totalExpectedFolder = 2;
        Map<String, String> purgeS3FolderResult = carrierService.purgeS3Data(scac);
        assertEquals(totalExpectedFolder, purgeS3FolderResult.size());
        assertNotEquals("No objects found in path", purgeS3FolderResult.get(paths.get(0) + scac + "/"));
        assertEquals("No objects found in path", purgeS3FolderResult.get(paths.get(1) + scac + "/"));
    }

    /**
     * Test purgeS3Data - no data for one folder
     */
    @Test
    public void validPurgeS3DataNoDataFound() {
        List<S3ObjectSummary> summaryList = new MockUp<List<S3ObjectSummary>>() {
            @Mock
            boolean isEmpty() {
                return true;
            }
            @Mock
            int size() {
                return objectCount;
            }
        }.getMockInstance();

        String scac = "SCAC";
        new Expectations() {{
            s3Service.getS3Objects(anyString, anyString);
            result = summaryList;

        }};

        int totalExpectedFolder = 2;
        Map<String, String> purgeS3FolderResult = carrierService.purgeS3Data(scac);
        assertEquals(totalExpectedFolder, purgeS3FolderResult.size());
        assertEquals("No objects found in path", purgeS3FolderResult.get(paths.get(0) + scac + "/"));
        assertEquals("No objects found in path", purgeS3FolderResult.get(paths.get(1) + scac + "/"));
    }

    private S3Config createS3Config() {
        S3Config s3Config = new S3Config();
        s3Config.setOceanSchedulesBucket(bucket);
        s3Config.setOceanSchedulesPurgeSourcePath(paths);
        s3Config.setOceanSchedulesPaths(paths);
        s3Config.setOceanSchedulesPurgePath(purgePath);
        return s3Config;
    }

    private ElasticSearchConfig createEsConfig() {
        ElasticSearchConfig esConfig = new ElasticSearchConfig();
        esConfig.setOceanschedulesIndex(ED_INDEX_NAME);
        return esConfig;
    }

    private List<ServiceDefinition> createServiceDefinitions() {
        ServiceDefinition sd = new ServiceDefinition();
        sd.setName("participants");
        sd.setUri("https://api-alpha.inttra.com/network/reference/participants");
        return Arrays.asList(sd);
    }

    private List<ExternalServiceDefinition> createExternalServiceDefinitions() {
        ExternalServiceDefinition esd = new ExternalServiceDefinition();
        esd.setName("cma");
        esd.setUri("https://digital-services-apis-pre.cma-cgm.com/vesseloperation/route/v1/routings");
        esd.setMethod("GET");
        esd.setScacs(Arrays.asList("CMDU", "APLU"));
        return Arrays.asList(esd);
    }

    private ServiceDiscovery createServiceDiscovery() {
        ServiceDiscovery sd = new ServiceDiscovery();
        ServiceDiscoveryConfig inttraService = new ServiceDiscoveryConfig();
        inttraService.setType("geography-by-code");
        inttraService.setId("0");
        inttraService.setOwner("inttra");
        inttraService.setMethod("GET");
        inttraService.setProtocol("https");
        inttraService.setDomain("api-alpha.inttra.com");
        inttraService.setBaseUri("/network/reference/geography");

        ServiceDiscoveryConfig carrierService = new ServiceDiscoveryConfig();
        carrierService.setType("schedule");
        carrierService.setId("3");
        carrierService.setOwner("sudu");
        carrierService.setMethod("GET");
        carrierService.setProtocol("https");
        carrierService.setDomain("hsvk14nbqe.execute-api.eu-central-1.amazonaws.com");
        carrierService.setBaseUri("/api/v1");
        carrierService.setPath("/schedules/pointtopoint");

        sd.setInttraResources(Arrays.asList(inttraService));
        sd.setCarrierResources(Arrays.asList(carrierService));
        return sd;
    }

    private List<CarrierData> createCarrierDataList() {
        return Arrays.asList(
                createCarrierData("1", "MAEU"),
                createCarrierData("2", "CMDU"),
                createCarrierData("3", "SUDU"),
                createCarrierData("4", "APLU"),
                createCarrierData("5", "CA20")
        );
    }

    private CarrierData createCarrierData(String carrierId, String scac) {
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId(carrierId);
        carrierData.setScacCode(scac);
        carrierData.setOsDataSourceType(new ArrayList<>());
        return carrierData;
    }
}