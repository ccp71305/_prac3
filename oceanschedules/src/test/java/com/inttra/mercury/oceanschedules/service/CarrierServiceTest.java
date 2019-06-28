package com.inttra.mercury.oceanschedules.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.S3Config;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.s3.S3Service;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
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
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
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
    private ServiceLocator serviceLocator;

    @Mocked
    private NetworkParticipantClient networkParticipantClient;

    @Mocked
    private OceanSchedulesRestExchangeService oceanSchedulesRestExchangeService;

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
        S3Config s3Config = new S3Config();
        s3Config.setOceanSchedulesBucket(bucket);
        s3Config.setOceanSchedulesPurgeSourcePath(paths);
        s3Config.setOceanSchedulesPaths(paths);
        s3Config.setOceanSchedulesPurgePath(purgePath);
        oceanSchedulesConfig.setS3Config(s3Config);
        ElasticSearchConfig esConfig = new ElasticSearchConfig();
        esConfig.setOceanschedulesIndex(ED_INDEX_NAME);
        oceanSchedulesConfig.setElasticSearchConfig(esConfig);

        carrierService = new CarrierService(serviceLocator, networkParticipantClient, oceanSchedulesRestExchangeService, s3Service, oceanSchedulesConfig, jestClient);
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
}