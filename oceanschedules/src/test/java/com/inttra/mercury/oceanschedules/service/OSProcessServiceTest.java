package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.SNSConfig;
import com.inttra.mercury.oceanschedules.model.CutoffOffset;
import com.inttra.mercury.oceanschedules.util.sns.SNSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OSProcessServiceTest {

    private static final String STAGING_TOPIC = "stagingArn";
    private static final String LOADER_TOPIC = "loaderArn";
    private static final String OUTBOUND_TOPIC = "outboundArn";
    private static final String uuid = "UUID";

    private static final Set<String> scacsSet1 = new HashSet<>(Arrays.asList("SCAC1", "SCAC2"));
    private static final Set<String> scacsSet2 = new HashSet<>(Arrays.asList("SCAC1", "SCAC2", "SCAC3"));

    private OSProcessService osProcessService;

    @Mock
    private SNSClient snsClient;

    @Mock
    private CarrierService carrierService;

    @BeforeEach
    public void setUp() {
        lenient().when(carrierService.getCarrierScacCodesByEdiData()).thenReturn(scacsSet1);
        lenient().doNothing().when(snsClient).sendMessage(anyString(), anyString());
        
        SNSConfig snsConfig = new SNSConfig();
        snsConfig.setOceanSchedulesStagingArn(STAGING_TOPIC);
        snsConfig.setOceanSchedulesLoaderArn(LOADER_TOPIC);
        snsConfig.setOceanSchedulesOutboundArn(OUTBOUND_TOPIC);
        OceanSchedulesConfig oceanSchedulesConfig = new OceanSchedulesConfig();
        oceanSchedulesConfig.setSNSConfig(snsConfig);
        osProcessService = new OSProcessService(carrierService, snsClient, oceanSchedulesConfig);
    }

    /**
     * Test startStating - valid
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testValidStartStaging() {
        String expectedResult = "Successfully submitted message to SNS";
        List<Map> result = osProcessService.startStaging(new ArrayList<>(scacsSet1));
        assertEquals(2, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    /**
     * Test startStating - failed
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testFailedStartStaging() {
        String expectedResult = "Failed submission to SNS";
        doThrow(new RuntimeException("Mocked error")).when(snsClient).sendMessage(anyString(), anyString());
        
        List<Map> result = osProcessService.startStaging(new ArrayList<>(scacsSet1));
        assertEquals(2, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }






    /**
     * Test purgeData - Valid processing
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testPurgeData() {
        String scac = "SCAC";
        Map<String, String> s3Result = new HashMap<>();
        s3Result.put("s3", "passed");
        Map<String, String> esResult = new HashMap<>();
        esResult.put("es", "passed");
        Map<String, String> result = new HashMap<>();
        result.putAll(s3Result);
        result.putAll(esResult);
        List<Map> expectedResults = Arrays.asList(result);

        when(carrierService.purgeS3Data(scac)).thenReturn(s3Result);
        when(carrierService.purgeElasticSearchData(scac)).thenReturn(esResult);
        
        List<Map> actualResults = osProcessService.purgeData(scac);
        assertEquals(expectedResults, actualResults);

    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartStaging_WithInvalidScac() {
        String expectedResult = "SCAC code is invalid";
        List<String> scacCodes = Arrays.asList("INVALID_SCAC");
        
        List<Map> result = osProcessService.startStaging(scacCodes);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartStaging_WithNullScacList() {
        String expectedResult = "Successfully submitted message to SNS";
        
        List<Map> result = osProcessService.startStaging(null);
        
        assertEquals(2, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartStaging_WithEmptyScacList() {
        String expectedResult = "Successfully submitted message to SNS";
        
        List<Map> result = osProcessService.startStaging(new ArrayList<>());
        
        assertEquals(2, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartLoader_WithScacList() {
        String expectedResult = "Successfully submitted message to SNS";
        
        List<Map> result = osProcessService.startLoader(new ArrayList<>(scacsSet1));
        
        assertEquals(2, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartLoader_WithMetaData() {
        String expectedResult = "Successfully submitted message to SNS";
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "SCAC1");
        metaData.setProjections(projections);
        
        List<Map> result = osProcessService.startLoader(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartLoader_WithMetaData_NullScac() {
        String expectedResult = "SCAC code is missing";
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        metaData.setProjections(null);
        
        List<Map> result = osProcessService.startLoader(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartLoader_WithMetaData_InvalidScac() {
        String expectedResult = "SCAC code is invalid";
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "INVALID_SCAC");
        metaData.setProjections(projections);
        
        List<Map> result = osProcessService.startLoader(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartLoader_WithMetaData_Exception() {
        String expectedResult = "Failed submission to SNS";
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "SCAC1");
        metaData.setProjections(projections);
        
        doThrow(new RuntimeException("Mocked error")).when(snsClient).sendMessage(anyString(), anyString());
        
        List<Map> result = osProcessService.startLoader(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartOutbound_WithScacList() {
        String expectedResult = "Successfully submitted message to SNS";
        
        List<Map> result = osProcessService.startOutbound(new ArrayList<>(scacsSet1));
        
        assertEquals(2, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartOutbound_WithMetaData() {
        String expectedResult = "Successfully submitted message to SNS";
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "SCAC1");
        metaData.setProjections(projections);
        
        List<Map> result = osProcessService.startOutbound(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartOutbound_WithScacAndInttraCompanyIds() {
        String expectedResult = "Successfully submitted message to SNS";
        List<String> scacCodes = Arrays.asList("SCAC1");
        String inttraCompanyIds = "123,456";
        
        List<Map> result = osProcessService.startOutbound(scacCodes, inttraCompanyIds);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartOutbound_WithScacAndInttraCompanyIds_InvalidScac() {
        String expectedResult = "SCAC code or Inttra Company Id is invalid";
        List<String> scacCodes = Arrays.asList("INVALID_SCAC");
        String inttraCompanyIds = "123,456";
        
        List<Map> result = osProcessService.startOutbound(scacCodes, inttraCompanyIds);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartOutbound_WithScacAndInttraCompanyIds_Exception() {
        String expectedResult = "Failed submission to SNS";
        List<String> scacCodes = Arrays.asList("SCAC1");
        String inttraCompanyIds = "123,456";
        
        doThrow(new RuntimeException("Mocked error")).when(snsClient).sendMessage(anyString(), anyString());
        
        List<Map> result = osProcessService.startOutbound(scacCodes, inttraCompanyIds);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartAggregator_WithScacList() {
        String expectedResult = "Successfully submitted message to SNS";
        SNSConfig snsConfig = new SNSConfig();
        snsConfig.setOceanSchedulesStagingArn(STAGING_TOPIC);
        snsConfig.setOceanSchedulesLoaderArn(LOADER_TOPIC);
        snsConfig.setOceanSchedulesOutboundArn(OUTBOUND_TOPIC);
        snsConfig.setOceanSchedulesAggregatorArn("aggregatorArn");
        OceanSchedulesConfig oceanSchedulesConfig = new OceanSchedulesConfig();
        oceanSchedulesConfig.setSNSConfig(snsConfig);
        osProcessService = new OSProcessService(carrierService, snsClient, oceanSchedulesConfig);
        
        List<Map> result = osProcessService.startAggregator(new ArrayList<>(scacsSet1));
        
        assertEquals(2, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartAggregator_WithMetaData() {
        String expectedResult = "Successfully submitted message to SNS";
        SNSConfig snsConfig = new SNSConfig();
        snsConfig.setOceanSchedulesStagingArn(STAGING_TOPIC);
        snsConfig.setOceanSchedulesLoaderArn(LOADER_TOPIC);
        snsConfig.setOceanSchedulesOutboundArn(OUTBOUND_TOPIC);
        snsConfig.setOceanSchedulesAggregatorArn("aggregatorArn");
        OceanSchedulesConfig oceanSchedulesConfig = new OceanSchedulesConfig();
        oceanSchedulesConfig.setSNSConfig(snsConfig);
        osProcessService = new OSProcessService(carrierService, snsClient, oceanSchedulesConfig);
        
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "SCAC1");
        metaData.setProjections(projections);
        
        List<Map> result = osProcessService.startAggregator(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartAggregator_WithMetaData_NullScac() {
        String expectedResult = "SCAC code is missing";
        SNSConfig snsConfig = new SNSConfig();
        snsConfig.setOceanSchedulesStagingArn(STAGING_TOPIC);
        snsConfig.setOceanSchedulesLoaderArn(LOADER_TOPIC);
        snsConfig.setOceanSchedulesOutboundArn(OUTBOUND_TOPIC);
        snsConfig.setOceanSchedulesAggregatorArn("aggregatorArn");
        OceanSchedulesConfig oceanSchedulesConfig = new OceanSchedulesConfig();
        oceanSchedulesConfig.setSNSConfig(snsConfig);
        osProcessService = new OSProcessService(carrierService, snsClient, oceanSchedulesConfig);
        
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        metaData.setProjections(null);
        
        List<Map> result = osProcessService.startAggregator(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartAggregator_WithMetaData_Exception() {
        String expectedResult = "Failed submission to SNS";
        SNSConfig snsConfig = new SNSConfig();
        snsConfig.setOceanSchedulesStagingArn(STAGING_TOPIC);
        snsConfig.setOceanSchedulesLoaderArn(LOADER_TOPIC);
        snsConfig.setOceanSchedulesOutboundArn(OUTBOUND_TOPIC);
        snsConfig.setOceanSchedulesAggregatorArn("aggregatorArn");
        OceanSchedulesConfig oceanSchedulesConfig = new OceanSchedulesConfig();
        oceanSchedulesConfig.setSNSConfig(snsConfig);
        osProcessService = new OSProcessService(carrierService, snsClient, oceanSchedulesConfig);
        
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "SCAC1");
        metaData.setProjections(projections);
        
        doThrow(new RuntimeException("Mocked error")).when(snsClient).sendMessage(anyString(), anyString());
        
        List<Map> result = osProcessService.startAggregator(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartLoader_WithApiScacs() {
        String expectedResult = "Successfully submitted message to SNS";
        Set<String> apiScacs = new HashSet<>(Arrays.asList("SCAC3"));
        when(carrierService.getCarrierScacCodesByApiData()).thenReturn(apiScacs);
        
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "SCAC3");
        metaData.setProjections(projections);
        
        List<Map> result = osProcessService.startLoader(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartOutbound_WithMetaData_NullScac() {
        String expectedResult = "SCAC code is missing";
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        metaData.setProjections(null);
        
        List<Map> result = osProcessService.startOutbound(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartOutbound_WithMetaData_InvalidScac() {
        String expectedResult = "SCAC code is invalid";
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "INVALID_SCAC");
        metaData.setProjections(projections);
        
        List<Map> result = osProcessService.startOutbound(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStartOutbound_WithMetaData_Exception() {
        String expectedResult = "Failed submission to SNS";
        com.inttra.mercury.oceanschedules.util.sns.model.MetaData metaData = new com.inttra.mercury.oceanschedules.util.sns.model.MetaData();
        Map<String, String> projections = new HashMap<>();
        projections.put("scac", "SCAC1");
        metaData.setProjections(projections);
        
        doThrow(new RuntimeException("Mocked error")).when(snsClient).sendMessage(anyString(), anyString());
        
        List<Map> result = osProcessService.startOutbound(metaData);
        
        assertEquals(1, result.size());
        CutoffOffset.OSProcessStatus status = (CutoffOffset.OSProcessStatus)result.get(0).values().stream().findFirst().get();
        assertEquals(expectedResult, status.getStatus());
    }

}