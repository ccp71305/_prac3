package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import java.util.List;
import java.util.Map;
import org.junit.Assert;
import org.junit.Test;

/**
 * test class for the TranslatorService
 *
 */
public class TranslatorServiceTest {

    private final TranslatorService translatorService;
    private final TranslatorServiceMockUp translatorServiceMockUp;

    public TranslatorServiceTest() {
        translatorService = new TranslatorService();
        translatorServiceMockUp = new TranslatorServiceMockUp();
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null all
     */
    @Test
    public void testTranslateCarrierSchedulesNullAll() {
        System.out.println("testTranslateCarrierSchedulesNullAll");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesSuccessMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, null);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE", MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null apiOwner
     */
    @Test
    public void testTranslateCarrierSchedulesNullApiOwner() {
        System.out.println("testTranslateCarrierSchedulesNullApiOwner");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesSuccessMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, translatorServiceMockUp.getDummyElasticScheduleList());
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE", MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.getErrorCode(), errorCode);
    }

    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null scheduleData
     */
    @Test
    public void testTranslateCarrierSchedulesNullScheduleData() {
        System.out.println("testTranslateCarrierSchedulesNullScheduleData");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesSuccessMockUp();
        List<Schedule> result = translatorService.translateCarrierSchedules(ResourceOwner.INTTRA.getOwner(), null);
        String expectedScacInSchedule = translatorServiceMockUp.getDummyScheduleList().get(0).getScac();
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
        List<Schedule> result = translatorService.translateCarrierSchedules(ResourceOwner.INTTRA.getOwner(), translatorServiceMockUp.getDummyElasticScheduleList());
        String expectedScacInSchedule = translatorServiceMockUp.getDummyScheduleList().get(0).getScac();
        Assert.assertEquals("Expected ", result.get(0).getScac(), expectedScacInSchedule);
    }
    
    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null all with null ScheduleTranslatorFunction response
     */
    @Test
    public void testTranslateCarrierSchedulesNullAllNullTranslate() {
        System.out.println("testTranslateCarrierSchedulesNullAllNullTranslate");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullApplyMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, null);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE", MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null apiOwner with null ScheduleTranslatorFunction response
     */
    @Test
    public void testTranslateCarrierSchedulesNullApiOwnerNullTranslate() {
        System.out.println("testTranslateCarrierSchedulesNullApiOwnerNullTranslate");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullApplyMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, translatorServiceMockUp.getDummyElasticScheduleList());
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE", MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null scheduleData with null ScheduleTranslatorFunction response
     */
    @Test
    public void testTranslateCarrierSchedulesNullScheduleDataNullTranslate() {
        System.out.println("testTranslateCarrierSchedulesNullScheduleDataNullTranslate");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullApplyMockUp();
        List<Schedule> result = translatorService.translateCarrierSchedules(ResourceOwner.INTTRA.getOwner(), null);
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
        List<Schedule> result = translatorService.translateCarrierSchedules(ResourceOwner.INTTRA.getOwner(), translatorServiceMockUp.getDummyElasticScheduleList());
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
        Map<String, String> carrierToScacMapping = null;
        translatorService.replaceCarrierIdWithScacCodes(scheduleData, carrierToScacMapping);
        Assert.assertEquals("Expected null response ", null, scheduleData);
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null all with null extract default schedule hits
     */
    @Test
    public void testTranslateCarrierSchedulesNullAllNullExtract() {
        System.out.println("testTranslateCarrierSchedulesNullAllNullExtract");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullExtractMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, null);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE", MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null apiOwner with null extract default schedule hits
     */
    @Test
    public void testTranslateCarrierSchedulesNullApiOwnerNullExtract() {
        System.out.println("testTranslateCarrierSchedulesNullApiOwnerNullExtract");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullExtractMockUp();
        int errorCode = 999999999;
        try {
            translatorService.translateCarrierSchedules(null, translatorServiceMockUp.getDummyElasticScheduleList());
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected SCHEDULE_TRANSLATOR_NOT_AVAILABLE", MercuryOSServiceException.MER_OSSVC_EX.SCHEDULE_TRANSLATOR_NOT_AVAILABLE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of translateCarrierSchedules method, of class TranslatorService.
     * null scheduleData with null extract default schedule hits
     */
    @Test
    public void testTranslateCarrierSchedulesNullScheduleDataNullExtract() {
        System.out.println("testTranslateCarrierSchedulesNullScheduleDataNullExtract");
        translatorServiceMockUp.initializeTranslateCarrierSchedulesNullExtractMockUp();
        List<Schedule> result = translatorService.translateCarrierSchedules(ResourceOwner.INTTRA.getOwner(), null);
        String expectedScacInSchedule = translatorServiceMockUp.getDummyScheduleList().get(0).getScac();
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
        List<Schedule> result = translatorService.translateCarrierSchedules(ResourceOwner.INTTRA.getOwner(), translatorServiceMockUp.getDummyElasticScheduleList());
        String expectedScacInSchedule = translatorServiceMockUp.getDummyScheduleList().get(0).getScac();
        Assert.assertEquals("Expected ", result.get(0).getScac(), expectedScacInSchedule);
    }
}
