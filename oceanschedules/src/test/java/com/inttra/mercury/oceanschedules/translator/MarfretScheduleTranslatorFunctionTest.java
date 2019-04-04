package com.inttra.mercury.oceanschedules.translator;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class MarfretScheduleTranslatorFunctionTest {
    private final ObjectMapper objectMapper = new ObjectMapper().enable(
            DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
    private final String sourceJSON = "{" +
            " \"direct\": [" +
            "  {" +
            "   \"carrierName\": \"MARFRET\"," +
            "   \"scac\": \"MFUS\"," +
            "   \"originUnloc\": \"ITLIV\"," +
            "   \"originCityName\": \"LIVORNO\"," +
            "   \"originCountry\": \"IT\"," +
            "   \"originDepartureDate\": \"2018-11-05 00:00:00\"," +
            "   \"originSubdivision\": \"\"," +
            "   \"originTerminal\": \"TDT\"," +
            "   \"destinationUnloc\": \"FRMRS\"," +
            "   \"destinationCityName\": \"MARSEILLES\"," +
            "   \"destinationCountry\": \"FR\"," +
            "   \"destinationArrivalDate\": \"2018-11-08 00:00:00\"," +
            "   \"destinationSubdivision\": \"\"," +
            "   \"destinationTerminal\": \"P.157\"," +
            "   \"bkCutoff\": \"2018-11-05 00:00:00\"," +
            "   \"estimatedTerminalCutoff\": \"\"," +
            "   \"hazBkCutoff\": \"2018-11-05 00:00:00\"," +
            "   \"imoNumber\": \"9301457\"," +
            "   \"reeferCutoff\": \"2018-11-05 00:00:00\"," +
            "   \"scheduleType\": \"\"," +
            "   \"serviceName\": \"Marfret Med-Caribbean Service\"," +
            "   \"siCutoff\": \"2018-11-05 00:00:00\"," +
            "   \"terminalCutoff\": \"2018-11-05 00:00:00\"," +
            "   \"totalDuration\": \"3\"," +
            "   \"vesselName\": \"HSL NIKE\"," +
            "   \"vgmCutoff\": \"\"," +
            "   \"voyageNumber\": \"18050044\"," +
            "   \"legs\": []," +
            "   \"firstLegIsFeeder\": false" +
            "  }" +
            " ]," +
            " \"transshipment\": [" +
            "  {" +
            "   \"carrierName\": \"MARFRET\"," +
            "   \"scac\": \"MFUS\"," +
            "   \"originUnloc\": \"ITLIV\"," +
            "   \"originCityName\": \"LIVORNO\"," +
            "   \"originCountry\": \"IT\"," +
            "   \"originDepartureDate\": \"2018-11-01 00:00:00\"," +
            "   \"originSubdivision\": \"\"," +
            "   \"originTerminal\": \"\"," +
            "   \"destinationUnloc\": \"PFPPT\"," +
            "   \"destinationCityName\": \"PAPEETE\"," +
            "   \"destinationCountry\": \"PAPEETE\"," +
            "   \"destinationArrivalDate\": \"2018-12-12 00:00:00\"," +
            "   \"destinationSubdivision\": \"\"," +
            "   \"destinationTerminal\": \"TER PFPPT\"," +
            "   \"bkCutoff\": \"\"," +
            "   \"estimatedTerminalCutoff\": \"\"," +
            "   \"hazBkCutoff\": \"\"," +
            "   \"imoNumber\": \"9504607\"," +
            "   \"reeferCutoff\": \"\"," +
            "   \"scheduleType\": \"\"," +
            "   \"serviceName\": \"Marfret Med-Caribbean Service\"," +
            "   \"siCutoff\": \"\"," +
            "   \"terminalCutoff\": \"\"," +
            "   \"totalDuration\": 14," +
            "   \"vesselName\": \"BANAK\"," +
            "   \"vgmCutoff\": \"\"," +
            "   \"voyageNumber\": \"18050049\"," +
            "   \"legs\": [" +
            "    {" +
            "     \"arrivalCityName\": \"CARTAGENA\"," +
            "     \"arrivalCountry\": \"CO\"," +
            "     \"arrivalDate\": \"2018-11-18 00:00:00\"," +
            "     \"arrivalSubdivision\": \"\"," +
            "     \"arrivalTerminal\": \"TER COCTG\"," +
            "     \"arrivalUnloc\": \"COCTG\"," +
            "     \"departureCityName\": \"LIVORNO\"," +
            "     \"departureCountry\": \"IT\"," +
            "     \"departureDate\": \"2018-11-01 00:00:00\"," +
            "     \"departureSubdivision\": \"\"," +
            "     \"departureTerminal\": \"TDT\"," +
            "     \"departureUnloc\": \"ITLIV\"," +
            "     \"conveyanceNumber\": \"18050049\"," +
            "     \"sequence\": 1," +
            "     \"serviceName\": \"Marfret Med-Caribbean Service\"," +
            "     \"transitDuration\": \"17\"," +
            "     \"transportID\": \"\"," +
            "     \"transportName\": \"BANAK\"," +
            "     \"transportType\": \"Ocean Vessel\"," +
            "     \"transshipmentIndicator\": false" +
            "    }," +
            "    {" +
            "     \"arrivalCityName\": \"PAPEETE\"," +
            "     \"arrivalCountry\": \"PF\"," +
            "     \"arrivalDate\": \"2018-12-12 00:00:00\"," +
            "     \"arrivalSubdivision\": \"\"," +
            "     \"arrivalTerminal\": \"TER PFPPT\"," +
            "     \"arrivalUnloc\": \"PFPPT\"," +
            "     \"departureCityName\": \"CARTAGENA\"," +
            "     \"departureCountry\": \"CO\"," +
            "     \"departureDate\": \"2018-11-28 00:00:00\"," +
            "     \"departureSubdivision\": \"\"," +
            "     \"departureTerminal\": \"TER COCTG\"," +
            "     \"departureUnloc\": \"COCTG\"," +
            "     \"conveyanceNumber\": \"19190003\"," +
            "     \"sequence\": 2," +
            "     \"serviceName\": \"NASP\"," +
            "     \"transitDuration\": \"14\"," +
            "     \"transportID\": \"\"," +
            "     \"transportName\": \"SEATRADE BLUE\"," +
            "     \"transportType\": \"Ocean Vessel\"," +
            "     \"transshipmentIndicator\": true" +
            "    }" +
            "   ]," +
            "   \"firstLegIsFeeder\": false" +
            "  }" +
            " ]" +
            "}";
    private final ZonedDateTime departureDate = ZonedDateTime.of(2018, 11, 5, 0, 0, 0, 0, ZoneId.of("UTC"));
    private final ZonedDateTime arriveDate = ZonedDateTime.of(2018, 11, 8, 0, 0, 0, 0, ZoneId.of("UTC"));
    private MarfretScheduleTranslatorFunction marfretScheduleTranslatorFunction;
    private List<Map> externalScheduleList;
    private Map<String, Object> externalDirectSchedule;

    @Before
    public void setUp() throws Exception {
        marfretScheduleTranslatorFunction = new MarfretScheduleTranslatorFunction();
        externalScheduleList = objectMapper.readValue(sourceJSON, List.class);
        List<Map> externalSchedules = (List<Map>)externalScheduleList.get(0).getOrDefault("direct", new ArrayList<>());;
        externalDirectSchedule = externalSchedules.get(0);
    }

    @Test
    public void testTranslate() {
        List<Schedule> inttraScechedule = marfretScheduleTranslatorFunction.translate(externalScheduleList);
        assertEquals(2, inttraScechedule.size());
    }

    @Test
    public void getScac() {
        assertTrue(marfretScheduleTranslatorFunction.getScac(externalDirectSchedule).equalsIgnoreCase("MFUS"));
    }

    @Test
    public void getCarrierName() {
        assertTrue(marfretScheduleTranslatorFunction.getCarrierName(externalDirectSchedule).equalsIgnoreCase("MARFRET"));
    }

    @Test
    public void getServiceName() {
        assertTrue(marfretScheduleTranslatorFunction.getServiceName(externalDirectSchedule).equalsIgnoreCase("Marfret Med-Caribbean Service"));
    }

    @Test
    public void getVesselName() {
        assertTrue(marfretScheduleTranslatorFunction.getVesselName(externalDirectSchedule).equalsIgnoreCase("HSL NIKE"));
    }

    @Test
    public void getVoyageNumber() {
        assertTrue(marfretScheduleTranslatorFunction.getVoyageNumber(externalDirectSchedule).equalsIgnoreCase("18050044"));
    }

    @Test
    public void getImoNumber() {
        assertTrue(marfretScheduleTranslatorFunction.getImoNumber(externalDirectSchedule).equalsIgnoreCase("9301457"));
    }

    @Test
    public void getOriginUnloc() {
        assertTrue(marfretScheduleTranslatorFunction.getOriginUnloc(externalDirectSchedule).equalsIgnoreCase("ITLIV"));
    }

    @Test
    public void getOriginTerminal() {
        assertTrue(marfretScheduleTranslatorFunction.getOriginTerminal(externalDirectSchedule).equalsIgnoreCase("TDT"));
    }

    @Test
    public void getDestinationUnloc() {
        assertTrue(marfretScheduleTranslatorFunction.getDestinationUnloc(externalDirectSchedule).equalsIgnoreCase("FRMRS"));
    }

    @Test
    public void getDestinationTerminal() {
        assertTrue(marfretScheduleTranslatorFunction.getDestinationTerminal(externalDirectSchedule).equalsIgnoreCase("P.157"));
    }

    @Test
    public void getTerminalCutoff() {
        assertEquals(marfretScheduleTranslatorFunction.getTerminalCutoff(externalDirectSchedule), departureDate);
    }

    @Test
    public void getBkCutoff() {
        assertEquals(marfretScheduleTranslatorFunction.getBkCutoff(externalDirectSchedule), departureDate);
    }

    @Test
    public void getSiCutoff() {
        assertEquals(marfretScheduleTranslatorFunction.getSiCutoff(externalDirectSchedule), departureDate);
    }

    @Test
    public void getHazBkCutoff() {
        assertEquals(marfretScheduleTranslatorFunction.getHazBkCutoff(externalDirectSchedule), departureDate);
    }

    @Test
    public void getVgmCutoff() {
        assertNull(marfretScheduleTranslatorFunction.getVgmCutoff(externalDirectSchedule));
    }

    @Test
    public void getReeferCutoff() {
        assertEquals(marfretScheduleTranslatorFunction.getReeferCutoff(externalDirectSchedule), departureDate);
    }

    @Test
    public void getOriginDepartureDate() {
        assertEquals(marfretScheduleTranslatorFunction.getOriginDepartureDate(externalDirectSchedule), departureDate);
    }

    @Test
    public void getDestinationArrivalDate() {
        assertEquals(marfretScheduleTranslatorFunction.getDestinationArrivalDate(externalDirectSchedule), arriveDate);
    }

    @Test
    public void getTotalDuration() {
        assertEquals(marfretScheduleTranslatorFunction.getTotalDuration(externalDirectSchedule), new Integer(4));
    }

    @Test
    public void getTransportLegs() {
        assertEquals(marfretScheduleTranslatorFunction.getTransportLegs(externalDirectSchedule).size(), 0);
    }
}