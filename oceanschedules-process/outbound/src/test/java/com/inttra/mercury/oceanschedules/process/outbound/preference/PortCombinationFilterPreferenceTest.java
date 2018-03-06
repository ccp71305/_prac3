package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.schedule.SchedulePortPair;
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
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(new ScheduleExportSummary());

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("BRPNG");
        schedulePortPair.setDestinationPortUnCode("KRPUS");

        Predicate<SchedulePortPair> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertTrue(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of PortCombinationFilterPreference method, of class PortCombinationFilterPreference.
     * null schedule load port
     */
    @Test()
    public void testPortCombinationFilterPreferenceNullLoadPort() {
        System.out.println("testPortCombinationFilterPreferenceNullLoadPort");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode(null);
        schedulePortPair.setDestinationPortUnCode("KRPUS");

        Predicate<SchedulePortPair> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of PortCombinationFilterPreference method, of class PortCombinationFilterPreference.
     * null schedule destination port
     */
    @Test()
    public void testPortCombinationFilterPreferenceNullDestinationPort() {
        System.out.println("testPortCombinationFilterPreferenceNullDestinationPort");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("BRPNG");
        schedulePortPair.setDestinationPortUnCode(null);

        Predicate<SchedulePortPair> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of PortCombinationFilterPreference method, of class PortCombinationFilterPreference.
     * null schedule load and destination port
     */
    @Test()
    public void testPortCombinationFilterPreferenceNullLoadAndDestinationPort() {
        System.out.println("testPortCombinationFilterPreferenceNullLoadAndDestinationPort");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode(null);
        schedulePortPair.setDestinationPortUnCode(null);

        Predicate<SchedulePortPair> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * Port pair passed
     */
    @Test
    public void testGetFilterPortPairPassed() {
        System.out.println("testGetFilterPortPairPassed");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("BRPNG");
        schedulePortPair.setDestinationPortUnCode("KRPUS");

        Predicate<SchedulePortPair> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertTrue(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * No Allowed Port pair
     */
    @Test
    public void testGetFilterPortNoPortPairs() {
        System.out.println("testGetFilterPortNoPortPairs");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet();
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("BRPNG");
        schedulePortPair.setDestinationPortUnCode("KRPUS");

        Predicate<SchedulePortPair> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * Port pair failed load and destination port
     */
    @Test
    public void testGetFilterPortPairFailedLoadAndDestinationPort() {
        System.out.println("testGetFilterPortPairFailedLoadAndDestinationPort");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("USNYC");
        schedulePortPair.setDestinationPortUnCode("USFLL");

        Predicate<SchedulePortPair> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * Port pair failed load port
     */
    @Test
    public void testGetFilterPortPairFailedLoadPort() {
        System.out.println("testGetFilterPortPairFailedLoadPort");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("USNYC");
        schedulePortPair.setDestinationPortUnCode("KRPUS");

        Predicate<SchedulePortPair> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of getFilter method, of class PortCombinationFilterPreference.
     * Port pair failed destination port
     */
    @Test
    public void testGetFilterPortPairFailedDestinationPort() {
        System.out.println("testGetFilterPortPairFailedDestinationPort");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("BRPNG");
        schedulePortPair.setDestinationPortUnCode("USFLL");

        Predicate<SchedulePortPair> carrierPortFilter = carrierPortFilterPreference.getExportPreferenceFilter();
        Assert.assertFalse(carrierPortFilter.test(schedulePortPair));
    }

    /**
     * Test of checkSchedulesHasRequestedPortPairs method, of class PortCombinationFilterPreference.
     * Port pair failed destination port
     */
    @Test
    public void testCheckScheduleHasRequestedPortPairsFailedDestinationPort() {
        System.out.println("testCheckScheduleHasRequestedPortPairsFailedDestinationPort");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("BRPNG");
        schedulePortPair.setDestinationPortUnCode("USFLL");

        boolean hasRequestedPortPair = Deencapsulation.invoke(carrierPortFilterPreference,
                "checkScheduleHasRequestedPortPairs", new Class<?>[]{SchedulePortPair.class}, schedulePortPair);
        Assert.assertFalse(hasRequestedPortPair);
    }

    /**
     * Test of checkSchedulesHasRequestedPortPairs method, of class PortCombinationFilterPreference.
     * Port pair failed load port
     */
    @Test
    public void testCheckScheduleHasRequestedPortPairsFailedLoadPort() {
        System.out.println("testCheckScheduleHasRequestedPortPairsFailedLoadPort");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("USNYC");
        schedulePortPair.setDestinationPortUnCode("KRPUS");

        boolean hasRequestedPortPair = Deencapsulation.invoke(carrierPortFilterPreference,
                "checkScheduleHasRequestedPortPairs", new Class<?>[]{SchedulePortPair.class}, schedulePortPair);
        Assert.assertFalse(hasRequestedPortPair);
    }

    /**
     * Test of checkSchedulesHasRequestedPortPairs method, of class PortCombinationFilterPreference.
     * Port pair failed load and destination port
     */
    @Test
    public void testCheckScheduleHasRequestedPortPairsFailedLoadAndDestinationPort() {
        System.out.println("testCheckScheduleHasRequestedPortPairsFailedLoadAndDestinationPort");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("USNYC");
        schedulePortPair.setDestinationPortUnCode("USFLL");

        boolean hasRequestedPortPair = Deencapsulation.invoke(carrierPortFilterPreference,
                "checkScheduleHasRequestedPortPairs", new Class<?>[]{SchedulePortPair.class}, schedulePortPair);
        Assert.assertFalse(hasRequestedPortPair);
    }

    /**
     * Test of checkSchedulesHasRequestedPortPairs method, of class PortCombinationFilterPreference.
     * Port pair passed
     */
    @Test
    public void testCheckScheduleHasRequestedPortPairsPasses() {
        System.out.println("testCheckScheduleHasRequestedPortPairsPassed");
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary();
        Set<PortCombination> allowedPortCombinations = Sets.newHashSet(new PortCombination("BRPNG", "KRPUS"));
        scheduleExportSummary.setIncludePortCombinations(allowedPortCombinations);
        PortCombinationFilterPreference carrierPortFilterPreference = new PortCombinationFilterPreference(scheduleExportSummary);

        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("BRPNG");
        schedulePortPair.setDestinationPortUnCode("KRPUS");

        boolean hasRequestedPortPair = Deencapsulation.invoke(carrierPortFilterPreference,
                "checkScheduleHasRequestedPortPairs", new Class<?>[]{SchedulePortPair.class}, schedulePortPair);
        Assert.assertTrue(hasRequestedPortPair);
    }
}
