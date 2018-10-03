package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.S3Config;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.s3.S3Service;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.DeleteIndex;
import mockit.Deencapsulation;
import mockit.Expectations;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class CarrierServiceTest {

    private static final String bucket = "bucket";
    private static final List<String> paths = Arrays.asList("staging/", "current/");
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

    private OceanSchedulesConfig oceanSchedulesConfig;

    @Before
    public void setUp() throws IOException {
        oceanSchedulesConfig = new OceanSchedulesConfig();
        S3Config s3Config = new S3Config();
        s3Config.setOceanSchedulesBucket(bucket);
        s3Config.setOceanSchedulesPaths(paths);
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
        String indexName = ED_INDEX_NAME + "-" + scac.toLowerCase() + "-*";
        String passString = Deencapsulation.getField(carrierService, "PURGE_ES_INDEX_SUCCESS");
        String expectedValue = String.format(passString, indexName);
        Map<String, String> purgeResult = carrierService.purgeElasticSearchData(scac);
        assertEquals(1, purgeResult.size());
        assertEquals(expectedValue, purgeResult.get(scac));

    }

    /**
     * Test failed Elastic Search Purge
     */
    @Test
    public void failedElasticSearchPurge(@Mocked DeleteIndex indicesToDelete,
                                        @Mocked DeleteIndex.Builder builder,
                                        @Mocked JestResult deleteResult) throws IOException {
        String scac = "SCAC";
        new Expectations() {{
            builder.build();
            result = indicesToDelete;

            jestClient.execute(indicesToDelete);
            result = deleteResult;

            deleteResult.isSucceeded();
            result = false;
        }};
        String indexName = ED_INDEX_NAME + "-" + scac.toLowerCase() + "-*";
        String failString = Deencapsulation.getField(carrierService, "PURGE_ES_INDEX_FAILURE");
        String expectedValue = String.format(failString, indexName, null);
        Map<String, String> purgeResult = carrierService.purgeElasticSearchData(scac);
        assertEquals(1, purgeResult.size());
        assertEquals(expectedValue, purgeResult.get(scac));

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
        new Expectations() {{
            builder.build();
            result = indicesToDelete;

            jestClient.execute(indicesToDelete);
            result = new IOException(error);

        }};
        String indexName = ED_INDEX_NAME + "-" + scac.toLowerCase() + "-*";
        String failString = Deencapsulation.getField(carrierService, "PURGE_ES_INDEX_FAILURE");
        String expectedValue = String.format(failString, indexName, null);
        Map<String, String> purgeResult = carrierService.purgeElasticSearchData(scac);
        assertEquals(1, purgeResult.size());
        assertEquals(expectedValue, purgeResult.get(scac));

    }
}