package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import java.util.Set;
import java.util.function.Predicate;
import junit.framework.Assert;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the PortCombinationFilterPreference class
 *
 */
@RunWith(JMockit.class)
public class PortCombinationFilterPreferenceTest {

    public PortCombinationFilterPreferenceTest() {
    }

    /**
     * Test of PortCombinationFilterPreference method, of class PortCombinationFilterPreference.
     * null ScheduleExportSummary
     */
    @Test(expected = NullPointerException.class)
    public void testPortCombinationFilterPreferenceNullScheduleExportSummary() throws NullPointerException {
        System.out.println("testPortCombinationFilterPreferenceNullScheduleExportSummary");
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(null);
    }

    /**
     * Test of PortCombinationFilterPreference method, of class PortCombinationFilterPreference.
     * null port combinations
     */
    @Test()
    public void testPortCombinationFilterPreferenceNullPortCombinations() {
        System.out.println("testPortCombinationFilterPreferenceNullPortCombinations");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        PortCombinationFilterPreference carrierPortFilterPreference =
                new PortCombinationFilterPreference(new ScheduleExportSummary(scheduleExportRequest));

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("MSC");
        schedulePortPair.setLoadPortUnLocCode("BRPNG");
        schedulePortPair.setDestinationPortUnLocCode("KRPUS");

        Predicate<SparkPortPairSchedule> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertTrue(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of PortCombinationFilterPreference method, of class PortCombinationFilterPreference.
     * null schedule load port
     */
    @Test()
    public void testPortCombinationFilterPreferenceNullLoadPort() {
        System.out.println("testPortCombinationFilterPreferenceNullLoadPort");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("MSC");
        schedulePortPair.setLoadPortUnLocCode(null);
        schedulePortPair.setDestinationPortUnLocCode("KRPUS");

        Predicate<SparkPortPairSchedule> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of PortCombinationFilterPreference method, of class PortCombinationFilterPreference.
     * null schedule destination port
     */
    @Test()
    public void testPortCombinationFilterPreferenceNullDestinationPort() {
        System.out.println("testPortCombinationFilterPreferenceNullDestinationPort");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("MSC");
        schedulePortPair.setLoadPortUnLocCode("BRPNG");
        schedulePortPair.setDestinationPortUnLocCode(null);

        Predicate<SparkPortPairSchedule> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of PortCombinationFilterPreference method, of class PortCombinationFilterPreference.
     * null schedule load and destination port
     */
    @Test()
    public void testPortCombinationFilterPreferenceNullLoadAndDestinationPort() {
        System.out.println("testPortCombinationFilterPreferenceNullLoadAndDestinationPort");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode(null);
        schedulePortPair.setLoadPortUnLocCode(null);
        schedulePortPair.setDestinationPortUnLocCode(null);

        Predicate<SparkPortPairSchedule> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * Port pair passed
     */
    @Test
    public void testGetFilterPortPairPassed() {
        System.out.println("testGetFilterPortPairPassed");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("MSC");
        schedulePortPair.setLoadPortUnLocCode("BRPNG");
        schedulePortPair.setDestinationPortUnLocCode("KRPUS");

        Predicate<SparkPortPairSchedule> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertTrue(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * No Allowed Port pair
     */
    @Test
    public void testGetFilterPortNoPortPairs() {
        System.out.println("testGetFilterPortNoPortPairs");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet();
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("MSC");
        schedulePortPair.setLoadPortUnLocCode("BRPNG");
        schedulePortPair.setDestinationPortUnLocCode("KRPUS");

        Predicate<SparkPortPairSchedule> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * Port pair failed load and destination port
     */
    @Test
    public void testGetFilterPortPairFailedLoadAndDestinationPort() {
        System.out.println("testGetFilterPortPairFailedLoadAndDestinationPort");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("SUDU");
        schedulePortPair.setLoadPortUnLocCode("USNYC");
        schedulePortPair.setDestinationPortUnLocCode("USFLL");

        Predicate<SparkPortPairSchedule> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * Port pair failed load port
     */
    @Test
    public void testGetFilterPortPairFailedLoadPort() {
        System.out.println("testGetFilterPortPairFailedLoadPort");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("SUDU");
        schedulePortPair.setLoadPortUnLocCode("USNYC");
        schedulePortPair.setDestinationPortUnLocCode("KRPUS");

        Predicate<SparkPortPairSchedule> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * Port pair failed destination port
     */
    @Test
    public void testGetFilterPortPairFailedDestinationPort() {
        System.out.println("testGetFilterPortPairFailedDestinationPort");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("MSC");
        schedulePortPair.setLoadPortUnLocCode("BRPNG");
        schedulePortPair.setDestinationPortUnLocCode("USFLL");

        Predicate<SparkPortPairSchedule> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of checkSchedulesHasRequestedPortPairs method, of class PortCombinationFilterPreference.
     * Port pair failed destination port
     */
    @Test
    public void testCheckScheduleHasRequestedPortPairsFailedDestinationPort() {
        System.out.println("testCheckScheduleHasRequestedPortPairsFailedDestinationPort");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("MSC");
        schedulePortPair.setLoadPortUnLocCode("BRPNG");
        schedulePortPair.setDestinationPortUnLocCode("USFLL");

        boolean hasRequestedPortPair = Deencapsulation.invoke(carrierPortFilterPreference,
                "checkScheduleHasRequestedPortPairs", new Class<?>[]{SparkPortPairSchedule.class}, schedulePortPair);
        Assert.assertFalse(hasRequestedPortPair);
    }

    /**
     * Test of checkSchedulesHasRequestedPortPairs method, of class PortCombinationFilterPreference.
     * Port pair failed load port
     */
    @Test
    public void testCheckScheduleHasRequestedPortPairsFailedLoadPort() {
        System.out.println("testCheckScheduleHasRequestedPortPairsFailedLoadPort");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("MSC");
        schedulePortPair.setLoadPortUnLocCode("USNYC");
        schedulePortPair.setDestinationPortUnLocCode("KRPUS");

        boolean hasRequestedPortPair = Deencapsulation.invoke(carrierPortFilterPreference,
                "checkScheduleHasRequestedPortPairs", new Class<?>[]{SparkPortPairSchedule.class}, schedulePortPair);
        Assert.assertFalse(hasRequestedPortPair);
    }

    /**
     * Test of checkSchedulesHasRequestedPortPairs method, of class PortCombinationFilterPreference.
     * Port pair failed load and destination port
     */
    @Test
    public void testCheckScheduleHasRequestedPortPairsFailedLoadAndDestinationPort() {
        System.out.println("testCheckScheduleHasRequestedPortPairsFailedLoadAndDestinationPort");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("SUDU");
        schedulePortPair.setLoadPortUnLocCode("USNYC");
        schedulePortPair.setDestinationPortUnLocCode("USFLL");

        boolean hasRequestedPortPair = Deencapsulation.invoke(carrierPortFilterPreference,
                "checkScheduleHasRequestedPortPairs", new Class<?>[]{SparkPortPairSchedule.class}, schedulePortPair);
        Assert.assertFalse(hasRequestedPortPair);
    }

    /**
     * Test of checkSchedulesHasRequestedPortPairs method, of class PortCombinationFilterPreference.
     * Port pair passed
     */
    @Test
    public void testCheckScheduleHasRequestedPortPairsPasses() {
        System.out.println("testCheckScheduleHasRequestedPortPairsPassed");
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("MSC", "BRPNG", "KRPUS"));
        scheduleExportRequest.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SparkPortPairSchedule schedulePortPair = new SparkPortPairSchedule();
        schedulePortPair.setScacCode("MSC");
        schedulePortPair.setLoadPortUnLocCode("BRPNG");
        schedulePortPair.setDestinationPortUnLocCode("KRPUS");

        boolean hasRequestedPortPair = Deencapsulation.invoke(carrierPortFilterPreference,
                "checkScheduleHasRequestedPortPairs", new Class<?>[]{SparkPortPairSchedule.class}, schedulePortPair);
        Assert.assertTrue(hasRequestedPortPair);
    }
}
