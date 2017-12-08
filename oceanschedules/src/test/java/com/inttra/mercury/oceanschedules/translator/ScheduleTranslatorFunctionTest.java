package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import junit.framework.Assert;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * test class for ScheduleTranslatorFunction.class
 *
 */
@RunWith(JMockit.class)
public class ScheduleTranslatorFunctionTest {

    private ScheduleTranslatorFunctionMockUp scheduleTranslatorFunctionMockUp;

    private final ScheduleTranslatorFunction defaultScheduleTranslatorFunction =
            new ScheduleTranslatorFunction();

    public ScheduleTranslatorFunctionTest() {
    }

    @Before
    public void setUp() {
        scheduleTranslatorFunctionMockUp = new ScheduleTranslatorFunctionMockUp();
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. null scheduleDataList
     */
    @Test
    public void testApplyDefaultNullScheduleDataList() {
        System.out.println("testApplyDefaultNullScheduleDataList");
        scheduleTranslatorFunctionMockUp.initializeApplySuccessMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(null);
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. empty scheduleDataList
     */
    @Test
    public void testApplyDefaultEmptyScheduleDataList() {
        System.out.println("testApplyDefaultEmptyScheduleDataList");
        scheduleTranslatorFunctionMockUp.initializeApplySuccessMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(new ArrayList<>());
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. success
     */
    @Test
    public void testApplyDefaultTranslatorSuccess() {
        System.out.println("testApplyDefaultTranslatorSuccess");
        scheduleTranslatorFunctionMockUp.initializeApplySuccessMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(
                scheduleTranslatorFunctionMockUp.getDummyElasticScheduleList());
        if (null != result && !result.isEmpty()) {
            Assert.assertEquals("Expected response matches mockUp ", "SCAC1001", result.get(0).
                    getScac());
        } else {
            Assert.fail("No result to assert");
        }
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. null scheduleDataList extract null
     */
    @Test
    public void testApplyDefaultNullScheduleDataExtractNull() {
        System.out.println("testApplyDefaultNullScheduleDataExtractNull");
        scheduleTranslatorFunctionMockUp.initializeApplyExtractNullMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(null);
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. empty scheduleDataList extract
     * null
     */
    @Test
    public void testApplyDefaultEmptyScheduleDataExtractNull() {
        System.out.println("testApplyDefaultEmptyScheduleDataExtractNull");
        scheduleTranslatorFunctionMockUp.initializeApplyExtractNullMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(new ArrayList<>());
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. success extract null
     */
    @Test
    public void testApplyDefaultTranslatorSuccessExtractNull() {
        System.out.println("testApplyDefaultTranslatorSuccessExtractNull");
        scheduleTranslatorFunctionMockUp.initializeApplyExtractNullMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(
                scheduleTranslatorFunctionMockUp.getDummyElasticScheduleList());
        if (null != result) {
            Assert.assertEquals("Expected empty result ", 0, result.size());
        } else {
            Assert.fail("No result to assert");
        }
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. null scheduleDataList null
     * transport legs
     */
    @Test
    public void testApplyDefaultNullScheduleDataNullTransportLegs() {
        System.out.println("testApplyDefaultNullScheduleDataNullTransportLegs");
        scheduleTranslatorFunctionMockUp.initializeApplyNullTransportLegsMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(null);
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. empty scheduleDataList null
     * transport legs
     */
    @Test
    public void testApplyDefaultEmptyScheduleDataNullTransportLegs() {
        System.out.println("testApplyDefaultEmptyScheduleDataNullTransportLegs");
        scheduleTranslatorFunctionMockUp.initializeApplyNullTransportLegsMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(new ArrayList<>());
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. success null transport legs
     */
    @Test
    public void testApplyDefaultTranslatorSuccessNullTransportLegs() {
        System.out.println("testApplyDefaultTranslatorSuccessNullTransportLegs");
        scheduleTranslatorFunctionMockUp.initializeApplyNullTransportLegsMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(
                scheduleTranslatorFunctionMockUp.getDummyElasticScheduleList());
        if (null != result && !result.isEmpty()) {
            Assert.assertEquals("Expected response matches mockUp ", "SCAC1001", result.get(0).
                    getScac());
        } else {
            Assert.fail("No result to assert");
        }
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. null scheduleDataList extract
     * exception
     */
    @Test
    public void testApplyDefaultNullScheduleDataExtractException() {
        System.out.println("testApplyDefaultNullScheduleDataExtractException");
        scheduleTranslatorFunctionMockUp.initializeApplyExtractExceptionMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(null);
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. empty scheduleDataList extract
     * exception
     */
    @Test
    public void testApplyDefaultEmptyScheduleDataExtractException() {
        System.out.println("testApplyDefaultEmptyScheduleDataExtractException");
        scheduleTranslatorFunctionMockUp.initializeApplyExtractExceptionMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(new ArrayList<>());
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. success extract exception
     */
    @Test
    public void testApplyDefaultTranslatorSuccessExtractException() {
        System.out.println("testApplyDefaultTranslatorSuccessExtractException");
        scheduleTranslatorFunctionMockUp.initializeApplyExtractExceptionMockUp();
        int errorCode = 999999999;
        try {
            defaultScheduleTranslatorFunction.translate(scheduleTranslatorFunctionMockUp.
                    getDummyElasticScheduleList());
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected GENERIC_SERVICE_EXCEPTION",
                MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorCode(),
                errorCode);
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. null scheduleDataList exception
     * transport legs
     */
    @Test
    public void testApplyDefaultNullScheduleDataTransportLegsException() {
        System.out.println("testApplyDefaultNullScheduleDataTransportLegsException");
        scheduleTranslatorFunctionMockUp.initializeApplyTransportLegsExceptionMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(null);
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. empty scheduleDataList exception
     * transport legs
     */
    @Test
    public void testApplyDefaultEmptyScheduleDataTransportLegsException() {
        System.out.println("testApplyDefaultEmptyScheduleDataTransportLegsException");
        scheduleTranslatorFunctionMockUp.initializeApplyTransportLegsExceptionMockUp();
        List<Schedule> result = defaultScheduleTranslatorFunction.translate(new ArrayList<>());
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }

    /**
     * Test of apply method, of class ScheduleTranslatorFunction. success exception transport legs
     */
    @Test
    public void testApplyDefaultTranslatorSuccessTransportLegsException() {
        System.out.println("testApplyDefaultTranslatorSuccessTransportLegsException");
        scheduleTranslatorFunctionMockUp.initializeApplyTransportLegsExceptionMockUp();
        int errorCode = 999999999;
        try {
            defaultScheduleTranslatorFunction.translate(scheduleTranslatorFunctionMockUp.
                    getDummyElasticScheduleList());
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected GENERIC_SERVICE_EXCEPTION",
                MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorCode(),
                errorCode);
    }

    /**
     * Test of extractScheduleTranslation method, of class ScheduleTranslatorFunction. null
     * scheduleMap
     */
    @Test
    public void testExtractScheduleTranslationNullScheduleMap() {
        System.out.println("testExtractScheduleTranslationNullScheduleMap");
        scheduleTranslatorFunctionMockUp.initializeExtractScheduleTranslationSuccessMockUp();
        Schedule result = Deencapsulation.invoke(defaultScheduleTranslatorFunction,
                "extractScheduleTranslation",
                new Class<?>[]{Map.class}, (Object) null);
        Assert.assertEquals("Expected null result ", null, result);
    }

    /**
     * Test of extractScheduleTranslation method, of class ScheduleTranslatorFunction. empty
     * scheduleMap
     */
    @Test
    public void testExtractScheduleTranslationEmptyScheduleMap() {
        System.out.println("testExtractScheduleTranslationEmptyScheduleMap");
        ElasticSearchScheduleTranslatorFunction scheduleTranslatorFunction =
                new ElasticSearchScheduleTranslatorFunction();
        Map<String, Object> scheduleMap = new HashMap<>();
        Schedule result = Deencapsulation.invoke(scheduleTranslatorFunction,
                "extractScheduleTranslation",
                new Class<?>[]{Map.class}, scheduleMap);
        Assert.assertEquals("Expected empty result object ", null, result.getScac());
    }

    /**
     * Test of extractScheduleTranslation method, of class ScheduleTranslatorFunction. success
     */
    @Test
    public void testExtractScheduleTranslationSuccess() {
        System.out.println("testExtractScheduleTranslationSuccess");
        ElasticSearchScheduleTranslatorFunction scheduleTranslatorFunction =
                new ElasticSearchScheduleTranslatorFunction();
        Map<String, Object> scheduleMap = new HashMap<>();
        scheduleMap.put("test", "value");
        Schedule result = Deencapsulation.invoke(scheduleTranslatorFunction,
                "extractScheduleTranslation",
                new Class<?>[]{Map.class}, scheduleTranslatorFunctionMockUp.
                        getDummyElasticScheduleList().get(0));
        Assert.assertEquals("Expected empty result object ", null, result.getScac());
    }

    /**
     * Test of extractScheduleTranslation method, of class ScheduleTranslatorFunction.
     * scheduleTranslator exception
     */
    @Test
    public void testExtractScheduleTranslationScheduleTranslatorException() {
        System.out.println("testExtractScheduleTranslationScheduleTranslatorException");
        scheduleTranslatorFunctionMockUp.initializeExtractScheduleTranslationExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(defaultScheduleTranslatorFunction, "extractScheduleTranslation",
                    new Class<?>[]{Map.class}, scheduleTranslatorFunctionMockUp.
                            getDummyElasticScheduleList().get(0));
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected GENERIC_SERVICE_EXCEPTION",
                MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorCode(),
                errorCode);
    }

    /**
     * Test of applyTransportLegTranslation method, of class ScheduleTranslatorFunction. null all
     */
    @Test
    public void testApplyTransportLegTranslationNullAll() {
        System.out.println("testApplyTransportLegTranslationNullAll");
        Schedule schedule = null;
        scheduleTranslatorFunctionMockUp.initializeApplyTransportLegTranslationSuccessMockUp();
        Deencapsulation.invoke(defaultScheduleTranslatorFunction, "applyTransportLegTranslation",
                new Class<?>[]{Schedule.class, List.class}, schedule, (Object) null);
        Assert.assertEquals("Expected null result ", null, schedule);
    }

    /**
     * Test of applyTransportLegTranslation method, of class ScheduleTranslatorFunction. empty all
     */
    @Test
    public void testApplyTransportLegTranslationEmptyAll() {
        System.out.println("testApplyTransportLegTranslationEmptyAll");
        Schedule schedule = new Schedule();
        List<Map<String, Object>> transportLegs = new ArrayList<>();
        scheduleTranslatorFunctionMockUp.initializeApplyTransportLegTranslationSuccessMockUp();
        Deencapsulation.invoke(defaultScheduleTranslatorFunction, "applyTransportLegTranslation",
                new Class<?>[]{Schedule.class, List.class}, schedule, transportLegs);
        Assert.assertEquals("Expected added transport legs in result ",
                scheduleTranslatorFunctionMockUp.getDummyTransportLegList(), schedule.getLegs());
    }

    /**
     * Test of applyTransportLegTranslation method, of class ScheduleTranslatorFunction. null
     * schedule
     */
    @Test
    public void testApplyTransportLegTranslationNullSchedule() {
        System.out.println("testApplyTransportLegTranslationNullSchedule");
        scheduleTranslatorFunctionMockUp.initializeApplyTransportLegTranslationSuccessMockUp();
        Schedule schedule = null;
        Deencapsulation.invoke(defaultScheduleTranslatorFunction, "applyTransportLegTranslation",
                new Class<?>[]{Schedule.class, List.class}, schedule,
                scheduleTranslatorFunctionMockUp.getDummyTransportLegList());
        Assert.assertEquals("Expected null result ", null, schedule);
    }

    /**
     * Test of applyTransportLegTranslation method, of class ScheduleTranslatorFunction. null
     * transportLegList
     */
    @Test
    public void testApplyTransportLegTranslationNullTransportLegList() {
        System.out.println("testApplyTransportLegTranslationNullTransportLegList");
        scheduleTranslatorFunctionMockUp.initializeApplyTransportLegTranslationSuccessMockUp();
        Schedule schedule = new Schedule();
        Deencapsulation.invoke(defaultScheduleTranslatorFunction, "applyTransportLegTranslation",
                new Class<?>[]{Schedule.class, List.class}, schedule, (Object) null);
        Assert.assertEquals("Expected added transport legs in result ",
                scheduleTranslatorFunctionMockUp.getDummyTransportLegList(), schedule.getLegs());
    }

    /**
     * Test of applyTransportLegTranslation method, of class ScheduleTranslatorFunction. empty
     * transportLegList
     */
    @Test
    public void testApplyTransportLegTranslationEmptyTransportLegList() {
        System.out.println("testApplyTransportLegTranslationEmptyTransportLegList");
        scheduleTranslatorFunctionMockUp.initializeApplyTransportLegTranslationSuccessMockUp();
        Schedule schedule = null;
        List<Map> transportLegs = new ArrayList<>();
        Deencapsulation.invoke(defaultScheduleTranslatorFunction, "applyTransportLegTranslation",
                new Class<?>[]{Schedule.class, List.class}, schedule, transportLegs);
        Assert.assertEquals("Expected null result ", null, schedule);
    }

    /**
     * Test of applyTransportLegTranslation method, of class ScheduleTranslatorFunction. success
     */
    @Test
    public void testApplyTransportLegTranslationSuccess() {
        System.out.println("testApplyTransportLegTranslationSuccess");
        scheduleTranslatorFunctionMockUp.initializeApplyTransportLegTranslationSuccessMockUp();
        Schedule schedule = new Schedule();
        Deencapsulation.invoke(defaultScheduleTranslatorFunction, "applyTransportLegTranslation",
                new Class<?>[]{Schedule.class, List.class}, schedule,
                scheduleTranslatorFunctionMockUp.getTransportLegListOfMaps());
        Assert.assertEquals("Expected added transport legs in result ",
                scheduleTranslatorFunctionMockUp.getDummyTransportLegList(), schedule.getLegs());
    }
}
