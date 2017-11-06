package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategy;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategyMockUp;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * test class for the TranslatorService
 */
@RunWith(JMockit.class)
public class TranslatorServiceTest {

    private TranslatorService translatorService;
    private TranslatorServiceMockUp translatorServiceMockUp;
    private ApiAggregationStrategy apiAggregationStrategy;
    private ApiAggregationStrategyMockUp apiAggregationStrategyMockUp;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private CutoffOffsetService cutoffOffsetService;

    private ServiceLocator serviceLocatorMockUp;

    public TranslatorServiceTest() {
    }

    @Before
    public void setUp() {
        apiAggregationStrategyMockUp = new ApiAggregationStrategyMockUp();
        serviceLocatorMockUp = apiAggregationStrategyMockUp.
                initializeServiceLocatorAllCarriersMockUp();
        apiAggregationStrategy = new ApiAggregationStrategy(geographyClient, cutoffOffsetService,
                serviceLocatorMockUp);
        translatorService = new TranslatorService(apiAggregationStrategy);
        translatorServiceMockUp = new TranslatorServiceMockUp();
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null all
     */
    @Test(expected = NullPointerException.class)
    public void testTranslateCarrierSchedulesNullAll() throws NullPointerException {
        System.out.println("testTranslateCarrierSchedulesNullAll");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesSuccessMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, null);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE",
                MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null apiOwner
     */
    @Test(expected = NullPointerException.class)
    public void testTranslateCarrierSchedulesNullApiOwner() throws NullPointerException {
        System.out.println("testTranslateCarrierSchedulesNullApiOwner");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesSuccessMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, translatorServiceMockUp.
                    getDummyElasticScheduleList());
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE",
                MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null scheduleData
     */
    @Test
    public void testTranslateCarrierSchedulesNullScheduleData() {
        System.out.println("testTranslateCarrierSchedulesNullScheduleData");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesSuccessMockUp();
        List<Schedule> result = translatorService.translateCarrierSchedules(translatorServiceMockUp.
                getInttraFallBackResource(), null);
        String expectedScacInSchedule = translatorServiceMockUp.getDummyScheduleList().get(0).
                getScac();
        Assert.assertEquals("Expected ", result.get(0).getScac(), expectedScacInSchedule);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * success
     */
    @Test
    public void testTranslateCarrierSchedulesSuccess() {
        System.out.println("testTranslateCarrierSchedulesSuccess");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesSuccessMockUp();
        List<Schedule> result = translatorService.translateCarrierSchedules(translatorServiceMockUp.
                getInttraFallBackResource(), translatorServiceMockUp.getDummyElasticScheduleList());
        String expectedScacInSchedule = translatorServiceMockUp.getDummyScheduleList().get(0).
                getScac();
        Assert.assertEquals("Expected ", result.get(0).getScac(), expectedScacInSchedule);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null all with null ScheduleTranslatorFunction response
     */
    @Test(expected = NullPointerException.class)
    public void testTranslateCarrierSchedulesNullAllNullTranslate() throws NullPointerException {
        System.out.println("testTranslateCarrierSchedulesNullAllNullTranslate");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullApplyMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, null);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE",
                MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null apiOwner with null ScheduleTranslatorFunction response
     */
    @Test(expected = NullPointerException.class)
    public void testTranslateCarrierSchedulesNullApiOwnerNullTranslate() throws NullPointerException {
        System.out.println("testTranslateCarrierSchedulesNullApiOwnerNullTranslate");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullApplyMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, translatorServiceMockUp.
                    getDummyElasticScheduleList());
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE",
                MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null scheduleData with null ScheduleTranslatorFunction response
     */
    @Test
    public void testTranslateCarrierSchedulesNullScheduleDataNullTranslate() {
        System.out.println("testTranslateCarrierSchedulesNullScheduleDataNullTranslate");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullApplyMockUp();
        List<Schedule> result = translatorService.translateCarrierSchedules(translatorServiceMockUp.
                getInttraFallBackResource(), null);
        Assert.assertEquals("Expected null response ", null, result);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * success with null ScheduleTranslatorFunction response
     */
    @Test
    public void testTranslateCarrierSchedulesSuccessNullTranslate() {
        System.out.println("testTranslateCarrierSchedulesSuccessNullTranslate");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullApplyMockUp();
        List<Schedule> result = translatorService.translateCarrierSchedules(translatorServiceMockUp.
                getInttraFallBackResource(), translatorServiceMockUp.getDummyElasticScheduleList());
        Assert.assertEquals("Expected null response ", null, result);
    }

    /**
     * Test of replaceCarrierIdWithScacCodes method, of class TranslatorService.
     * null all
     */
    @Test
    public void testReplaceCarrierIdWithScacCodesNullAll() {
        System.out.println("testReplaceCarrierIdWithScacCodesNullAll");
        List<Schedule> scheduleData = null;
        Map<String, CarrierData> carrierToCarrierDataMapping = null;
        Deencapsulation.invoke(translatorService, "replaceCarrierIdWithScacCodes",
                new Class<?>[]{List.class, Map.class}, scheduleData, carrierToCarrierDataMapping);
        Assert.assertEquals("Expected null response ", null, scheduleData);
    }

    /**
     * Test of replaceCarrierIdWithScacCodes method, of class TranslatorService.
     * empty all
     */
    @Test
    public void testReplaceCarrierIdWithScacCodesEmptyAll() {
        System.out.println("testReplaceCarrierIdWithScacCodesEmptyAll");
        List<Schedule> scheduleData = new ArrayList<>();
        Map<String, CarrierData> carrierToCarrierDataMapping = new HashMap<>();
        Deencapsulation.invoke(translatorService, "replaceCarrierIdWithScacCodes",
                new Class<?>[]{List.class, Map.class}, scheduleData, carrierToCarrierDataMapping);
        Assert.assertEquals("Expected empty response ", 0, scheduleData.size());
    }

    /**
     * Test of replaceCarrierIdWithScacCodes method, of class TranslatorService.
     * null scheduleData
     */
    @Test
    public void testReplaceCarrierIdWithScacCodesNullScheduleData() {
        System.out.println("testReplaceCarrierIdWithScacCodesNullScheduleData");
        List<Schedule> scheduleData = null;
        Map<String, CarrierData> carrierToCarrierDataMapping = new HashMap();
        Deencapsulation.invoke(translatorService, "replaceCarrierIdWithScacCodes",
                new Class<?>[]{List.class, Map.class}, scheduleData, carrierToCarrierDataMapping);
        Assert.assertEquals("Expected null response ", null, scheduleData);
    }

    /**
     * Test of replaceCarrierIdWithScacCodes method, of class TranslatorService.
     * null carrierToScacMapping
     */
    @Test
    public void testReplaceCarrierIdWithScacCodesNullCarrierToScacMapping() {
        System.out.println("testReplaceCarrierIdWithScacCodesNullCarrierToScacMapping");
        List<Schedule> scheduleData = translatorServiceMockUp.getDummyScheduleList();
        String scac = scheduleData.get(0).getScac();
        Map<String, CarrierData> carrierToCarrierDataMapping = null;
        Deencapsulation.invoke(translatorService, "replaceCarrierIdWithScacCodes",
                new Class<?>[]{List.class, Map.class}, scheduleData, carrierToCarrierDataMapping);
        Assert.
                assertEquals("Expected schedule data unchanged ", scac, scheduleData.get(0).
                        getScac());
    }

    /**
     * Test of replaceCarrierIdWithScacCodes method, of class TranslatorService.
     * success
     */
    @Test
    public void testReplaceCarrierIdWithScacCodesSuccess() {
        System.out.println("testReplaceCarrierIdWithScacCodesSuccess");
        List<Schedule> scheduleData = translatorServiceMockUp.getDummyScheduleList();
        String scac = scheduleData.get(0).getScac();
        Map<String, CarrierData> carrierToCarrierDataMapping = new HashMap<>();
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("3");
        carrierData.setScacCode("SCAC1001");
        carrierToCarrierDataMapping.put("3", carrierData);
        Deencapsulation.invoke(translatorService, "replaceCarrierIdWithScacCodes",
                new Class<?>[]{List.class, Map.class}, scheduleData, carrierToCarrierDataMapping);
        Assert.assertEquals("Expected schedule data changed ", "SCAC1001", scheduleData.get(0).
                getScac());
    }

    /**
     * Test of replaceCarrierIdWithScacCodes method, of class TranslatorService.
     * success without replacement
     */
    @Test
    public void testReplaceCarrierIdWithScacCodesSuccessWithoutReplacement() {
        System.out.println("testReplaceCarrierIdWithScacCodesSuccessWithoutReplacement");
        List<Schedule> scheduleData = translatorServiceMockUp.getDummyScheduleList();
        Map<String, CarrierData> carrierToCarrierDataMapping = new HashMap<>();
        Deencapsulation.invoke(translatorService, "replaceCarrierIdWithScacCodes",
                new Class<?>[]{List.class, Map.class}, scheduleData, carrierToCarrierDataMapping);
        Assert.assertEquals("Expected schedule data unchanged ", "SCAC1001", scheduleData.get(0).
                getScac());
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null all with null extract default schedule hits
     */
    @Test(expected = NullPointerException.class)
    public void testTranslateCarrierSchedulesNullAllNullExtract() throws NullPointerException {
        System.out.println("testTranslateCarrierSchedulesNullAllNullExtract");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullExtractMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, null);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE",
                MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null apiOwner with null extract default schedule hits
     */
    @Test(expected = NullPointerException.class)
    public void testTranslateCarrierSchedulesNullApiOwnerNullExtract() throws NullPointerException {
        System.out.println("testTranslateCarrierSchedulesNullApiOwnerNullExtract");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullExtractMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, translatorServiceMockUp.
                    getDummyElasticScheduleList());
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE",
                MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null scheduleData with null extract default schedule hits
     */
    @Test
    public void testTranslateCarrierSchedulesNullScheduleDataNullExtract() {
        System.out.println("testTranslateCarrierSchedulesNullScheduleDataNullExtract");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullExtractMockUp();
        List<Schedule> result = translatorService.translateCarrierSchedules(translatorServiceMockUp.
                getInttraFallBackResource(), null);
        String expectedScacInSchedule = translatorServiceMockUp.getDummyScheduleList().get(0).
                getScac();
        Assert.assertEquals("Expected ", result.get(0).getScac(), expectedScacInSchedule);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * success with null ScheduleTranslatorFunction response
     */
    @Test
    public void testTranslateCarrierSchedulesSuccessNullExtract() {
        System.out.println("testTranslateCarrierSchedulesSuccessNullExtract");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullExtractMockUp();
        List<Schedule> result = translatorService.translateCarrierSchedules(translatorServiceMockUp.
                getInttraFallBackResource(), translatorServiceMockUp.getDummyElasticScheduleList());
        String expectedScacInSchedule = translatorServiceMockUp.getDummyScheduleList().get(0).
                getScac();
        Assert.assertEquals("Expected ", result.get(0).getScac(), expectedScacInSchedule);
    }

    /**
     * Test of extractDefaultCarrierScheduleResultHits method, of class
     * TranslatorService. null all
     */
    @Test
    public void testExtractDefaultCarrierScheduleResultHitsNullAll() {
        System.out.println("testExtractDefaultCarrierScheduleResultHitsNullAll");
        List<Map> list = null;
        List<Map> result = Deencapsulation.invoke(translatorService,
                "extractDefaultCarrierScheduleResultHits",
                new Class<?>[]{List.class}, list);
        Assert.assertEquals("Expected null result ", null, result);
    }

    /**
     * Test of extractDefaultCarrierScheduleResultHits method, of class
     * TranslatorService. empty scheduleDataMap
     */
    @Test
    public void testExtractDefaultCarrierScheduleResultHitsEmptyMap() {
        System.out.println("testExtractDefaultCarrierScheduleResultHitsEmptyMap");
        List<Map> scheduleDataMap = new ArrayList<>();
        List<Map> result = Deencapsulation.invoke(translatorService,
                "extractDefaultCarrierScheduleResultHits",
                new Class<?>[]{List.class}, scheduleDataMap);
        Assert.assertEquals("Expected null result ", null, result);
    }

    /**
     * Test of extractDefaultCarrierScheduleResultHits method, of class
     * TranslatorService. success
     */
    @Test
    public void testExtractDefaultCarrierScheduleResultHitsSuccess() {
        System.out.println("testExtractDefaultCarrierScheduleResultHitsSuccess");
        ObjectMapper objectMapper = translatorServiceMockUp.getObjectMapper();
        JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class);
        try {
            List<Map> scheduleDataMap = objectMapper.readValue(new File(translatorServiceMockUp.
                    getElasticPayloadExampleJsonFilePath()), type);
            List<Map> result = Deencapsulation.invoke(translatorService,
                    "extractDefaultCarrierScheduleResultHits",
                    new Class<?>[]{List.class}, scheduleDataMap);
            Assert.assertEquals("Expected 35 hits returned in result ", 35, result.size());
        } catch (IOException ex) {
            Assert.fail("IOException occurred reading json file -> " + ex.getMessage());
        }
    }
}
