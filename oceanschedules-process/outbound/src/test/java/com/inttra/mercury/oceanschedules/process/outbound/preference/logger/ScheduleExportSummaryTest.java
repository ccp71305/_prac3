package com.inttra.mercury.oceanschedules.process.outbound.preference.logger;

import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.HashSet;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the ScheduleExportSummary class
 *
 */
@RunWith(JMockit.class)
public class ScheduleExportSummaryTest {

    public ScheduleExportSummaryTest() {
    }

    @Test
    public void testScheduleExportSummary() {
        System.out.println("ScheduleExportSummary");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
    }

    /**
     * Test of getExportStartTime method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetExportStartTime() {
        System.out.println("getExportStartTime");
        ZonedDateTime currentTime = ZonedDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary();
        ZonedDateTime exportStartTime = summary.getExportStartTime();
        Assert.assertTrue(exportStartTime.isBefore(currentTime.plusSeconds(1L)) &&
                exportStartTime.isAfter(currentTime.minusSeconds(1L)));
    }

    /**
     * Test of getScheduleProcessingStartTime method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetScheduleProcessingStartTime() {
        System.out.println("testGetScheduleProcessingStartTime");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        Assert.assertEquals("Schedule processing start time match", currentTime, summary.getScheduleProcessingStartTime());
    }

    /**
     * Test of setScheduleProcessingStartTime method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetScheduleProcessingStartTime() {
        System.out.println("setScheduleProcessingStartTime");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary();
        summary.setScheduleProcessingStartTime(currentTime);
        Assert.assertEquals("Export start time match", currentTime, summary.getScheduleProcessingStartTime());
    }

    /**
     * Test of getIncludeCarrierScacs method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetIncludeCarrierScacs() {
        System.out.println("getIncludeCarrierScacs");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        Assert.assertEquals("Carrier scacs object should match", 0, summary.getIncludeCarrierScacs().size());
    }

    /**
     * Test of setIncludeCarrierScacs method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetIncludeCarrierScacs() {
        System.out.println("setIncludeCarrierScacs");
        ScheduleExportSummary summary = new ScheduleExportSummary();
        summary.setIncludeCarrierScacs(Sets.newHashSet("USNYC"));
        Assert.assertEquals("Port combination object should match", 1, summary.getIncludeCarrierScacs().size());
    }

    /**
     * Test of getIncludePortCombinations method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetIncludePortCombinations() {
        System.out.println("getIncludePortCombinations");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        Assert.assertEquals("Port combination object should match", 0, summary.getIncludePortCombinations().size());
    }

    /**
     * Test of setIncludePortCombinations method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetIncludePortCombinations() {
        System.out.println("setIncludePortCombinations");
        ScheduleExportSummary summary = new ScheduleExportSummary();
        summary.setIncludePortCombinations(Sets.newHashSet(new PortCombination("USNYC", "USFLL")));
        Assert.assertEquals("Port combination object should match", 1, summary.getIncludePortCombinations().size());
    }

    /**
     * Test of getAcceptFutureDepartureDate method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetAcceptFutureDepartureDate() {
        System.out.println("getAcceptFutureDepartureDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        Assert.assertTrue(summary.getAcceptFutureDepartureDate());
    }

    /**
     * Test of setAcceptFutureDepartureDate method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetAcceptFutureDepartureDate() {
        System.out.println("setAcceptFutureDepartureDate");
        ScheduleExportSummary summary = new ScheduleExportSummary();
        summary.setAcceptFutureDepartureDate(true);
        Assert.assertTrue(summary.getAcceptFutureDepartureDate());
    }

    /**
     * Test of getFutureDepartureDateWeeksOut method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetFutureDepartureDateWeeksOut() {
        System.out.println("getFutureDepartureDateWeeksOut");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 8, true, true, true);
        Assert.assertEquals("Future departure date weeks out must match", 8, summary.getFutureDepartureDateWeeksOut());
    }

    /**
     * Test of setFutureDepartureDateWeeksOut method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetFutureDepartureDateWeeksOut() {
        System.out.println("setFutureDepartureDateWeeksOut");
        ScheduleExportSummary summary = new ScheduleExportSummary();
        summary.setFutureDepartureDateWeeksOut(4);
        Assert.assertEquals("Future departure date weeks out must match", 4, summary.getFutureDepartureDateWeeksOut());
    }

    /**
     * Test of getAcceptFutureArrivalDate method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetAcceptFutureArrivalDate() {
        System.out.println("getAcceptFutureArrivalDate");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        Assert.assertTrue(summary.getAcceptFutureArrivalDate());
    }

    /**
     * Test of setAcceptFutureArrivalDate method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetAcceptFutureArrivalDate() {
        System.out.println("setAcceptFutureArrivalDate");
        ScheduleExportSummary summary = new ScheduleExportSummary();
        summary.setAcceptFutureArrivalDate(true);
        Assert.assertTrue(summary.getAcceptFutureArrivalDate());
    }

    /**
     * Test of getAcceptSingleVoyageNumber method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetAcceptSingleVoyageNumber() {
        System.out.println("getAcceptSingleVoyageNumber");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        Assert.assertTrue(summary.getAcceptSingleVoyageNumber());
    }

    /**
     * Test of setAcceptSingleVoyageNumber method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetAcceptSingleVoyageNumber() {
        System.out.println("setAcceptSingleVoyageNumber");
        ScheduleExportSummary summary = new ScheduleExportSummary();
        summary.setAcceptSingleVoyageNumber(true);
        Assert.assertTrue(summary.getAcceptSingleVoyageNumber());
    }

    /**
     * Test of getAcceptOnlyShortenedScheduleIds method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetAcceptOnlyShortenedScheduleIds() {
        System.out.println("testGetAcceptOnlyShortenedScheduleIds");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        Assert.assertTrue(summary.getAcceptOnlyShortenedScheduleIds());
    }

    /**
     * Test of setAcceptOnlyShortenedScheduleIds method, of class ScheduleExportSummary.
     */
    @Test
    public void testSetAcceptOnlyShortenedScheduleIds() {
        System.out.println("testSetAcceptOnlyShortenedScheduleIds");
        ScheduleExportSummary summary = new ScheduleExportSummary();
        summary.setAcceptOnlyShortenedScheduleIds(true);
        Assert.assertTrue(summary.getAcceptOnlyShortenedScheduleIds());
    }

