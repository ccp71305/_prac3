package com.inttra.mercury.oceanschedules.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.inttra.mercury.TestHelper;
import com.inttra.mercury.oceanschedules.client.external.PortPairBuilderFactory;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.persistence.portpair.PortPairDao;
import com.inttra.mercury.oceanschedules.persistence.portpair.SchedulesProStagingDao;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import com.inttra.mercury.oceanschedules.util.s3.S3Service;
import io.searchbox.client.JestClient;
import lombok.extern.slf4j.Slf4j;
import mockit.Expectations;
import mockit.Mocked;
import org.apache.ibatis.exceptions.PersistenceException;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@Slf4j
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

    @Mocked
    private PortPairDao portPairDao;

    @Mocked
    private SchedulesProStagingDao schedulesProStagingDao;

    private OceanSchedulesConfig oceanSchedulesConfig;
    private int objectCount = 20;

    @Before
    public void setUp() throws IOException {
        oceanSchedulesConfig = testHelper.createConfig();
        carrierService = new CarrierService(networkParticipantClient, geographyClient, s3Service, oceanSchedulesConfig, jestClient, portPairDao, portPairBuilderFactory,schedulesProStagingDao);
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

        carrierService = new CarrierService(networkParticipantClient, geographyClient, s3Service, oceanSchedulesConfig, jestClient, portPairDao, portPairBuilderFactory,schedulesProStagingDao);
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
        List<PortPair> portPairs = List.of(new PortPair(), new PortPair());
        new Expectations() {{
            portPairDao.getAllCarrierPortPairs(); result = portPairs;
        }};

        List<PortPair> actualPortPairs = carrierService.getAllCarrierPortPairs();
        assertNotNull(actualPortPairs);
    }

    @Test
    public void testGetPortPairs() {
        List<PortPair> portPairs = List.of(new PortPair(), new PortPair());
        new Expectations() {{
            portPairDao.getPortPairs(anyString, anyString, anyString, anyBoolean); result = portPairs;
        }};

        List<PortPair> actualPortPairs = carrierService.getPortPairs("MSCU", "NLRTM", "AUMEL", true);
        assertNotNull(actualPortPairs);
    }

    @Test
    public void testNullPortPair() {
        new Expectations() {{
            portPairDao.getPortPairs(anyString, anyString, anyString, anyBoolean); result = Collections.emptyList();
        }};

        List<PortPair> portPairs = carrierService.getPortPairs(null, null, null, null);
        assertEquals(0, portPairs.size());
    }

    @Test
    public void testWrongScacPortPair() {
        new Expectations() {{
            portPairDao.getPortPairs(anyString, anyString, anyString, anyBoolean); result = Collections.emptyList();
        }};

        List<PortPair> portPairs = carrierService.getPortPairs("ABCD", null, null, null);
        assertEquals(0, portPairs.size());
    }

    @Test(expected = WebApplicationException.class)
    public void testGetCarrierPortPairByIdNullValue() {
        Integer id = null;
        PortPair portPair = carrierService.getCarrierPortPairById(id);
        assertNotNull(portPair);
    }

    @Test
    public void testGetCarrierPortPairById() {
        Integer id = 100;
        PortPair portPair = new PortPair();
        new Expectations() {{
            portPairDao.getCarrierPortPairById(anyInt); result = Optional.of(portPair);
        }};

        PortPair actualPortPair = carrierService.getCarrierPortPairById(id);
        assertEquals(portPair, actualPortPair);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetCarrierPortPairByWithZeroAsId() {
        Integer id = 0;
        new Expectations() {{
            portPairDao.getCarrierPortPairById(anyInt); result = Optional.empty();
        }};

        carrierService.getCarrierPortPairById(id);
    }

    @Test
    public void testAddPortPair() {
        PortPair portPair = PortPair.builder().scac("MSCU").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("1");
        new Expectations() {{
            networkParticipantClient.getCarrierDataByScacCode(anyString); result = carrierData;
            geographyClient.getGeoLocationDataByCode(anyString); result = Optional.of(new Geography());
            portPairDao.addPortPair((PortPair) any, anyString); result = 1;
            portPairDao.getCarrierPortPairById(anyInt); result = Optional.of(portPair);
        }};
        PortPair actualPortPair = carrierService.addPortPair(portPair, userId);
        assertEquals(portPair, actualPortPair);
    }

    @Test(expected = WebApplicationException.class)
    public void testAddPortPairWithEmptyScac() {
        PortPair portPair = PortPair.builder().scac("").supportedByCarrier(true).loadPortUnCode("").destinationPortUnCode("").build();
        String userId = "1000";
        carrierService.addPortPair(portPair, userId);
    }

    @Test(expected = WebApplicationException.class)
    public void testAddPortPairWithEmptyLocationValues() {
        PortPair portPair = PortPair.builder().scac("SUDU").supportedByCarrier(true).loadPortUnCode("").destinationPortUnCode("").build();
        String userId = "1000";
        carrierService.addPortPair(portPair, userId);
    }
    @Test(expected = WebApplicationException.class)
    public void testAddPortPairWithWrongScac() {
        PortPair portPair = PortPair.builder().scac("12CA").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        new Expectations() {{
            networkParticipantClient.getCarrierDataByScacCode(anyString); result = null;
        }};
        carrierService.addPortPair(portPair, userId);
    }

    @Test
    public void testUpdatePortPair() {
        PortPair portPair = PortPair.builder().scac("MSCU").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("1");
        new Expectations() {{
            portPairDao.getCarrierPortPairById(anyInt); result = Optional.of(portPair);
            portPairDao.updateSupportedByCarrier((PortPair)any); result = 1;
        }};

        carrierService.updateSupportedByCarrier(portPair.getId(), false, userId);
        assertEquals("1000", portPair.getLastModifiedBy());
        assertFalse(portPair.isSupportedByCarrier());
    }

    @Test(expected = PersistenceException.class)
    public void testAddPortPairFailed() {
        PortPair portPair = PortPair.builder().scac("MSCU").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("1");
        new Expectations() {{
            networkParticipantClient.getCarrierDataByScacCode(anyString); result = carrierData;
            geographyClient.getGeoLocationDataByCode(anyString); result = Optional.of(new Geography());
            portPairDao.addPortPair((PortPair) any, anyString); result = new PersistenceException("Something failed") ;
        }};
        carrierService.addPortPair(portPair, userId);
    }

}
