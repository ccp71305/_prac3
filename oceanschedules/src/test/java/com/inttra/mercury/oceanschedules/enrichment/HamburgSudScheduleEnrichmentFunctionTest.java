package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import com.inttra.mercury.oceanschedules.util.ScheduleType;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for HamburgSudScheduleEnrichmentFunction
 */
@RunWith(JMockit.class)
public class HamburgSudScheduleEnrichmentFunctionTest {

    private HamburgSudScheduleEnrichmentFunction hamburgSudScheduleEnrichmentFunction;
    private HamburgSudScheduleEnrichmentFunctionMockUp hamburgSudScheduleEnrichmentFunctionMockUp;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private CutoffOffsetService cutoffOffsetService;

    public HamburgSudScheduleEnrichmentFunctionTest() {
    }

    @Before
    public void setUp() {
        hamburgSudScheduleEnrichmentFunction = new HamburgSudScheduleEnrichmentFunction(
                geographyClient, cutoffOffsetService);
        hamburgSudScheduleEnrichmentFunctionMockUp =
                new HamburgSudScheduleEnrichmentFunctionMockUp();
    }

    /**
     * Test of accept method, of class HamburgSudScheduleEnrichmentFunction. null
     */
    @Test
    public void testAcceptNull() {
        System.out.println("testAcceptNull");
        List<Schedule> scheduleData = null;
        EnrichmentParameters enrichmentParameters = null;
        hamburgSudScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);
        Assert.assertNull(scheduleData);
    }

    /**
     * Test of updateScheduleOrigin method, of class HamburgSudScheduleEnrichmentFunction. null
     */
    @Test
    public void testUpdateScheduleOriginNull() {
        System.out.println("testUpdateScheduleOriginNull");
        Schedule schedule = null;
        TransportLeg transportLeg = null;
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "updateScheduleOrigin",
                new Class<?>[]{Schedule.class, TransportLeg.class}, schedule, transportLeg);
        Assert.assertNull(schedule);
    }

    /**
     * Test of updateScheduleOrigin method, of class HamburgSudScheduleEnrichmentFunction. success
     */
    @Test
    public void testUpdateScheduleOriginSuccess() {
        System.out.println("testUpdateScheduleOriginSuccess");
        ZonedDateTime now = ZonedDateTime.now();
        Schedule schedule = new Schedule();
        TransportLeg transportLeg = getDepartureTransportLeg(now);

        Schedule expectedSchedule = new Schedule();
        expectedSchedule.setOriginUnloc("departureUnLoc");
        expectedSchedule.setOriginCountry("departureCountry");
        expectedSchedule.setOriginCityName("departureCityName");
        expectedSchedule.setOriginTerminal("departureTerminal");
        expectedSchedule.setOriginDepartureDate(now);
        expectedSchedule.setOriginSubdivision("departureSubdivision");

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "updateScheduleOrigin",
                new Class<?>[]{Schedule.class, TransportLeg.class}, schedule, transportLeg);
        Assert.assertEquals(expectedSchedule, schedule);
    }

    /**
     * Test of updateScheduleDestination method, of class HamburgSudScheduleEnrichmentFunction. null
     */
    @Test
    public void testUpdateScheduleDestinationNull() {
        System.out.println("testUpdateScheduleOriginNull");
        Schedule schedule = null;
        TransportLeg transportLeg = null;
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "updateScheduleDestination",
                new Class<?>[]{Schedule.class, TransportLeg.class}, schedule, transportLeg);
        Assert.assertNull(schedule);
    }

    /**
     * Test of updateScheduleDestination method, of class HamburgSudScheduleEnrichmentFunction.
     * success
     */
    @Test
    public void testUpdateScheduleDestinationSuccess() {
        System.out.println("testUpdateScheduleDestinationSuccess");
        ZonedDateTime now = ZonedDateTime.now();
        Schedule schedule = new Schedule();
        TransportLeg transportLeg = getArrivalTransportLeg(now);

        Schedule expectedSchedule = new Schedule();
        expectedSchedule.setDestinationUnloc("arrivalUnLoc");
        expectedSchedule.setDestinationCountry("arrivalCountry");
        expectedSchedule.setDestinationCityName("arrivalCityName");
        expectedSchedule.setDestinationTerminal("arrivalTerminal");
        expectedSchedule.setDestinationArrivalDate(now);
        expectedSchedule.setDestinationSubdivision("arrivalSubdivision");

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "updateScheduleDestination",
                new Class<?>[]{Schedule.class, TransportLeg.class}, schedule, transportLeg);
        Assert.assertEquals(expectedSchedule, schedule);
    }

    /**
     * Test of convertLegsToTransshipments method, of class HamburgSudScheduleEnrichmentFunction
     * null
     */
    @Test
    public void testConvertLegsToTransshipmentsNull() {
        System.out.println("testConvertLegsToTransshipmentsNull");
        hamburgSudScheduleEnrichmentFunctionMockUp.
                initializeConvertLegsToTransshipmentsSuccessMockUp();
        List<Schedule> scheduleData = null;
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "convertLegsToTransshipments",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertNull("Expected scheduleData to still be null", scheduleData);
    }

    /**
     * Test of convertLegsToTransshipments method, of class HamburgSudScheduleEnrichmentFunction
     * empty
     */
    @Test
    public void testConvertLegsToTransshipmentsEmpty() {
        System.out.println("testConvertLegsToTransshipmentsEmpty");
        hamburgSudScheduleEnrichmentFunctionMockUp.
                initializeConvertLegsToTransshipmentsSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "convertLegsToTransshipments",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertEquals("Expected scheduleData to still be empty", 0, scheduleData.size());
    }

    /**
     * Test of convertLegsToTransshipments method, of class HamburgSudScheduleEnrichmentFunction
     * null schedule in list
     */
    @Test
    public void testConvertLegsToTransshipmentsNullScheduleInList() {
        System.out.println("testConvertLegsToTransshipmentsNullScheduleInList");
        hamburgSudScheduleEnrichmentFunctionMockUp.
                initializeConvertLegsToTransshipmentsSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = null;
        scheduleData.add(schedule);

        List<Schedule> expectedScheduleData = new ArrayList<>();
        expectedScheduleData.add(schedule);

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "convertLegsToTransshipments",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertEquals("Expected no change to scheduleData input ", expectedScheduleData,
                scheduleData);
    }

    /**
     * Test of convertLegsToTransshipments method, of class HamburgSudScheduleEnrichmentFunction
     * success
     */
    @Test
    public void testConvertLegsToTransshipmentsSuccess() {
        System.out.println("testConvertLegsToTransshipmentsSuccess");
        hamburgSudScheduleEnrichmentFunctionMockUp.
                initializeConvertLegsToTransshipmentsSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        scheduleData.add(schedule);

        List<TransportLeg> expectedLegs = hamburgSudScheduleEnrichmentFunctionMockUp.
                getTransportLegs();

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "convertLegsToTransshipments",
                new Class<?>[]{List.class}, scheduleData);
        List<TransportLeg> legs = scheduleData.get(0).getLegs();
        Assert.assertEquals("Expected mock transport legs added ", expectedLegs, legs);
    }

    /**
     * Test of findTransshipments method with handler methods, of class
     * HamburgSudScheduleEnrichmentFunction null
     */
    @Test
    public void testFindTransshipmentsNull() {
        System.out.println("testConvertLegsToTransshipmentsNull");
        Schedule schedule = null;
        List<TransportLeg> transportLegs = Deencapsulation.invoke(
                hamburgSudScheduleEnrichmentFunction, "findTransshipments",
                new Class<?>[]{Schedule.class}, schedule);
        Assert.assertEquals("Expected empty transport leg list ", 0, transportLegs.size());
    }

    /**
     * Test of findTransshipments method with handler methods, of class
     * HamburgSudScheduleEnrichmentFunction success single leg transshipment indicator false
     */
    @Test
    public void testFindTransshipmentsSuccessSingleLegTransIndicatorFalse() {
        System.out.println("testFindTransshipmentsSuccessSingleLegTxIndicatorFalse");
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("1");
        transportLeg.setTransshipmentIndicator(Boolean.FALSE);
        transportLegs.add(transportLeg);
        schedule.setLegs(transportLegs);

        List<TransportLeg> result = Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction,
                "findTransshipments",
                new Class<?>[]{Schedule.class}, schedule);
        TransportLeg transshipmentLeg = result.get(0);
        Assert.assertEquals("Expected single transport leg with ID 1 as new transshipment ", "1",
                transshipmentLeg.getTransportID());
    }

    /**
     * Test of findTransshipments method with handler methods, of class
     * HamburgSudScheduleEnrichmentFunction success single leg transshipment indicator false,
     * compressed to single transshipment
     */
    @Test
    public void testFindTransshipmentsSuccessSingleLegTransIndicatorFalseAssertSize() {
        System.out.println("testFindTransshipmentsSuccessSingleLegTransIndicatorFalseAssertSize");
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("1");
        transportLeg.setTransshipmentIndicator(Boolean.FALSE);
        transportLegs.add(transportLeg);
        schedule.setLegs(transportLegs);

        List<TransportLeg> result = Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction,
                "findTransshipments",
                new Class<?>[]{Schedule.class}, schedule);
        Assert.assertEquals("Expected size = 1 ", 1, result.size());
    }

    /**
     * Test of findTransshipments method with handler methods, of class
     * HamburgSudScheduleEnrichmentFunction success multiple leg transshipment indicator false
     */
    @Test
    public void testFindTransshipmentsSuccessMultipleLegTransIndicatorFalse() {
        System.out.println("testFindTransshipmentsSuccessMultipleLegTransIndicatorFalse");
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("1");
        transportLeg.setTransshipmentIndicator(Boolean.FALSE);
        transportLegs.add(transportLeg);

        TransportLeg transportLeg2 = new TransportLeg();
        transportLeg2.setTransportID("2");
        transportLeg2.setTransshipmentIndicator(Boolean.FALSE);
        transportLegs.add(transportLeg2);

        schedule.setLegs(transportLegs);

        List<TransportLeg> result = Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction,
                "findTransshipments",
                new Class<?>[]{Schedule.class}, schedule);
        TransportLeg transshipmentLeg = result.get(0);
        Assert.assertEquals("Expected single transport leg with ID 1 as new transshipment ", "1",
                transshipmentLeg.getTransportID());
    }

    /**
     * Test of findTransshipments method with handler methods, of class
     * HamburgSudScheduleEnrichmentFunction success multiple leg transshipment indicator false,
     * compressed to single transshipment
     */
    @Test
    public void testFindTransshipmentsSuccessMultipleLegTransIndicatorFalseAssertSize() {
        System.out.println("testFindTransshipmentsSuccessMultipleLegTransIndicatorFalseAssertSize");
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("1");
        transportLeg.setTransshipmentIndicator(Boolean.FALSE);
        transportLegs.add(transportLeg);

        TransportLeg transportLeg2 = new TransportLeg();
        transportLeg2.setTransportID("2");
        transportLeg2.setTransshipmentIndicator(Boolean.FALSE);
        transportLegs.add(transportLeg2);

        schedule.setLegs(transportLegs);

        List<TransportLeg> result = Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction,
                "findTransshipments",
                new Class<?>[]{Schedule.class}, schedule);
        Assert.assertEquals("Expected size = 1 ", 1, result.size());
    }

    /**
     * Test of findTransshipments method with handler methods, of class
     * HamburgSudScheduleEnrichmentFunction success multiple leg transshipment indicator true on
     * first leg
     */
    @Test
    public void testFindTransshipmentsSuccessMultipleLegTransIndicatorTrueOnFirstAssertSize() {
        System.out.println("testFindTransshipmentsSuccessMultipleLegTransIndicatorTrueOnFirst");
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("1");
        transportLeg.setTransshipmentIndicator(Boolean.TRUE);
        transportLegs.add(transportLeg);

        TransportLeg transportLeg2 = new TransportLeg();
        transportLeg2.setTransportID("2");
        transportLeg2.setTransshipmentIndicator(Boolean.FALSE);
        transportLegs.add(transportLeg2);

        schedule.setLegs(transportLegs);

        List<TransportLeg> result = Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction,
                "findTransshipments",
                new Class<?>[]{Schedule.class}, schedule);
        Assert.assertEquals("Expected size = 1 ", 1, result.size());
    }

    /**
     * Test of findTransshipments method with handler methods, of class
     * HamburgSudScheduleEnrichmentFunction. success multiple leg combined departureCityName valid
     */
    @Test
    public void testFindTransshipmentsSuccessMultipleLegCombinedDepartureCityNameValid() {
        System.out.println("testFindTransshipmentsSuccessMultipleLegCombinedDepartureCityNameValid");
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("1");
        transportLeg.setDepartureCityName("departureCityName");
        transportLeg.setTransshipmentIndicator(Boolean.FALSE);
        transportLegs.add(transportLeg);

        TransportLeg transportLeg2 = new TransportLeg();
        transportLeg2.setTransportID("2");
        transportLeg2.setArrivalCityName("arrivalCityName");
        transportLeg2.setTransshipmentIndicator(Boolean.TRUE);
        transportLegs.add(transportLeg2);

        schedule.setLegs(transportLegs);

        List<TransportLeg> result = Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction,
                "findTransshipments",
                new Class<?>[]{Schedule.class}, schedule);
        TransportLeg legResult = result.get(0);
        Assert.assertTrue(legResult.getDepartureCityName().equals("departureCityName"));
    }

    /**
     * Test of findTransshipments method with handler methods, of class
     * HamburgSudScheduleEnrichmentFunction. success multiple leg combined arrivalCityName valid
     */
    @Test
    public void testFindTransshipmentsSuccessMultipleLegCombinedArrivalCityNameValid() {
        System.out.println("testFindTransshipmentsSuccessMultipleLegCombinedArrivalCityNameValid");
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("1");
        transportLeg.setDepartureCityName("departureCityName");
        transportLeg.setTransshipmentIndicator(Boolean.FALSE);
        transportLegs.add(transportLeg);

        TransportLeg transportLeg2 = new TransportLeg();
        transportLeg2.setTransportID("2");
        transportLeg2.setArrivalCityName("arrivalCityName");
        transportLeg2.setTransshipmentIndicator(Boolean.TRUE);
        transportLegs.add(transportLeg2);

        schedule.setLegs(transportLegs);

        List<TransportLeg> result = Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction,
                "findTransshipments",
                new Class<?>[]{Schedule.class}, schedule);
        TransportLeg legResult = result.get(1);
        Assert.assertTrue(legResult.getArrivalCityName().equals("arrivalCityName"));
    }

    /**
     * Test of setScheduleType method, of class HamburgSudScheduleEnrichmentFunction. success direct
     */
    @Test
    public void testSetScheduleTypeDirect() {
        System.out.println("testSetScheduleTypeDirect");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLegs.add(transportLeg);
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setScheduleType",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertEquals("Expected schedule type direct", scheduleData.get(0).getScheduleType(),
                ScheduleType.DIRECT.getType());
    }

    /**
     * Test of setScheduleType method, of class HamburgSudScheduleEnrichmentFunction. success
     * unspecified empty
     */
    @Test
    public void testSetScheduleTypeUnspecifiedEmptyLegs() {
        System.out.println("testSetScheduleTypeUnspecifiedEmptyLegs");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setScheduleType",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertEquals("Expected schedule type unspecified", scheduleData.get(0).
                getScheduleType(), ScheduleType.DIRECT.getType());
    }

    /**
     * Test of setScheduleType method, of class HamburgSudScheduleEnrichmentFunction. success
     * unspecified null
     */
    @Test
    public void testSetScheduleTypeUnspecifiedNullLegs() {
        System.out.println("testSetScheduleTypeUnspecifiedNullLegs");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = null;
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setScheduleType",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertEquals("Expected schedule type unspecified", scheduleData.get(0).
                getScheduleType(), ScheduleType.DIRECT.getType());
    }

    /**
     * Test of setScheduleType method, of class HamburgSudScheduleEnrichmentFunction. success
     * transshipment
     */
    @Test
    public void testSetScheduleTypeSuccessTransshipment() {
        System.out.println("testSetScheduleTypeUnspecifiedEmptyNull");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLegs.add(transportLeg);
        transportLegs.add(transportLeg);
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setScheduleType",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertEquals("Expected schedule type unspecified", scheduleData.get(0).
                getScheduleType(), ScheduleType.TRANSSHIPMENT.getType());
    }

    private TransportLeg getDepartureTransportLeg(ZonedDateTime now) {
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setDepartureUnloc("departureUnLoc");
        transportLeg.setDepartureCountry("departureCountry");
        transportLeg.setDepartureDate(now);
        transportLeg.setDepartureSubdivision("departureSubdivision");
        transportLeg.setDepartureCityName("departureCityName");
        transportLeg.setDepartureTerminal("departureTerminal");
        return transportLeg;
    }

    private TransportLeg getArrivalTransportLeg(ZonedDateTime now) {
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setArrivalUnloc("arrivalUnLoc");
        transportLeg.setArrivalCountry("arrivalCountry");
        transportLeg.setArrivalDate(now);
        transportLeg.setArrivalSubdivision("arrivalSubdivision");
        transportLeg.setArrivalCityName("arrivalCityName");
        transportLeg.setArrivalTerminal("arrivalTerminal");
        return transportLeg;
    }

    @Test
    public void testApplyCutOffOffsetTerminalNull() {
        System.out.println("testApplyCutOffOffsetTerminalNull");
        List<Schedule> scheduleData = null;
        EnrichmentParameters enrichmentParameters = null;

        hamburgSudScheduleEnrichmentFunction.accept(scheduleData, enrichmentParameters);

        Assert.assertNull(scheduleData);
    }

    /**
     * Tests if the setTerminalCutOffOffset function is called when schedule data is present. The
     * functionality of setTerminalCutOffOffset is mocked.
     */
    @Test
    public void testApplyCutOffOffsetTerminalSuccessTerminalCutOff() {
        System.out.println("testApplyCutOffOffsetTerminalSuccessTerminalCutOff");
        hamburgSudScheduleEnrichmentFunctionMockUp.
                initializeApplyCutOffOffsetTerminalSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("scac1");
        schedule.setOriginUnloc("myUnLocCode");
        scheduleData.add(schedule);

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "applyCutOffOffsetTerminal",
                new Class<?>[]{List.class}, scheduleData);

        Assert.assertEquals("Expected estimatedTerminalCutoff value to be 2016-01-01T00:00:00Z",
                ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getEstimatedTerminalCutoff());
        //Assert.assertEquals("Expected estimatedTerminalCutoff value to be 2016-01-01T00:00:00Z", ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME), schedule.getEstimatedTerminalCutoff());
    }

    /**
     * Tests to make sure no change occurs when Hamburg Sud API already returns Terminal Cut Off
     * Date
     */
    @Test
    public void testApplyCutOffOffsetTerminalConsistsTerminalCutOff() {
        System.out.println("testApplyCutOffOffsetTerminalConsistsTerminalCutOff");
        hamburgSudScheduleEnrichmentFunctionMockUp.
                initializeApplyCutOffOffsetTerminalSuccessMockUp();
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("scac1");
        schedule.setOriginUnloc("myUnLocCode");
        schedule.setTerminalCutoff(ZonedDateTime.parse("2016-01-03T00:00:00Z",
                DateTimeFormatter.ISO_DATE_TIME));
        scheduleData.add(schedule);

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "applyCutOffOffsetTerminal",
                new Class<?>[]{List.class}, scheduleData);

        Assert.assertEquals("Expected terminalCutoff value to be 2016-01-03T00:00:00Z",
                ZonedDateTime.parse("2016-01-03T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getTerminalCutoff());
    }

    /**
     * Tests the functionality of setTerminalCutOffOffset function.
     */
    @Test
    public void testSetTerminalCutOffOffsetSuccess() {
        System.out.println("testSetTerminalCutOffOffsetSuccess");
        Schedule schedule = new Schedule();
        CutoffOffset cutoffOffset = new CutoffOffset();
        schedule.setOriginDepartureDate(ZonedDateTime.parse("2016-01-03T00:00:00Z",
                DateTimeFormatter.ISO_DATE_TIME));
        cutoffOffset.setTerminalCutoff(2);

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction,
                "setEstimatedTerminalCutoffOffset", new Class<?>[]{Schedule.class,
                        CutoffOffset.class}, schedule, cutoffOffset);

        Assert.assertEquals("Expected getEstimatedTerminalCutoff value to be 2016-01-01T00:00:00Z",
                ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME),
                schedule.getEstimatedTerminalCutoff());
    }

    /**
     * Sets the carrierName value in the response
     */
    @Test
    public void testSetCarrierNameSuccess() {
        System.out.println("testSetCarrierNameSuccess");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        Map<String, CarrierData> carrierDataMap = new HashMap<>();
        CarrierData carrierData = new CarrierData();

        carrierData.setCarrierId("3");
        carrierData.setScacCode("sudu");
        carrierData.setCarrierName("Hamburg Sud");
        schedule.setScac("sudu");
        carrierDataMap.put(carrierData.getCarrierId(), carrierData);
        scheduleData.add(schedule);

        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setCarrierName",
                new Class<?>[]{List.class, Map.class}, scheduleData, carrierDataMap);

        Assert.assertEquals("Expected carrierName in schedule value to be Hamburg Sud",
                "Hamburg Sud", schedule.getCarrierName());
    }

    /**
     * Test of setSequenceNumberForLegs method, of class HamburgSudScheduleEnrichmentFunction
     * success
     */
    @Test
    public void testSetSequenceNumberForLegs() {
        System.out.println("testSetSequenceNumberForLegs");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        List<TransportLeg> transportLegs = Lists.
                newArrayList(new TransportLeg(), new TransportLeg());
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setSequenceNumberForLegs",
                new Class<?>[]{List.class}, scheduleData);
        Integer sequence1 = schedule.getLegs().get(0).getSequence();
        Integer sequence2 = schedule.getLegs().get(1).getSequence();
        Assert.assertTrue("Sequence numbers match ", sequence1 == 1 && sequence2 == 2);
    }

    /**
     * Test of setTransitDurationForLegs method, of class HamburgSudScheduleEnrichmentFunction
     * success
     */
    @Test
    public void testSetTransitDurationForLegsDifferentDays() {
        System.out.println("testSetTransitDurationForLegsDifferentDays");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        TransportLeg transportLeg1 = new TransportLeg();
        transportLeg1.setArrivalDate(ZonedDateTime.parse("2016-01-10T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME));
        transportLeg1.setDepartureDate(ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME));
        List<TransportLeg> transportLegs = Lists.newArrayList(transportLeg1);
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setTransitDurationForLegs",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertEquals("Expected Transit Duration to be 10", 10, (int) transportLeg1.getTransitDuration());
    }

    /**
     * Test of setTransitDurationForLegs method, of class HamburgSudScheduleEnrichmentFunction
     * success
     */
    @Test
    public void testSetTransitDurationForLegsSameDay() {
        System.out.println("testSetTransitDurationForLegsSameDay");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        TransportLeg transportLeg1 = new TransportLeg();
        transportLeg1.setArrivalDate(ZonedDateTime.parse("2016-01-01T00:00:01Z", DateTimeFormatter.ISO_DATE_TIME));
        transportLeg1.setDepartureDate(ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME));
        List<TransportLeg> transportLegs = Lists.newArrayList(transportLeg1);
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setTransitDurationForLegs",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertEquals("Expected Transit Duration to be 1", 1, (int) transportLeg1.getTransitDuration());
    }

    /**
     * Test of setTransitDurationForLegs method, of class HamburgSudScheduleEnrichmentFunction
     * success
     */
    @Test
    public void testSetTransitDurationForLegsSameDayFarthest() {
        System.out.println("testSetTransitDurationForLegsSameDayFarthest");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        TransportLeg transportLeg1 = new TransportLeg();
        transportLeg1.setArrivalDate(ZonedDateTime.parse("2016-01-01T23:59:59Z", DateTimeFormatter.ISO_DATE_TIME));
        transportLeg1.setDepartureDate(ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME));
        List<TransportLeg> transportLegs = Lists.newArrayList(transportLeg1);
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setTransitDurationForLegs",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertEquals("Expected Transit Duration to be 1", 1, (int) transportLeg1.getTransitDuration());
    }

    /**
     * Test of setTransshipmentIndicatorForFirstLegToFalse method, of class HamburgSudScheduleEnrichmentFunction
     * success
     */
    @Test
    public void testSetTransshipmentIndicatorForFirstLegToFalseFlagTrue() {
        System.out.println("testSetTransshipmentIndicatorForFirstLegToFalseFlagTrue");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        TransportLeg transportLeg1 = new TransportLeg();
        transportLeg1.setTransshipmentIndicator(Boolean.TRUE);
        TransportLeg transportLeg2 = new TransportLeg();
        List<TransportLeg> transportLegs = Lists.newArrayList(transportLeg1, transportLeg2);
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setTransshipmentIndicatorForFirstLegToFalse",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertFalse("Expected Transshipment Indicator to be false", transportLeg1.getTransshipmentIndicator());
    }

    /**
     * Test of setTransshipmentIndicatorForFirstLegToFalse method, of class HamburgSudScheduleEnrichmentFunction
     * success
     */
    @Test
    public void testSetTransshipmentIndicatorForFirstLegToFalseFlagFalse() {
        System.out.println("testSetTransshipmentIndicatorForFirstLegToFalseFlagFalse");
        List<Schedule> scheduleData = new ArrayList<>();
        Schedule schedule = new Schedule();
        TransportLeg transportLeg1 = new TransportLeg();
        transportLeg1.setTransshipmentIndicator(Boolean.FALSE);
        TransportLeg transportLeg2 = new TransportLeg();
        List<TransportLeg> transportLegs = Lists.newArrayList(transportLeg1, transportLeg2);
        schedule.setLegs(transportLegs);
        scheduleData.add(schedule);
        Deencapsulation.invoke(hamburgSudScheduleEnrichmentFunction, "setTransshipmentIndicatorForFirstLegToFalse",
                new Class<?>[]{List.class}, scheduleData);
        Assert.assertFalse("Expected Transshipment Indicator to be false", transportLeg1.getTransshipmentIndicator());
    }
}