    /**
     * Test of getMessages method, of class ScheduleExportSummary.
     */
    @Test
    public void testGetMessagesSuccess() {
        System.out.println("getMessages");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        Assert.assertEquals("Empty messages", 0, summary.getMessages().size());
    }

    /**
     * Test of addMessage method, of class ScheduleExportSummary.
     */
    @Test
    public void testAddMessageSuccess() {
        System.out.println("addMessageSuccess");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        summary.addMessage("Hello");
        Assert.assertEquals("Message should match", "Hello", summary.getMessages().get(0));
    }

    /**
     * Test of addMessage method, of class ScheduleExportSummary.
     */
    @Test
    public void testAddMessageEmpty() {
        System.out.println("addMessageNull");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        summary.addMessage(null);
        Assert.assertEquals("Message should be empty", 0, summary.getMessages().size());
    }

    /**
     * Test of addMessage method, of class ScheduleExportSummary.
     */
    @Test
    public void testAddMessageNull() {
        System.out.println("addMessageEmpty");
        LocalDateTime currentTime = LocalDateTime.now();
        ScheduleExportSummary summary = new ScheduleExportSummary(currentTime, new HashSet<>(), new HashSet<>(), true, 0, true, true, true);
        summary.addMessage("");
        Assert.assertEquals("Message should be empty", 0, summary.getMessages().size());
    }
}
