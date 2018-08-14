package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import junit.framework.Assert;
import org.junit.Test;

/**
 * Test class for the ShortenedScheduleIdPreference class
 *
 */
public class ShortenedScheduleIdPreferenceTest {

    public ShortenedScheduleIdPreferenceTest() {
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference.
     */
    @Test(expected = NullPointerException.class)
    public void testShortenedScheduleIdPreferenceNullSummary() {
        System.out.println("testShortenedScheduleIdPreferenceNullSummary");
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(null);
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * null accept, null port pair
     */
    @Test(expected = NullPointerException.class)
    public void testGetExportPreferenceFilterNullAcceptNullPortPair() {
        System.out.println("testGetExportPreferenceFilterNullAcceptNullPortPair");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(new ScheduleExportSummary(scheduleExportRequest));
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * null accept, shortened scheduleId
     */
    @Test()
    public void testGetExportPreferenceFilterNullAcceptShortenedScheduleId() {
        System.out.println("testGetExportPreferenceFilterNullAcceptShortenedScheduleId");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(new ScheduleExportSummary(scheduleExportRequest));
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(new SparkPortPairSchedule());
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * accept false, null port pair
     */
    @Test(expected = NullPointerException.class)
    public void testGetExportPreferenceFilterAcceptFalseNullPortPair() {
        System.out.println("testGetExportPreferenceFilterAcceptFalseNullPortPair");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(false);
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(scheduleExportSummary);
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * accept false, shortened scheduleId
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptFalseShortenedScheduleId() {
        System.out.println("testGetExportPreferenceFilterAcceptFalseShortenedScheduleId");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(false);
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(scheduleExportSummary);
        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setShortenedScheduleId(1234L);
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * accept false, null shortened scheduleId
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptFalseNullShortenedScheduleId() {
        System.out.println("testGetExportPreferenceFilterAcceptFalseNullShortenedScheduleId");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(false);
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(scheduleExportSummary);
        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setShortenedScheduleId(1234L);
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * accept true, shortened scheduleId
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptTrueShortenedScheduleId() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueShortenedScheduleId");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(true);
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(scheduleExportSummary);
        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setShortenedScheduleId(1234L);
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * accept true, null shortened scheduleId
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptTrueNullShortenedScheduleId() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueNullShortenedScheduleId");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(true);
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(scheduleExportSummary);
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(new SparkPortPairSchedule());
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * accept true, shortened scheduleId greater than 17 characters
     */
    /*@Test()
    public void testGetExportPreferenceFilterAcceptTrueShortenedScheduleIdGreater17Char() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueNullShortenedScheduleIdGreater17Char");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(true);
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(scheduleExportSummary);
        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setShortenedScheduleId(123412341234123456L);
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertFalse(result);
    }*/

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * accept true, shortened scheduleId equal to 17 characters
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptTrueShortenedScheduleIdEquals17Char() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueNullShortenedScheduleIdEquals17Char");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(true);
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(scheduleExportSummary);
        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setShortenedScheduleId(12341234123412345L);
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class ShortenedScheduleIdPreference
     * accept true, shortened scheduleId less than 17 characters
     */
    @Test()
    public void testGetExportPreferenceFilterAcceptTrueShortenedScheduleIdLessThan17Char() {
        System.out.println("testGetExportPreferenceFilterAcceptTrueNullShortenedScheduleIdLessThan17Char");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(true);
        ShortenedScheduleIdPreference shortenedScheduleIdPreference = new ShortenedScheduleIdPreference(scheduleExportSummary);
        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setShortenedScheduleId(12341234123412345L);
        boolean result = shortenedScheduleIdPreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }
}
