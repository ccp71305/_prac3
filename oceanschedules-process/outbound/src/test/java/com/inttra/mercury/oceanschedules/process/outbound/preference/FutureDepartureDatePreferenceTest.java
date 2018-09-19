package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.time.LocalDateTime;

import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the FutureDepartureDatePreference class
 */
@RunWith(JMockit.class)
public class FutureDepartureDatePreferenceTest {

    public FutureDepartureDatePreferenceTest() {
    }

    /**
     * Test of FutureDepartureDatePreference method, of class FutureDepartureDatePreference.
     * null ScheduleExportSummary
     */
    @Test(expected = NullPointerException.class)
    public void testFutureDepartureDatePreference() {
        System.out.println("testFutureDepartureDatePreference");
        FutureDepartureDatePreference futureDepartureDatePreference = new FutureDepartureDatePreference(null);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * null start time, null port pair, accept null
     */
    @Test
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptNull() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptNull");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureDepartureDate(null);
        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * null start time, null port pair, accept true
     */
    @Test(expected = NullPointerException.class)
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptTrue() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptTrue");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureDepartureDate(true);
        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * null start time, null port pair, accept false
     */
    public void testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptFalse() {
        System.out.println("testGetExportPreferenceFilterNullStartTimeNullPortPairAcceptFalse");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureDepartureDate(false);
        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(null);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * accept true, past departure date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptTruePastDepartureDate() {
        System.out.println("testGetExportPreferenceFilterAcceptTruePastDepartureDate");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureDepartureDate(true);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);

        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setLoadPortDepartureDate(currentTime.minusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertFalse(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * accept false, past departure date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptFalsePastDepartureDate() {
        System.out.println("testGetExportPreferenceFilterAcceptFalsePastDepartureDate");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureDepartureDate(false);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);

        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setLoadPortDepartureDate(currentTime.minusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * accept true, future departure date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptTrueFutureDepartureDate() {
        System.out.println("testGetExportPreferenceFilterAcceptTruePastDepartureDate");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureDepartureDate(true);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);

        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setLoadPortDepartureDate(currentTime.plusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }

    /**
     * Test of getExportPreferenceFilter method, of class FutureDepartureDatePreference.
     * accept false, future departure date
     */
    @Test
    public void testGetExportPreferenceFilterAcceptFalseFutureDepartureDate() {
        System.out.println("testGetExportPreferenceFilterAcceptFalsePastDepartureDate");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        scheduleExportRequest.setAcceptFutureDepartureDate(false);
        scheduleExportRequest.setScheduleProcessingStartTime(currentTime);

        DeltaPortPairSchedule schedulePortPair = new DeltaPortPairSchedule();
        schedulePortPair.setLoadPortDepartureDate(currentTime.plusHours(1).format(DataFormatter.getPortPairDateTimeFormatter()));

        FutureDepartureDatePreference futureDepartureDatePreference =
                new FutureDepartureDatePreference(scheduleExportSummary);
        boolean result = futureDepartureDatePreference.getExportPreferenceFilter().test(schedulePortPair);
        Assert.assertTrue(result);
    }
}
