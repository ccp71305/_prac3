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
import org.apache.ibatis.exceptions.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.WebApplicationException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class CarrierServiceTest {

    private TestHelper testHelper = new TestHelper();
    private CarrierService carrierService;

    @Mock
    private NetworkParticipantClient networkParticipantClient;

    @Mock
    private  GeographyClient geographyClient;

    @Mock
    private S3Service s3Service;

    @Mock
    private JestClient jestClient;

    @Mock
    private S3ObjectSummary s3ObjectSummary;

    @Mock
    private PortPairBuilderFactory portPairBuilderFactory;

    @Mock
    private PortPairDao portPairDao;

    @Mock
    private SchedulesProStagingDao schedulesProStagingDao;

    private OceanSchedulesConfig oceanSchedulesConfig;
    private int objectCount = 20;

    @BeforeEach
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

        when(networkParticipantClient.getOsCarrierData()).thenReturn(allOsCarriers);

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
        when(s3Service.listSubFolders(anyString(), anyString()))
            .thenReturn(resultPath1)
            .thenReturn(resultPath2);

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
        when(portPairDao.getAllCarrierPortPairs()).thenReturn(portPairs);

        List<PortPair> actualPortPairs = carrierService.getAllCarrierPortPairs();
        assertNotNull(actualPortPairs);
    }

    @Test
    public void testGetPortPairs() {
        List<PortPair> portPairs = List.of(new PortPair(), new PortPair());
        when(portPairDao.getPortPairs(anyString(), anyString(), anyString(), anyBoolean())).thenReturn(portPairs);

        List<PortPair> actualPortPairs = carrierService.getPortPairs("MSCU", "NLRTM", "AUMEL", true);
        assertNotNull(actualPortPairs);
    }

    @Test
    public void testNullPortPair() {
        when(portPairDao.getPortPairs(nullable(String.class), nullable(String.class), nullable(String.class), nullable(Boolean.class))).thenReturn(Collections.emptyList());

        List<PortPair> portPairs = carrierService.getPortPairs(null, null, null, null);
        assertEquals(0, portPairs.size());
    }

    @Test
    public void testWrongScacPortPair() {
        when(portPairDao.getPortPairs(anyString(), nullable(String.class), nullable(String.class), nullable(Boolean.class))).thenReturn(Collections.emptyList());

        List<PortPair> portPairs = carrierService.getPortPairs("ABCD", null, null, null);
        assertEquals(0, portPairs.size());
    }

    @Test
    public void testGetCarrierPortPairByIdNullValue() {
        Integer id = null;
        assertThrows(WebApplicationException.class, () -> {
            carrierService.getCarrierPortPairById(id);
        });
    }

    @Test
    public void testGetCarrierPortPairById() {
        Integer id = 100;
        PortPair portPair = new PortPair();
        when(portPairDao.getCarrierPortPairById(anyInt())).thenReturn(Optional.of(portPair));

        PortPair actualPortPair = carrierService.getCarrierPortPairById(id);
        assertEquals(portPair, actualPortPair);
    }

    @Test
    public void testGetCarrierPortPairByWithZeroAsId() {
        Integer id = 0;
        when(portPairDao.getCarrierPortPairById(anyInt())).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> {
            carrierService.getCarrierPortPairById(id);
        });
    }

    @Test
    public void testAddPortPair() {
        PortPair portPair = PortPair.builder().scac("MSCU").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("1");
        carrierData.setScacCode("MSCU"); // Set the scac code so validation passes
        when(portPairBuilderFactory.getBuilder(anyString())).thenReturn(org.mockito.Mockito.mock(com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder.class)); // Return non-null to pass validation
        when(geographyClient.getGeoLocationDataByCode(anyString())).thenReturn(Optional.of(new Geography()));
        when(portPairDao.addPortPair(any(PortPair.class), anyString())).thenReturn(1);
        when(portPairDao.getCarrierPortPairById(anyInt())).thenReturn(Optional.of(portPair));
        
        PortPair actualPortPair = carrierService.addPortPair(portPair, userId);
        assertEquals(portPair, actualPortPair);
    }

    @Test
    public void testAddPortPairWithEmptyScac() {
        PortPair portPair = PortPair.builder().scac("").supportedByCarrier(true).loadPortUnCode("").destinationPortUnCode("").build();
        String userId = "1000";
        assertThrows(WebApplicationException.class, () -> {
            carrierService.addPortPair(portPair, userId);
        });
    }

    @Test
    public void testAddPortPairWithEmptyLocationValues() {
        PortPair portPair = PortPair.builder().scac("SUDU").supportedByCarrier(true).loadPortUnCode("").destinationPortUnCode("").build();
        String userId = "1000";
        assertThrows(WebApplicationException.class, () -> {
            carrierService.addPortPair(portPair, userId);
        });
    }
    @Test
    public void testAddPortPairWithWrongScac() {
        PortPair portPair = PortPair.builder().scac("12CA").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        lenient().when(networkParticipantClient.getCarrierDataByScacCode(anyString())).thenReturn(null);
        
        assertThrows(WebApplicationException.class, () -> {
            carrierService.addPortPair(portPair, userId);
        });
    }

    @Test
    public void testUpdatePortPair() {
        PortPair portPair = PortPair.builder().scac("MSCU").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("1");
        when(portPairDao.getCarrierPortPairById(anyInt())).thenReturn(Optional.of(portPair));
        when(portPairDao.updateSupportedByCarrier(any(PortPair.class))).thenReturn(1);

        carrierService.updateSupportedByCarrier(portPair.getId(), false, userId);
        assertEquals("1000", portPair.getLastModifiedBy());
        assertFalse(portPair.isSupportedByCarrier());
    }

    @Test
    public void testAddPortPairFailed() {
        PortPair portPair = PortPair.builder().scac("MSCU").supportedByCarrier(true).loadPortUnCode("NLRTM").destinationPortUnCode("AUMEL").build();
        String userId = "1000";
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("1");
        carrierData.setScacCode("MSCU"); // Set the scac code so validation passes
        when(portPairBuilderFactory.getBuilder(anyString())).thenReturn(org.mockito.Mockito.mock(com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder.class)); // Return non-null to pass validation
        when(geographyClient.getGeoLocationDataByCode(anyString())).thenReturn(Optional.of(new Geography()));
        when(portPairDao.addPortPair(any(PortPair.class), anyString())).thenThrow(new PersistenceException("Something failed"));
        
        assertThrows(PersistenceException.class, () -> {
            carrierService.addPortPair(portPair, userId);   
        });
    }

    @Test
    public void testGetCarrierByScacCode() {
        CarrierData carrierData = new CarrierData();
        carrierData.setScacCode("MSCU");
        carrierData.setCarrierName("MSC");
        
        when(networkParticipantClient.getCarrierDataByScacCode("MSCU")).thenReturn(carrierData);
        
        CarrierData result = carrierService.getCarrierByScacCode("MSCU");
        
        assertNotNull(result);
        assertEquals("MSCU", result.getScacCode());
        assertEquals("MSC", result.getCarrierName());
    }

    @Test
    public void testGetCarrierByCarrierId() {
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("123");
        carrierData.setCarrierName("Maersk");
        
        when(networkParticipantClient.getCarrierDataByCarrierId("123")).thenReturn(carrierData);
        
        CarrierData result = carrierService.getCarrierByCarrierId("123");
        
        assertNotNull(result);
        assertEquals("123", result.getCarrierId());
        assertEquals("Maersk", result.getCarrierName());
    }

    @Test
    public void testGetScacCodes() {
        Set<String> scacCodes = Set.of("MSCU", "MAEU", "CMDU");
        
        when(networkParticipantClient.getScacCodes()).thenReturn(scacCodes);
        
        Set<String> result = carrierService.getScacCodes();
        
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("MSCU"));
        assertTrue(result.contains("MAEU"));
        assertTrue(result.contains("CMDU"));
    }

    @Test
    public void testGetCarrierScacCodesByEdiData_WithExcludedPaths() {
        List<String> resultPath1 = Arrays.asList("os/staging/SCAC1", "os/staging/archive", "os/staging/temp");
        List<String> resultPath2 = Arrays.asList("os/current/SCAC2");
        
        when(s3Service.listSubFolders(anyString(), anyString()))
            .thenReturn(resultPath1)
            .thenReturn(resultPath2);

        Set<String> scacs = carrierService.getCarrierScacCodesByEdiData();
        
        assertEquals(2, scacs.size());
        assertTrue(scacs.contains("SCAC1"));
        assertTrue(scacs.contains("SCAC2"));
        assertFalse(scacs.contains("archive"));
        assertFalse(scacs.contains("temp"));
    }

    @Test
    public void testPurgeElasticSearchData() {
        io.searchbox.client.JestResult jestResult = org.mockito.Mockito.mock(io.searchbox.client.JestResult.class);
        
        try {
            when(jestResult.isSucceeded()).thenReturn(true);
            when(jestClient.execute(any())).thenReturn(jestResult);
        } catch (IOException e) {
            // Won't happen in test
        }
        
        Map<String, String> results = carrierService.purgeElasticSearchData("MSCU");
        
        assertNotNull(results);
        assertEquals(2, results.size()); // Two indices: standard and prefetch
    }

    @Test
    public void testPurgeS3Data() {
        List<S3ObjectSummary> s3Objects = Arrays.asList(s3ObjectSummary, s3ObjectSummary);
        
        when(s3Service.getS3Objects(anyString(), anyString())).thenReturn(s3Objects);
        when(s3Service.deleteFolder(anyString(), anyString())).thenReturn(2);
        
        Map<String, String> results = carrierService.purgeS3Data("MSCU");
        
        assertNotNull(results);
        assertFalse(results.isEmpty());
    }

    @Test
    public void testPurgeS3Data_NoObjectsFound() {
        when(s3Service.getS3Objects(anyString(), anyString())).thenReturn(Collections.emptyList());
        
        Map<String, String> results = carrierService.purgeS3Data("MSCU");
        
        assertNotNull(results);
        assertFalse(results.isEmpty());
    }

    @Test
    public void testDeletePortPair_Success() {
        Integer portPairId = 100;
        PortPair portPair = PortPair.builder().id(portPairId).scac("MSCU").build();
        
        when(portPairDao.getCarrierPortPairById(portPairId)).thenReturn(Optional.of(portPair));
        when(portPairDao.deletePortPair(portPairId)).thenReturn(1);
        
        boolean result = carrierService.deletePortPair(portPairId);
        
        assertTrue(result);
    }

    @Test
    public void testDeletePortPair_Failure() {
        Integer portPairId = 100;
        PortPair portPair = PortPair.builder().id(portPairId).scac("MSCU").build();
        
        when(portPairDao.getCarrierPortPairById(portPairId)).thenReturn(Optional.of(portPair));
        when(portPairDao.deletePortPair(portPairId)).thenReturn(0);
        
        boolean result = carrierService.deletePortPair(portPairId);
        
        assertFalse(result);
    }

    @Test
    public void testDeletePortPair_InvalidId() {
        Integer portPairId = 999;
        
        when(portPairDao.getCarrierPortPairById(portPairId)).thenReturn(Optional.empty());
        
        assertThrows(WebApplicationException.class, () -> {
            carrierService.deletePortPair(portPairId);
        });
    }

    @Test
    public void testRefreshRequestPayload() {
        Integer portPairId = 100;
        String userId = "testUser";
        PortPair portPair = PortPair.builder()
            .id(portPairId)
            .scac("MSCU")
            .loadPortUnCode("NLRTM")
            .destinationPortUnCode("AUMEL")
            .build();
        
        com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder builder = 
            org.mockito.Mockito.mock(com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder.class);
        
        when(portPairDao.getCarrierPortPairById(portPairId)).thenReturn(Optional.of(portPair));
        when(portPairBuilderFactory.getBuilder("MSCU")).thenReturn(builder);
        when(builder.buildJsonRequestFromPortPair(any())).thenReturn("{\"test\":\"payload\"}");
        when(portPairDao.updateRequestPayload(any())).thenReturn(1);
        
        PortPair result = carrierService.refreshRequestPayload(portPairId, userId);
        
        assertNotNull(result);
        assertEquals("{\"test\":\"payload\"}", result.getRequestPayload());
        assertEquals(userId, result.getLastModifiedBy());
    }

    @Test
    public void testRefreshRequestPayload_InvalidPortPairId() {
        Integer portPairId = null;
        String userId = "testUser";
        
        assertThrows(WebApplicationException.class, () -> {
            carrierService.refreshRequestPayload(portPairId, userId);
        });
    }

    @Test
    public void testGetCarrierScacCodesByApiData() {
        Set<String> scacCodes = Set.of("MSCU", "MAEU", "CMDU");
        Set<String> validApiScacs = Set.of("MSCU", "CMDU");
        
        when(portPairDao.getScacsFromPortpair()).thenReturn(scacCodes);
        when(schedulesProStagingDao.getExistingAPICarrierScacCodes(scacCodes)).thenReturn(validApiScacs);
        
        Set<String> result = carrierService.getCarrierScacCodesByApiData();
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("MSCU"));
        assertTrue(result.contains("CMDU"));
        assertFalse(result.contains("MAEU"));
    }

    @Test
    public void testAddPortPair_NullPortPair() {
        String userId = "testUser";
        
        assertThrows(WebApplicationException.class, () -> {
            carrierService.addPortPair(null, userId);
        });
    }

    @Test
    public void testAddPortPair_SameLoadAndDestinationPort() {
        PortPair portPair = PortPair.builder()
            .scac("MSCU")
            .loadPortUnCode("NLRTM")
            .destinationPortUnCode("NLRTM")
            .build();
        String userId = "testUser";
        
        when(portPairBuilderFactory.getBuilder("MSCU")).thenReturn(
            org.mockito.Mockito.mock(com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder.class)
        );
        when(geographyClient.getGeoLocationDataByCode(anyString())).thenReturn(Optional.of(new Geography()));
        
        assertThrows(WebApplicationException.class, () -> {
            carrierService.addPortPair(portPair, userId);
        });
    }

    @Test
    public void testAddPortPair_InvalidUnLocCode() {
        PortPair portPair = PortPair.builder()
            .scac("MSCU")
            .loadPortUnCode("INVALID")
            .destinationPortUnCode("AUMEL")
            .build();
        String userId = "testUser";
        
        when(portPairBuilderFactory.getBuilder("MSCU")).thenReturn(
            org.mockito.Mockito.mock(com.inttra.mercury.oceanschedules.client.external.PortPairRequestBuilder.class)
        );
        when(geographyClient.getGeoLocationDataByCode("INVALID")).thenReturn(Optional.empty());
        
        assertThrows(WebApplicationException.class, () -> {
            carrierService.addPortPair(portPair, userId);
        });
    }

    @Test
    public void testAddPortPair_UnsupportedCarrier() {
        PortPair portPair = PortPair.builder()
            .scac("XXXX")
            .loadPortUnCode("NLRTM")
            .destinationPortUnCode("AUMEL")
            .build();
        String userId = "testUser";
        
        when(portPairBuilderFactory.getBuilder("XXXX")).thenReturn(null);
        
        assertThrows(WebApplicationException.class, () -> {
            carrierService.addPortPair(portPair, userId);
        });
    }

    @Test
    public void testGetAllServiceEnablements() {
        com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement se1 = 
            new com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement();
        com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement se2 = 
            new com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement();
        List<com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement> enablements = 
            Arrays.asList(se1, se2);
        
        when(portPairDao.getAllServiceEnablements()).thenReturn(enablements);
        
        List<com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement> result = 
            carrierService.getAllServiceEnablements();
        
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void testAddServiceEnablement() {
        com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement serviceEnablement = 
            new com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement();
        serviceEnablement.setExternalServiceName("TestService");
        
        com.inttra.mercury.auth.model.InttraPrincipal user = org.mockito.Mockito.mock(com.inttra.mercury.auth.model.InttraPrincipal.class);
        when(user.getName()).thenReturn("testUser");
        when(portPairDao.addServiceEnablement(any())).thenReturn(serviceEnablement);
        
        com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement result = 
            carrierService.addServiceEnablement(serviceEnablement, user);
        
        assertNotNull(result);
        assertEquals("testUser", result.getCreatedBy());
        assertEquals("testUser", result.getLastModifiedBy());
        assertNotNull(result.getCreatedDate());
        assertNotNull(result.getLastModifiedDate());
    }

    @Test
    public void testAddServiceEnablement_DuplicateEntry() {
        com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement serviceEnablement = 
            new com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement();
        serviceEnablement.setExternalServiceName("TestService");
        
        com.inttra.mercury.auth.model.InttraPrincipal user = org.mockito.Mockito.mock(com.inttra.mercury.auth.model.InttraPrincipal.class);
        when(user.getName()).thenReturn("testUser");
        when(portPairDao.addServiceEnablement(any())).thenThrow(new RuntimeException("Duplicate entry"));
        
        assertThrows(WebApplicationException.class, () -> {
            carrierService.addServiceEnablement(serviceEnablement, user);
        });
    }

    @Test
    public void testUpdateServiceEnablement() {
        com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement serviceEnablement = 
            new com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement();
        serviceEnablement.setExternalServiceName("TestService");
        
        com.inttra.mercury.auth.model.InttraPrincipal user = org.mockito.Mockito.mock(com.inttra.mercury.auth.model.InttraPrincipal.class);
        when(user.getName()).thenReturn("testUser");
        when(portPairDao.updateServiceEnablement(any())).thenReturn(serviceEnablement);
        
        com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement result = 
            carrierService.updateServiceEnablement(serviceEnablement, user);
        
        assertNotNull(result);
        assertEquals("testUser", result.getLastModifiedBy());
        assertNotNull(result.getLastModifiedDate());
    }

}
