package com.inttra.mercury.oceanschedules.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.inttra.mercury.TestHelper;
import com.inttra.mercury.oceanschedules.client.external.PortPairBuilderFactory;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.persistence.portpair.PortPairDao;
import com.inttra.mercury.oceanschedules.persistence.portpair.PortPairMapper;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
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
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;

import javax.ws.rs.WebApplicationException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

@Slf4j
@RunWith(JMockit.class)
public class CarrierServiceTest {

    private TestHelper testHelper = new TestHelper();
    private CarrierService carrierService;

    @Mocked
    private NetworkParticipantClient networkParticipantClient;

    @Mocked
    private  GeographyClient geographyClient;

    @Mocked
    private S3Service s3Service;

    @Mocked
    private JestClient jestClient;

    @Mocked
    private S3ObjectSummary s3ObjectSummary;

    @Mocked
    private PortPairBuilderFactory portPairBuilderFactory;

    private PortPairMapper portPairMapper;

    private OceanSchedulesConfig oceanSchedulesConfig;
    private int objectCount = 20;

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Before
    public void setUp() throws IOException {
        oceanSchedulesConfig = testHelper.createConfig();
        portPairMapper = mock(PortPairMapper.class);
        carrierService = new CarrierService(networkParticipantClient, geographyClient, s3Service, oceanSchedulesConfig, jestClient, new PortPairDao(portPairMapper), portPairBuilderFactory);
    }

    /**
     * Test initialization of cached OS CarrierData Set
     */
    @Test
    public void testOsCarriers() throws IOException {
        // total of 5 carriers
        List<CarrierData> allOsCarriers = createOsCarrier();

        new Expectations() {{
            networkParticipantClient.getOsCarrierData(); result = allOsCarriers;
        }};

        carrierService = new CarrierService(networkParticipantClient, geographyClient, s3Service, oceanSchedulesConfig, jestClient, new PortPairDao(portPairMapper), portPairBuilderFactory);
        List<CarrierData> osCarriers = carrierService.getCarriers();
        // 4 out of 5 carriers are OS carreirs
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


    /**
     * Test valid retrieval of carrier scacs from S3
     */
    @Test
    public void getCarrierScacCodesByEdiData() {
        List<String> resultPath1 = Arrays.asList("os/staging/SCAC1", "os/staging/SCAC2");
        List<String> resultPath2 = Arrays.asList("os/current/SCAC3", "os/current/SCAC2");
        new Expectations() {{
            s3Service.listSubFolders(testHelper.BUCKET, anyString);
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
        String expectedValue = testHelper.ED_INDEX_NAME + "-" + scac.toLowerCase() + "-*";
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
        String indexName = testHelper.ED_INDEX_NAME + "-" + scac.toLowerCase() + "-*";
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
        assertNotEquals("No objects found in path", purgeS3FolderResult.get(testHelper.PATHS.get(0) + scac + "/"));
        assertEquals("No objects found in path", purgeS3FolderResult.get(testHelper.PATHS.get(1) + scac + "/"));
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
        assertEquals("No objects found in path", purgeS3FolderResult.get(testHelper.PATHS.get(0) + scac + "/"));
        assertEquals("No objects found in path", purgeS3FolderResult.get(testHelper.PATHS.get(1) + scac + "/"));
    }

    private List<CarrierData> createOsCarrier() {
        List<CarrierData> allCarriers  = testHelper.createCarrierDataList();
        return allCarriers
                .stream()
                .filter(carrierData -> !carrierData.getScacCode().equalsIgnoreCase(TestHelper.CA20))
                .peek(carrierData -> {
                    switch(carrierData.getScacCode()) {
                        case TestHelper.MAEU:
                            carrierData.getOsDataSourceType().add(SharedConstants.EDI);
                            break;

                        case TestHelper.SUDU:
                        case TestHelper.APLU:
                            // SUDU carrier has API only
                            carrierData.getOsDataSourceType().add(SharedConstants.API);
                            break;

                        case TestHelper.CMDU:
                            carrierData.getOsDataSourceType().add(SharedConstants.API);
                            carrierData.getOsDataSourceType().add(SharedConstants.EDI);
                            break;

                    }
                })
                .collect(Collectors.toList());

    }

    @Test
    public void testGetAllCarrierPortPairs() {
        List<PortPair> portPairs = carrierService.getAllCarrierPortPairs();
        assertNotNull(portPairs);
    }

    @Test
    public void testGetPortPairs() {
        List<PortPair> portPairs = carrierService.getPortPairs("MSCU", "NLRTM", "AUMEL", true);
        assertNotNull(portPairs);
    }

    @Test
    public void testNullPortPair() {
        List<PortPair> portPairs = carrierService.getPortPairs(null, null, null, null);
        assertEquals(Collections.emptyList(), portPairs);
    }

    @Test
    public void testWrongScacPortPair() {
        List<PortPair> portPairs = carrierService.getPortPairs("ABCD", null, null, null);
        assertEquals(Collections.emptyList(), portPairs);
    }

    @Test
    public void testGetCarrierPortPairById() {
        Integer id = 100;
        Optional<PortPair> portPair = carrierService.getCarrierPortPairById(id);
        assertNotNull(portPair);
    }

    @Test
    public void testGetCarrierPortPairByWithZeroAsId() {
        Integer id = 0;
        Optional<PortPair> portPair = carrierService.getCarrierPortPairById(id);
        assertEquals(Optional.empty(), portPair);
    }

    @Test
    public void testAddPortPair() {
        PortPair portPair = PortPair.builder().scac("MSCU").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        expectedEx.expect(WebApplicationException.class);
        expectedEx.expectMessage("Provided Scac code is invalid");
        carrierService.addPortPair(portPair, userId);
    }

    @Test
    public void testAddPortPairWithEmptyScac() {
        PortPair portPair = PortPair.builder().scac("").supportedByCarrier(true).loadPortUnCode("").destinationPortUnCode("").build();
        String userId = "1000";
        expectedEx.expect(WebApplicationException.class);
        expectedEx.expectMessage("Provided Scac code is invalid");
        carrierService.addPortPair(portPair, userId);
    }

    public void testAddPortPairWithEmptyLocationValues() {
        PortPair portPair = PortPair.builder().scac("SUDU").supportedByCarrier(true).loadPortUnCode("").destinationPortUnCode("").build();
        String userId = "1000";
        expectedEx.expect(WebApplicationException.class);
        expectedEx.expectMessage("Null or Empty value not allowed for scac, loadPortUnCode and destinationPortUnCode");
        carrierService.addPortPair(portPair, userId);
    }
    @Test
    public void testAddPortPairWithWrongScac() {
        PortPair portPair = PortPair.builder().scac("12CA").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        expectedEx.expect(WebApplicationException.class);
        expectedEx.expectMessage("Provided Scac code is invalid");
        carrierService.addPortPair(portPair, userId);
    }

    @Test
    public void testUpdatePortPair() {
        PortPair portPair = PortPair.builder().scac("MSCU").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        carrierService.updatePortPair(portPair, false, userId);
        assertEquals("1000", portPair.getLastModifiedBy());
        assertEquals(false, portPair.isSupportedByCarrier());
    }
}
