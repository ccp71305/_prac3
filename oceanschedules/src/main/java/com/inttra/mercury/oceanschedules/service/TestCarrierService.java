package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import lombok.extern.slf4j.Slf4j;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
@Slf4j
public class TestCarrierService {

    private final static int DATE_LENGTH = 10;

    private final class Durations {

        int total;
        int leg1;
        int leg2;
        int leg3;

        public Durations(int total,
                int leg1,
                int leg2,
                int leg3) {
            this.total = total;
            this.leg1 = leg1;
            this.leg2 = leg2;
            this.leg3 = leg3;
        }

    }
    private final Durations SCHEdULE_1 = new Durations(51, 5, 21, 27);
    private final Durations SCHEdULE_2 = new Durations(41, 5, 14, 24);
    private final Durations SCHEdULE_3 = new Durations(23, 5, 9, 12);
    private final Durations SCHEdULE_4 = new Durations(19, 3, 10, 9);
    private final Durations SCHEdULE_5 = new Durations(54, 0, 0, 0);

    private final static String result = new StringBuilder()
            .append("[{")
            .append(" \"scac\": \"CA20\",")
            .append(" \"carrierName\": \"Imperial Shipping Lines Inc.\",")
            .append(" \"terminalCutoff\": \"2017-03-19 20:00:00\",")
            .append(" \"estimatedterminalCutoff\":true,")
            .append(" \"bkCutoff\": \"2017-03-13 20:00:00\",")
            .append(" \"sicCtoff\": \"2017-03-16 20:00:00\",")
            .append(" \"hazBkCutoff\": \"2017-03-12 20:00:00\",")
            .append(" \"vgmCutoff\": \"2017-03-17 20:00:00\",")
            .append(" \"reeferCutoff\": \"2017-03-10 20:00:00\",")
            .append(" \"serviceName\": \"ISL-45292\",")
            .append(" \"vesselName\": \"Vessel - CE380A5\",")
            .append(" \"voyagenNmber\": \"720E\",")
            .append(" \"imoNumber\": \"9142281\",")
            .append(" \"originUnloc\": \"SGSIN\",")
            .append(" \"originCityName\": \"SINGAPORE\",")
            .append(" \"originSubdivision\": null,")
            .append(" \"originCountry\": \"SINGAPORE\",")
            .append(" \"originTerminal\": \"PORT-578\",")
            .append(" \"originDepartureDate\": \"2017-03-25 20:00:00\",")
            .append(" \"destinationUnloc\": \"JPFKY\",")
            .append(" \"destinationCityName\": \"FUKUYAMA\",")
            .append(" \"destinationSubdivision\": \"HIROSIMA (HIROSHIMA)\",")
            .append(" \"destinationCountry\": \"JAPAN\",")
            .append(" \"destinationTerminal\": \"PORT-1DC\",")
            .append(" \"destinationArrivalDate\": \"2017-05-14 00:00:00\",")
            .append(" \"scheduleType\":\"transshipment\",")
            .append(" \"totalDuration\": 51,")
            .append(" \"legs\": [{")
            .append("  \"sequence\": 1,")
            .append("  \"serviceName\": \"ISL-45292\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - CE380A5\",")
            .append("  \"conveyanceNumber\": \"720E\",")
            .append("  \"transportId\": \"9142281\",")
            .append("  \"departureUnloc\": \"SGSIN\",")
            .append("  \"departureCityName\": \"SINGAPORE\",")
            .append("  \"departureSubdivision\": \"\",")
            .append("  \"departureCountry\": \"SINGAPORE\",")
            .append("  \"departureTerminal\": \"PORT-578\",")
            .append("  \"departureDate\": \"2017-03-25 20:00:00\",")
            .append("  \"arrivalUnloc\": \"VNVUT\",")
            .append("  \"arrivalCityName\": \"VUNG TAU\",")
            .append("  \"arrivalSubdivision\": \"\",")
            .append("  \"arrivalCountry\": \"VIETNAM\",")
            .append("  \"arrivalTerminal\": \"PORT-E0F\",")
            .append("  \"arrivalDate\": \"2017-03-29 00:00:00\",")
            .append("  \"transitDuration\": 5,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": null,")
            .append("  \"last_leg\": 33,")
            .append("  \"sched_id\": 6061")
            .append(" }, {")
            .append("  \"sequence\": 2,")
            .append("  \"serviceName\": \"ISL-26610365\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - 32B1BEA\",")
            .append("  \"conveyanceNumber\": \"130N\",")
            .append("  \"transportId\": \"9256681\",")
            .append("  \"departureUnloc\": \"VNVUT\",")
            .append("  \"departureCityName\": \"VUNG TAU\",")
            .append("  \"departureSubdivision\": \"\",")
            .append("  \"departureCountry\": \"VIETNAM\",")
            .append("  \"departureTerminal\": \"PORT-E0F\",")
            .append("  \"departureDate\": \"2017-03-29 00:00:00\",")
            .append("  \"arrivalUnloc\": \"NZAKL\",")
            .append("  \"arrivalCityName\": \"AUCKLAND\",")
            .append("  \"arrivalSubdivision\": \"AUCKLAND\",")
            .append("  \"arrivalCountry\": \"NEW ZEALAND\",")
            .append("  \"arrivalTerminal\": \"PORT-6B3\",")
            .append("  \"arrivalDate\": \"2017-04-18 00:00:00\",")
            .append("  \"transitDuration\": 21,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": \"Vessel - CE380A5\",")
            .append("  \"last_leg\": 33,")
            .append("  \"sched_id\": 6061")
            .append(" }, {")
            .append("  \"sequence\": 3,")
            .append("  \"serviceName\": \"ISL-918732\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - 1923786\",")
            .append("  \"conveyanceNumber\": \"331E\",")
            .append("  \"transportId\": \"9636363\",")
            .append("  \"departureUnloc\": \"NZAKL\",")
            .append("  \"departureCityName\": \"AUCKLAND\",")
            .append("  \"departureSubdivision\": \"AUCKLAND\",")
            .append("  \"departureCountry\": \"NEW ZEALAND\",")
            .append("  \"departureTerminal\": \"PORT-6B3\",")
            .append("  \"departureDate\": \"2017-04-18 00:00:00\",")
            .append("  \"arrivalUnloc\": \"JPFKY\",")
            .append("  \"arrivalCityName\": \"FUKUYAMA\",")
            .append("  \"arrivalSubdivision\": \"HIROSIMA (HIROSHIMA)\",")
            .append("  \"arrivalCountry\": \"JAPAN\",")
            .append("  \"arrivalTerminal\": \"PORT-1DC\",")
            .append("  \"arrivalDate\": \"2017-05-14 00:00:00\",")
            .append("  \"transitDuration\": 27,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": \"Vessel - 32B1BEA\",")
            .append("  \"last_leg\": 33,")
            .append("  \"sched_id\": 6061")
            .append(" }]")
            .append("}, {")
            .append(" \"scac\": \"CA20\",")
            .append(" \"carrierName\": \"Imperial Shipping Lines Inc.\",")
            .append(" \"terminalCutoff\": \"2017-03-29 11:54:00\",")
            .append(" \"estimatedterminalCutoff\":false,")
            .append(" \"bkCutoff\": \"2017-03-22 11:54:00\",")
            .append(" \"sicCtoff\": \"2017-03-24 11:54:00\",")
            .append(" \"hazBkCutoff\": \"2017-03-22 11:54:00\",")
            .append(" \"vgmCutoff\": \"2017-03-26 11:54:00\",")
            .append(" \"reeferCutoff\": \"2017-03-21 11:54:00\",")
            .append(" \"serviceName\": \"ISL-B0180\",")
            .append(" \"vesselName\": \"Vessel - 2E20F9E\",")
            .append(" \"voyagenNmber\": \"487E\",")
            .append(" \"imoNumber\": \"9646642\",")
            .append(" \"originUnloc\": \"KRPUS\",")
            .append(" \"originCityName\": \"BUSAN\",")
            .append(" \"originSubdivision\": null,")
            .append(" \"originCountry\": \"KOREA, SOUTH\",")
            .append(" \"originTerminal\": \"PORT-BCE\",")
            .append(" \"originDepartureDate\": \"2017-04-04 11:54:00\",")
            .append(" \"destinationUnloc\": \"JPFKY\",")
            .append(" \"destinationCityName\": \"FUKUYAMA\",")
            .append(" \"destinationSubdivision\": \"HIROSIMA (HIROSHIMA)\",")
            .append(" \"destinationCountry\": \"JAPAN\",")
            .append(" \"destinationTerminal\": \"PORT-1DC\",")
            .append(" \"destinationArrivalDate\": \"2017-05-14 00:00:00\",")
            .append(" \"totalDuration\": 41,")
            .append(" \"scheduleType\":\"transshipment\",")
            .append(" \"legs\": [{")
            .append("  \"sequence\": 1,")
            .append("  \"serviceName\": \"ISL-B0180\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - 2E20F9E\",")
            .append("  \"conveyanceNumber\": \"487E\",")
            .append("  \"transportId\": \"9646642\",")
            .append("  \"departureUnloc\": \"KRPUS\",")
            .append("  \"departureCityName\": \"BUSAN\",")
            .append("  \"departureSubdivision\": \"\",")
            .append("  \"departureCountry\": \"KOREA, SOUTH\",")
            .append("  \"departureTerminal\": \"PORT-BCE\",")
            .append("  \"departureDate\": \"2017-04-04 11:54:00\",")
            .append("  \"arrivalUnloc\": \"JPSEN\",")
            .append("  \"arrivalCityName\": \"SATSUMASENDAI\",")
            .append("  \"arrivalSubdivision\": \"KAGOSIMA (KAGOSHIMA)\",")
            .append("  \"arrivalCountry\": \"JAPAN\",")
            .append("  \"arrivalTerminal\": \"PORT-E16\",")
            .append("  \"arrivalDate\": \"2017-04-08 00:00:00\",")
            .append("  \"transitDuration\": 5,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": null,")
            .append("  \"last_leg\": 16,")
            .append("  \"sched_id\": 6065")
            .append(" }, {")
            .append("  \"sequence\": 2,")
            .append("  \"serviceName\": \"ISL-50188203\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - 2D8CCAD\",")
            .append("  \"conveyanceNumber\": \"309E\",")
            .append("  \"transportId\": \"9276807\",")
            .append("  \"departureUnloc\": \"JPSEN\",")
            .append("  \"departureCityName\": \"SATSUMASENDAI\",")
            .append("  \"departureSubdivision\": \"KAGOSIMA (KAGOSHIMA)\",")
            .append("  \"departureCountry\": \"JAPAN\",")
            .append("  \"departureTerminal\": \"PORT-E16\",")
            .append("  \"departureDate\": \"2017-04-08 00:00:00\",")
            .append("  \"arrivalUnloc\": \"CNNKG\",")
            .append("  \"arrivalCityName\": \"NANJING LUKOU INTERNATIONAL APT\",")
            .append("  \"arrivalSubdivision\": \"JIANGSU\",")
            .append("  \"arrivalCountry\": \"CHINA\",")
            .append("  \"arrivalTerminal\": \"PORT-351\",")
            .append("  \"arrivalDate\": \"2017-04-21 00:00:00\",")
            .append("  \"transitDuration\": 14,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": \"Vessel - 2E20F9E\",")
            .append("  \"last_leg\": 16,")
            .append("  \"sched_id\": 6065")
            .append(" }, {")
            .append("  \"sequence\": 3,")
            .append("  \"serviceName\": \"ISL-19723\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - 01237\",")
            .append("  \"conveyanceNumber\": \"444E\",")
            .append("  \"transportId\": \"9112312\",")
            .append("  \"departureUnloc\": \"CNNKG\",")
            .append("  \"departureCityName\": \"NANJING LUKOU INTERNATIONAL APT\",")
            .append("  \"departureSubdivision\": \"JIANGSU\",")
            .append("  \"departureCountry\": \"CHINA\",")
            .append("  \"departureTerminal\": \"PORT-351\",")
            .append("  \"departureDate\": \"2017-04-21 00:00:00\",")
            .append("  \"arrivalUnloc\": \"JPFKY\",")
            .append("  \"arrivalCityName\": \"FUKUYAMA\",")
            .append("  \"arrivalSubdivision\": \"HIROSIMA (HIROSHIMA)\",")
            .append("  \"arrivalCountry\": \"JAPAN\",")
            .append("  \"arrivalTerminal\": \"PORT-1DC\",")
            .append("  \"arrivalDate\": \"2017-05-14 00:00:00\",")
            .append("  \"transitDuration\": 24,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": \"Vessel - 2D8CCAD\",")
            .append("  \"last_leg\": 16,")
            .append("  \"sched_id\": 6065")
            .append(" }]")
            .append("}, {")
            .append(" \"scac\": \"CA20\",")
            .append(" \"carrierName\": \"Imperial Shipping Lines Inc.\",")
            .append(" \"terminalCutoff\": \"2017-04-09 19:00:00\",")
            .append(" \"estimatedterminalCutoff\":true,")
            .append(" \"bkCutoff\": \"2017-04-03 19:00:00\",")
            .append(" \"sicCtoff\": \"2017-04-06 19:00:00\",")
            .append(" \"hazBkCutoff\": \"2017-03-31 19:00:00\",")
            .append(" \"vgmCutoff\": \"2017-04-06 19:00:00\",")
            .append(" \"reeferCutoff\": \"2017-04-01 19:00:00\",")
            .append(" \"serviceName\": \"ISL-20C45\",")
            .append(" \"vesselName\": \"Vessel - FF0999B\",")
            .append(" \"voyagenNmber\": \"751E\",")
            .append(" \"imoNumber\": \"9363497\",")
            .append(" \"originUnloc\": \"CNNGB\",")
            .append(" \"originCityName\": \"NINGBO\",")
            .append(" \"originSubdivision\": \"ZHEJIANG\",")
            .append(" \"originCountry\": \"CHINA\",")
            .append(" \"originTerminal\": \"PORT-165\",")
            .append(" \"originDepartureDate\": \"2017-04-11 19:00:00\",")
            .append(" \"destinationUnloc\": \"CNCKG\",")
            .append(" \"destinationCityName\": \"CHONGQING\",")
            .append(" \"destinationSubdivision\": \"SICHUAN\",")
            .append(" \"destinationCountry\": \"CHINA\",")
            .append(" \"destinationTerminal\": \"PORT-D3B\",")
            .append(" \"destinationArrivalDate\": \"2017-05-03 00:00:00\",")
            .append(" \"totalDuration\": 23,")
            .append(" \"scheduleType\":\"transshipment\",")
            .append(" \"legs\": [{")
            .append("  \"sequence\": 1,")
            .append("  \"serviceName\": \"ISL-20C45\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - FF0999B\",")
            .append("  \"conveyanceNumber\": \"751E\",")
            .append("  \"transportId\": \"9363497\",")
            .append("  \"departureUnloc\": \"CNNGB\",")
            .append("  \"departureCityName\": \"NINGBO\",")
            .append("  \"departureSubdivision\": \"ZHEJIANG\",")
            .append("  \"departureCountry\": \"CHINA\",")
            .append("  \"departureTerminal\": \"PORT-165\",")
            .append("  \"departureDate\": \"2017-04-11 19:00:00\",")
            .append("  \"arrivalUnloc\": \"CNSHA\",")
            .append("  \"arrivalCityName\": \"SHANGHAI\",")
            .append("  \"arrivalSubdivision\": \"SHANGHAI\",")
            .append("  \"arrivalCountry\": \"CHINA\",")
            .append("  \"arrivalTerminal\": \"PORT-C95\",")
            .append("  \"arrivalDate\": \"2017-04-14 14:00:00\",")
            .append("  \"transitDuration\": 2,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": null,")
            .append("  \"last_leg\": 7,")
            .append("  \"sched_id\": 6066")
            .append(" }, {")
            .append("  \"sequence\": 2,")
            .append("  \"serviceName\": \"ISL-76273174\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - 1960C0F\",")
            .append("  \"conveyanceNumber\": \"511N\",")
            .append("  \"transportId\": \"9458283\",")
            .append("  \"departureUnloc\": \"CNSHA\",")
            .append("  \"departureCityName\": \"SHANGHAI\",")
            .append("  \"departureSubdivision\": \"SHANGHAI\",")
            .append("  \"departureCountry\": \"CHINA\",")
            .append("  \"departureTerminal\": \"PORT-C95\",")
            .append("  \"departureDate\": \"2017-04-14 14:00:00\",")
            .append("  \"arrivalUnloc\": \"CNYZH\",")
            .append("  \"arrivalCityName\": \"YANGZHOU\",")
            .append("  \"arrivalSubdivision\": \"JIANGSU\",")
            .append("  \"arrivalCountry\": \"CHINA\",")
            .append("  \"arrivalTerminal\": \"PORT-BF6\",")
            .append("  \"arrivalDate\": \"2017-04-22 00:00:00\",")
            .append("  \"transitDuration\": 9,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": \"Vessel - FF0999B\",")
            .append("  \"last_leg\": 7,")
            .append("  \"sched_id\": 6066")
            .append(" }, {")
            .append("  \"sequence\": 3,")
            .append("  \"serviceName\": \"ISL-017432\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - 918473\",")
            .append("  \"conveyanceNumber\": \"651W\",")
            .append("  \"transportId\": \"9938491\",")
            .append("  \"departureUnloc\": \"CNYZH\",")
            .append("  \"departureCityName\": \"YANGZHOU\",")
            .append("  \"departureSubdivision\": \"JIANGSU\",")
            .append("  \"departureCountry\": \"CHINA\",")
            .append("  \"departureTerminal\": \"PORT-BF6\",")
            .append("  \"departureDate\": \"2017-04-22 00:00:00\",")
            .append("  \"arrivalUnloc\": \"CNCKG\",")
            .append("  \"arrivalCityName\": \"CHONGQING\",")
            .append("  \"arrivalSubdivision\": \"SICHUAN\",")
            .append("  \"arrivalCountry\": \"CHINA\",")
            .append("  \"arrivalTerminal\": \"PORT-D3B\",")
            .append("  \"arrivalDate\": \"2017-05-03 00:00:00\",")
            .append("  \"transitDuration\": 12,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": \"Vessel - 1960C0F\",")
            .append("  \"last_leg\": 7,")
            .append("  \"sched_id\": 6066")
            .append(" }]")
            .append("}, {")
            .append(" \"scac\": \"CA20\",")
            .append(" \"carrierName\": \"Imperial Shipping Lines Inc.\",")
            .append(" \"terminalCutoff\": \"2017-04-10 14:00:00\",")
            .append(" \"estimatedterminalCutoff\":false,")
            .append(" \"bkCutoff\": \"2017-04-03 14:00:00\",")
            .append(" \"sicCtoff\": \"2017-04-06 14:00:00\",")
            .append(" \"hazBkCutoff\": \"2017-04-03 14:00:00\",")
            .append(" \"vgmCutoff\": \"2017-04-07 14:00:00\",")
            .append(" \"reeferCutoff\": \"2017-04-01 14:00:00\",")
            .append(" \"serviceName\": \"ISL-DA5C9\",")
            .append(" \"vesselName\": \"Vessel - 4DE1840\",")
            .append(" \"voyagenNmber\": \"184S\",")
            .append(" \"imoNumber\": \"9660126\",")
            .append(" \"originUnloc\": \"CNSHA\",")
            .append(" \"originCityName\": \"SHANGHAI\",")
            .append(" \"originSubdivision\": \"SHANGHAI\",")
            .append(" \"originCountry\": \"CHINA\",")
            .append(" \"originTerminal\": \"PORT-F43\",")
            .append(" \"originDepartureDate\": \"2017-04-14 14:00:00\",")
            .append(" \"destinationUnloc\": \"CNCKG\",")
            .append(" \"destinationCityName\": \"CHONGQING\",")
            .append(" \"destinationSubdivision\": \"SICHUAN\",")
            .append(" \"destinationCountry\": \"CHINA\",")
            .append(" \"destinationTerminal\": \"PORT-D3B\",")
            .append(" \"destinationArrivalDate\": \"2017-05-03 00:00:00\",")
            .append(" \"totalDuration\": 19,")
            .append(" \"scheduleType\":\"transshipment\",")
            .append(" \"legs\": [{")
            .append("  \"sequence\": 1,")
            .append("  \"serviceName\": \"ISL-DA5C9\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - 4DE1840\",")
            .append("  \"conveyanceNumber\": \"184S\",")
            .append("  \"transportId\": \"9660126\",")
            .append("  \"departureUnloc\": \"CNSHA\",")
            .append("  \"departureCityName\": \"SHANGHAI\",")
            .append("  \"departureSubdivision\": \"SHANGHAI\",")
            .append("  \"departureCountry\": \"CHINA\",")
            .append("  \"departureTerminal\": \"PORT-F43\",")
            .append("  \"departureDate\": \"2017-04-14 14:00:00\",")
            .append("  \"arrivalUnloc\": \"CNYTN\",")
            .append("  \"arrivalCityName\": \"YANTIAN\",")
            .append("  \"arrivalSubdivision\": \"GUANGDONG\",")
            .append("  \"arrivalCountry\": \"CHINA\",")
            .append("  \"arrivalTerminal\": \"PORT-B94\",")
            .append("  \"arrivalDate\": \"2017-04-16 06:00:00\",")
            .append("  \"transitDuration\": 3,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": null,")
            .append("  \"last_leg\": 6,")
            .append("  \"sched_id\": 6067")
            .append(" }, {")
            .append("  \"sequence\": 2,")
            .append("  \"serviceName\": \"ISL-82015876\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - 08B0D94\",")
            .append("  \"conveyanceNumber\": \"204S\",")
            .append("  \"transportId\": \"9161211\",")
            .append("  \"departureUnloc\": \"CNYTN\",")
            .append("  \"departureCityName\": \"YANTIAN\",")
            .append("  \"departureSubdivision\": \"GUANGDONG\",")
            .append("  \"departureCountry\": \"CHINA\",")
            .append("  \"departureTerminal\": \"PORT-B94\",")
            .append("  \"departureDate\": \"2017-04-16 06:00:00\",")
            .append("  \"arrivalUnloc\": \"CNWUH\",")
            .append("  \"arrivalCityName\": \"WUHAN\",")
            .append("  \"arrivalSubdivision\": \"HUBEI\",")
            .append("  \"arrivalCountry\": \"CHINA\",")
            .append("  \"arrivalTerminal\": \"PORT-FB7\",")
            .append("  \"arrivalDate\": \"2017-04-25 00:00:00\",")
            .append("  \"transitDuration\": 10,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": \"Vessel - 4DE1840\",")
            .append("  \"last_leg\": 6,")
            .append("  \"sched_id\": 6067")
            .append(" }, {")
            .append("  \"sequence\": 3,")
            .append("  \"serviceName\": \"ISL-917283\",")
            .append("  \"transportType\": \"Ocean Vessel\",")
            .append("  \"transportName\": \"Vessel - KADSAKH\",")
            .append("  \"conveyanceNumber\": \"204S\",")
            .append("  \"transportId\": \"9901237\",")
            .append("  \"departureUnloc\": \"CNWUH\",")
            .append("  \"departureCityName\": \"WUHAN\",")
            .append("  \"departureSubdivision\": \"HUBEI\",")
            .append("  \"departureCountry\": \"CHINA\",")
            .append("  \"departureTerminal\": \"PORT-FB7\",")
            .append("  \"departureDate\": \"2017-04-25 00:00:00\",")
            .append("  \"arrivalUnloc\": \"CNCKG\",")
            .append("  \"arrivalCityName\": \"CHONGQING\",")
            .append("  \"arrivalSubdivision\": \"SICHUAN\",")
            .append("  \"arrivalCountry\": \"CHINA\",")
            .append("  \"arrivalTerminal\": \"PORT-D3B\",")
            .append("  \"arrivalDate\": \"2017-05-03 00:00:00\",")
            .append("  \"transitDuration\": 9,")
            .append("  \"transshipmentIndicator\": \"Y\",")
            .append("  \"prev_vsl\": \"Vessel - 08B0D94\",")
            .append("  \"last_leg\": 6,")
            .append("  \"sched_id\": 6067")
            .append(" }]")
            .append("}, {")
            .append(" \"scac\": \"CA20\",")
            .append(" \"carrierName\": \"Imperial Shipping Lines Inc.\",")
            .append(" \"terminalCutoff\": \"2017-03-28 19:48:00\",")
            .append(" \"estimatedterminalCutoff\":true,")
            .append(" \"bkCutoff\": \"2017-03-21 19:48:00\",")
            .append(" \"sicCtoff\": \"2017-03-23 19:48:00\",")
            .append(" \"hazBkCutoff\": \"2017-03-21 19:48:00\",")
            .append(" \"vgmCutoff\": \"2017-03-27 19:48:00\",")
            .append(" \"reeferCutoff\": \"2017-03-19 19:48:00\",")
            .append(" \"serviceName\": \"ISL-33ACB\",")
            .append(" \"vesselName\": \"Vessel - 60EF93D\",")
            .append(" \"voyagenNmber\": \"655E\",")
            .append(" \"imoNumber\": \"9264334\",")
            .append(" \"originUnloc\": \"SGSIN\",")
            .append(" \"originCityName\": \"SINGAPORE\",")
            .append(" \"originSubdivision\": null,")
            .append(" \"originCountry\": \"SINGAPORE\",")
            .append(" \"originTerminal\": \"PORT-578\",")
            .append(" \"originDepartureDate\": \"2017-04-03 19:48:00\",")
            .append(" \"destinationUnloc\": \"CNZHE\",")
            .append(" \"destinationCityName\": \"ZHENJIANG\",")
            .append(" \"destinationSubdivision\": \"JIANGSU\",")
            .append(" \"destinationCountry\": \"CHINA\",")
            .append(" \"destinationTerminal\": \"PORT-C97\",")
            .append(" \"destinationArrivalDate\": \"2017-05-26 00:00:00\",")
            .append(" \"totalDuration\": 54,")
            .append(" \"scheduleType\":\"direct\",")
            .append(" \"legs\": []")
            .append("}]").toString();

    private final static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final GeographyClient geoLocationService;

    @Inject
    public TestCarrierService(GeographyClient geoLocationService) {
        this.geoLocationService = geoLocationService;
    }

    /**
     * {@inheritDoc}
     */
    public List<Schedule> getSchedules(String originPort,
            String destinationPort,
            String searchDate,
            String searchDateType) {
        List<Schedule> schedules = new ArrayList<>();
        Geography origin = getPort(originPort);
        Geography destination = getPort(destinationPort);
        ZonedDateTime startDate, endDate;
        if (searchDate.trim().length() == DATE_LENGTH) {
            searchDate = searchDate.trim() + " 00:00:00";
        }
        if (searchDateType.toLowerCase().contains("depart")) {
            startDate = FunctionUtils.convertToZonedDateTimeByPattern().apply(searchDate, TimeAttribute.SCHEDULE_DATE_PATTERN);
            endDate = null;
        } else {
            endDate = FunctionUtils.convertToZonedDateTimeByPattern().apply(searchDate, TimeAttribute.SCHEDULE_DATE_PATTERN);
            startDate = null;
        }
        schedules.add(getScheduleOne(origin, destination, startDate, endDate));
        schedules.add(getScheduleTwo(origin, destination, startDate, endDate));
        schedules.add(getScheduleThree(origin, destination, startDate, endDate));
        schedules.add(getScheduleFour(origin, destination, startDate, endDate));
        schedules.add(getScheduleFive(origin, destination, startDate, endDate));

        return schedules;
    }

    private Geography getPort(String port) {
        Optional<Geography> geoLocationDataByCode = geoLocationService.getGeoLocationDataByCode(port);
        Geography geography = null;
        if (geoLocationDataByCode.isPresent()) {
            geography = geoLocationDataByCode.get();
            geography.setUnLocode(port);
        }
        return geography;
    }

    private Schedule getScheduleOne(Geography origin, Geography destination, ZonedDateTime startDate, ZonedDateTime endDate) {
        Schedule sched = new Schedule();
        sched.setScac("CA20");
        sched.setCarrierName("Imperial Shipping Lines Inc.");
        sched.setServiceName("ISL-45292");
        sched.setVesselName("Vessel - CE380A5");
        sched.setVoyageNumber("720E");
        sched.setImoNumber("9142281");
        sched.setOriginUnloc(origin.getUnLocode());
        sched.setOriginCityName(origin.getLocationName());
        sched.setOriginSubdivision(origin.getSubdivisionName());
        sched.setOriginCountry(origin.getCountryName());
        sched.setOriginTerminal("PORT-578");

        sched.setDestinationUnloc(destination.getUnLocode());
        sched.setDestinationCityName(destination.getLocationName());
        sched.setDestinationSubdivision(destination.getSubdivisionName());
        sched.setDestinationCountry(destination.getCountryName());
        sched.setDestinationTerminal("PORT-1DC");

        int duration = SCHEdULE_1.total;
        if (startDate == null) {
            startDate = endDate.minusDays(duration - 1);
        } else if (endDate == null) {
            endDate = startDate.plusDays(duration - 1);
        }

        sched.setOriginDepartureDate(startDate);
        sched.setDestinationArrivalDate(endDate);
        sched.setTerminalCutoff(startDate.minusDays(4));
        sched.setBkCutoff(startDate.minusDays(12));
        sched.setSiCutoff(startDate.minusDays(4));
        sched.setHazBkCutoff(startDate.minusDays(13));
        sched.setVgmCutoff(startDate.minusDays(5));
        sched.setReeferCutoff(startDate.minusDays(3));
        sched.setTotalDuration(duration);
        sched.setScheduleType("transshipment");

        List<TransportLeg> legs = new ArrayList<>();
        TransportLeg leg1 = new TransportLeg();
        duration = SCHEdULE_1.leg1;
        leg1.setSequence(1);
        leg1.setServiceName("ISL-45292");
        leg1.setTransportType("Ocean Vessel");
        leg1.setTransportName("Vessel - CE380A5");
        leg1.setConveyanceNumber("720E");
        leg1.setTransportID("9142281");
        leg1.setDepartureUnloc(origin.getUnLocode());
        leg1.setDepartureCityName(origin.getLocationName());
        leg1.setDepartureSubdivision(origin.getSubdivisionName());
        leg1.setDepartureCountry(origin.getCountryName());
        leg1.setDepartureTerminal("PORT-578");
        leg1.setDepartureDate(startDate);
        leg1.setArrivalUnloc("VNVUT");
        leg1.setArrivalCityName("VUNG TAU");
        leg1.setArrivalSubdivision("");
        leg1.setArrivalCountry("VIETNAM");
        leg1.setArrivalTerminal("PORT-E0F");
        leg1.setArrivalDate(startDate.plusDays(duration - 1));
        leg1.setTransshipmentIndicator(true);
        leg1.setTransitDuration(duration);
        legs.add(leg1);

        duration = SCHEdULE_1.leg2;
        TransportLeg leg2 = new TransportLeg();
        leg2.setSequence(2);
        leg2.setServiceName("ISL-26610365");
        leg2.setTransportName("Vessel - 32B1BEA");
        leg2.setConveyanceNumber("130N");
        leg2.setTransportID("9256681");
        leg2.setDepartureUnloc(leg1.getArrivalUnloc());
        leg2.setDepartureCityName(leg1.getArrivalCityName());
        leg2.setDepartureCountry(leg1.getArrivalCountry());
        leg2.setDepartureSubdivision(leg1.getArrivalSubdivision());
        leg2.setDepartureTerminal(leg1.getArrivalTerminal());
        leg2.setDepartureDate(leg1.getArrivalDate());
        leg2.setArrivalUnloc("NZAKL");
        leg2.setArrivalCityName("AUCKLAND");
        leg2.setArrivalSubdivision("AUCKLAND");
        leg2.setArrivalCountry("NEW ZEALAND");
        leg2.setArrivalTerminal("PORT-6B3");
        leg2.setArrivalDate(leg1.getDepartureDate().plusDays(duration - 1));
        leg2.setTransitDuration(duration);
        legs.add(leg2);

        duration = SCHEdULE_1.leg3;
        TransportLeg leg3 = new TransportLeg();
        leg3.setSequence(3);
        leg3.setServiceName("ISL-918732");
        leg3.setTransportName("Vessel - 1923786");
        leg3.setConveyanceNumber("331E");
        leg3.setTransportID("9636363");
        leg3.setDepartureUnloc(leg2.getArrivalUnloc());
        leg3.setDepartureCityName(leg2.getArrivalCityName());
        leg3.setDepartureCountry(leg2.getArrivalCountry());
        leg3.setDepartureSubdivision(leg2.getArrivalSubdivision());
        leg3.setDepartureTerminal(leg2.getArrivalTerminal());
        leg3.setDepartureDate(leg2.getArrivalDate());
        leg3.setArrivalUnloc(destination.getUnLocode());
        leg3.setArrivalCityName(destination.getLocationName());
        leg3.setArrivalSubdivision(destination.getSubdivisionName());
        leg3.setArrivalCountry(destination.getCountryName());
        leg3.setArrivalTerminal("PORT-1DC");
        leg3.setArrivalDate(endDate);
        leg3.setTransitDuration(duration);
        legs.add(leg3);

        sched.setLegs(legs);
        return sched;
    }

    private Schedule getScheduleTwo(Geography origin, Geography destination, ZonedDateTime startDate, ZonedDateTime endDate) {
        Schedule sched = new Schedule();
        sched.setScac("CA20");
        sched.setCarrierName("Imperial Shipping Lines Inc.");
        sched.setServiceName("ISL-B0180");
        sched.setVesselName("Vessel - 2E20F9E");
        sched.setVoyageNumber("487E");
        sched.setImoNumber("9646642");
        sched.setOriginUnloc(origin.getUnLocode());
        sched.setOriginCityName(origin.getLocationName());
        sched.setOriginSubdivision(origin.getSubdivisionName());
        sched.setOriginCountry(origin.getCountryName());
        sched.setOriginTerminal("PORT-BCE");

        sched.setDestinationUnloc(destination.getUnLocode());
        sched.setDestinationCityName(destination.getLocationName());
        sched.setDestinationSubdivision(destination.getSubdivisionName());
        sched.setDestinationCountry(destination.getCountryName());
        sched.setDestinationTerminal("PORT-1DC");

        int duration = SCHEdULE_2.total;
        if (startDate == null) {
            startDate = endDate.minusDays(duration - 1);
        } else if (endDate == null) {
            endDate = startDate.plusDays(duration - 1);
        }

        sched.setOriginDepartureDate(startDate);
        sched.setDestinationArrivalDate(endDate);
        sched.setTerminalCutoff(startDate.minusDays(4));
        sched.setBkCutoff(startDate.minusDays(12));
        sched.setSiCutoff(startDate.minusDays(4));
        sched.setHazBkCutoff(startDate.minusDays(13));
        sched.setVgmCutoff(startDate.minusDays(5));
        sched.setReeferCutoff(startDate.minusDays(3));
        sched.setTotalDuration(duration);
        sched.setScheduleType("transshipment");

        List<TransportLeg> legs = new ArrayList<>();
        TransportLeg leg1 = new TransportLeg();
        duration = SCHEdULE_2.leg1;
        leg1.setSequence(1);
        leg1.setServiceName("ISL-B0180");
        leg1.setTransportType("Ocean Vessel");
        leg1.setTransportName("Vessel - 2E20F9E");
        leg1.setConveyanceNumber("487E");
        leg1.setTransportID("9646642");
        leg1.setDepartureUnloc(origin.getUnLocode());
        leg1.setDepartureCityName(origin.getLocationName());
        leg1.setDepartureSubdivision(origin.getSubdivisionName());
        leg1.setDepartureCountry(origin.getCountryName());
        leg1.setDepartureTerminal("PORT-BCE");
        leg1.setDepartureDate(startDate);
        leg1.setArrivalUnloc("JPSEN");
        leg1.setArrivalCityName("SATSUMASENDAI");
        leg1.setArrivalSubdivision("KAGOSIMA (KAGOSHIMA");
        leg1.setArrivalCountry("JAPAN");
        leg1.setArrivalTerminal("PORT-E16");
        leg1.setArrivalDate(startDate.plusDays(duration - 1));
        leg1.setTransshipmentIndicator(true);
        leg1.setTransitDuration(duration);
        legs.add(leg1);

        duration = SCHEdULE_2.leg2;
        TransportLeg leg2 = new TransportLeg();
        leg2.setSequence(2);
        leg2.setServiceName("ISL-50188203");
        leg2.setTransportName("Vessel - 2D8CCAD");
        leg2.setConveyanceNumber("309E");
        leg2.setTransportID("9276807");
        leg2.setDepartureUnloc(leg1.getArrivalUnloc());
        leg2.setDepartureCityName(leg1.getArrivalCityName());
        leg2.setDepartureCountry(leg1.getArrivalCountry());
        leg2.setDepartureSubdivision(leg1.getArrivalSubdivision());
        leg2.setDepartureTerminal(leg1.getArrivalTerminal());
        leg2.setDepartureDate(leg1.getArrivalDate());
        leg2.setArrivalUnloc("CNNKG");
        leg2.setArrivalCityName("NANJING LUKOU INTERNATIONAL APT");
        leg2.setArrivalSubdivision("JIANGSU");
        leg2.setArrivalCountry("CHINA");
        leg2.setArrivalTerminal("PORT-351");
        leg2.setArrivalDate(leg1.getDepartureDate().plusDays(duration - 1));
        leg2.setTransitDuration(duration);
        legs.add(leg2);

        duration = SCHEdULE_2.leg3;
        TransportLeg leg3 = new TransportLeg();
        leg3.setSequence(3);
        leg3.setServiceName("ISL-19723");
        leg3.setTransportName("Vessel - 01237");
        leg3.setConveyanceNumber("444E");
        leg3.setTransportID("9112312");
        leg3.setDepartureUnloc(leg2.getArrivalUnloc());
        leg3.setDepartureCityName(leg2.getArrivalCityName());
        leg3.setDepartureCountry(leg2.getArrivalCountry());
        leg3.setDepartureSubdivision(leg2.getArrivalSubdivision());
        leg3.setDepartureTerminal(leg2.getArrivalTerminal());
        leg3.setDepartureDate(leg2.getArrivalDate());
        leg3.setArrivalUnloc(destination.getUnLocode());
        leg3.setArrivalCityName(destination.getLocationName());
        leg3.setArrivalSubdivision(destination.getSubdivisionName());
        leg3.setArrivalCountry(destination.getCountryName());
        leg3.setArrivalTerminal("PORT-1DC");
        leg3.setArrivalDate(endDate);
        leg3.setTransitDuration(duration);
        legs.add(leg3);

        sched.setLegs(legs);
        return sched;
    }

    private Schedule getScheduleThree(Geography origin, Geography destination, ZonedDateTime startDate, ZonedDateTime endDate) {
        Schedule sched = new Schedule();
        sched.setScac("CA20");
        sched.setCarrierName("Imperial Shipping Lines Inc.");
        sched.setServiceName("ISL-20C45");
        sched.setVesselName("Vessel - FF0999B");
        sched.setVoyageNumber("751E");
        sched.setImoNumber("9363497");
        sched.setOriginUnloc(origin.getUnLocode());
        sched.setOriginCityName(origin.getLocationName());
        sched.setOriginSubdivision(origin.getSubdivisionName());
        sched.setOriginCountry(origin.getCountryName());
        sched.setOriginTerminal("PORT-165");

        sched.setDestinationUnloc(destination.getUnLocode());
        sched.setDestinationCityName(destination.getLocationName());
        sched.setDestinationSubdivision(destination.getSubdivisionName());
        sched.setDestinationCountry(destination.getCountryName());
        sched.setDestinationTerminal("PORT-D3B");

        int duration = SCHEdULE_3.total;
        if (startDate == null) {
            startDate = endDate.minusDays(duration - 1);
        } else if (endDate == null) {
            endDate = startDate.plusDays(duration - 1);
        }

        sched.setOriginDepartureDate(startDate);
        sched.setDestinationArrivalDate(endDate);
        sched.setTerminalCutoff(startDate.minusDays(4));
        sched.setBkCutoff(startDate.minusDays(12));
        sched.setSiCutoff(startDate.minusDays(4));
        sched.setHazBkCutoff(startDate.minusDays(13));
        sched.setVgmCutoff(startDate.minusDays(5));
        sched.setReeferCutoff(startDate.minusDays(3));
        sched.setTotalDuration(duration);
        sched.setScheduleType("transshipment");

        List<TransportLeg> legs = new ArrayList<>();
        TransportLeg leg1 = new TransportLeg();
        duration = SCHEdULE_3.leg1;
        leg1.setSequence(1);
        leg1.setServiceName("ISL-20C45");
        leg1.setTransportType("Ocean Vessel");
        leg1.setTransportName("Vessel - FF0999B");
        leg1.setConveyanceNumber("751E");
        leg1.setTransportID("9363497");
        leg1.setDepartureUnloc(origin.getUnLocode());
        leg1.setDepartureCityName(origin.getLocationName());
        leg1.setDepartureSubdivision(origin.getSubdivisionName());
        leg1.setDepartureCountry(origin.getCountryName());
        leg1.setDepartureTerminal("PORT-165");
        leg1.setDepartureDate(startDate);
        leg1.setArrivalUnloc("CNSHA");
        leg1.setArrivalCityName("SHANGHAI PT");
        leg1.setArrivalSubdivision("SHANGHAI");
        leg1.setArrivalCountry("CHINA");
        leg1.setArrivalTerminal("PORT-C95");
        leg1.setArrivalDate(startDate.plusDays(duration - 1));
        leg1.setTransshipmentIndicator(true);
        leg1.setTransitDuration(duration);
        legs.add(leg1);

        duration = SCHEdULE_3.leg2;
        TransportLeg leg2 = new TransportLeg();
        leg2.setSequence(2);
        leg2.setServiceName("ISL-76273174");
        leg2.setTransportName("Vessel - 1960C0F");
        leg2.setConveyanceNumber("511N");
        leg2.setTransportID("9458283");
        leg2.setDepartureUnloc(leg1.getArrivalUnloc());
        leg2.setDepartureCityName(leg1.getArrivalCityName());
        leg2.setDepartureCountry(leg1.getArrivalCountry());
        leg2.setDepartureSubdivision(leg1.getArrivalSubdivision());
        leg2.setDepartureTerminal(leg1.getArrivalTerminal());
        leg2.setDepartureDate(leg1.getArrivalDate());
        leg2.setArrivalUnloc("CNYZH");
        leg2.setArrivalCityName("YANGZHOU");
        leg2.setArrivalSubdivision("JIANGSU");
        leg2.setArrivalCountry("CHINA");
        leg2.setArrivalTerminal("PORT-BF6");
        leg2.setArrivalDate(leg1.getDepartureDate().plusDays(duration - 1));
        leg2.setTransitDuration(duration);
        legs.add(leg2);

        duration = SCHEdULE_3.leg3;
        TransportLeg leg3 = new TransportLeg();
        leg3.setSequence(3);
        leg3.setServiceName("ISL-017432");
        leg3.setTransportName("Vessel - 918473");
        leg3.setConveyanceNumber("651W");
        leg3.setTransportID("9938491");
        leg3.setDepartureUnloc(leg2.getArrivalUnloc());
        leg3.setDepartureCityName(leg2.getArrivalCityName());
        leg3.setDepartureCountry(leg2.getArrivalCountry());
        leg3.setDepartureSubdivision(leg2.getArrivalSubdivision());
        leg3.setDepartureTerminal(leg2.getArrivalTerminal());
        leg3.setDepartureDate(leg2.getArrivalDate());
        leg3.setArrivalUnloc(destination.getUnLocode());
        leg3.setArrivalCityName(destination.getLocationName());
        leg3.setArrivalSubdivision(destination.getSubdivisionName());
        leg3.setArrivalCountry(destination.getCountryName());
        leg3.setArrivalTerminal("PORT-D3B");
        leg3.setArrivalDate(endDate);
        leg3.setTransitDuration(duration);
        legs.add(leg3);

        sched.setLegs(legs);
        return sched;
    }

    private Schedule getScheduleFour(Geography origin, Geography destination, ZonedDateTime startDate, ZonedDateTime endDate) {
        Schedule sched = new Schedule();
        sched.setScac("CA20");
        sched.setCarrierName("Imperial Shipping Lines Inc.");
        sched.setServiceName("ISL-DA5C9");
        sched.setVesselName("Vessel - 4DE1840");
        sched.setVoyageNumber("184S");
        sched.setImoNumber("9660126");
        sched.setOriginUnloc(origin.getUnLocode());
        sched.setOriginCityName(origin.getLocationName());
        sched.setOriginSubdivision(origin.getSubdivisionName());
        sched.setOriginCountry(origin.getCountryName());
        sched.setOriginTerminal("PORT-F43");

        sched.setDestinationUnloc(destination.getUnLocode());
        sched.setDestinationCityName(destination.getLocationName());
        sched.setDestinationSubdivision(destination.getSubdivisionName());
        sched.setDestinationCountry(destination.getCountryName());
        sched.setDestinationTerminal("PORT-D3B");

        int duration = SCHEdULE_4.total;
        if (startDate == null) {
            startDate = endDate.minusDays(duration - 1);
        } else if (endDate == null) {
            endDate = startDate.plusDays(duration - 1);
        }

        sched.setOriginDepartureDate(startDate);
        sched.setDestinationArrivalDate(endDate);
        sched.setTerminalCutoff(startDate.minusDays(4));
        sched.setBkCutoff(startDate.minusDays(12));
        sched.setSiCutoff(startDate.minusDays(4));
        sched.setHazBkCutoff(startDate.minusDays(13));
        sched.setVgmCutoff(startDate.minusDays(5));
        sched.setReeferCutoff(startDate.minusDays(3));
        sched.setTotalDuration(duration);
        sched.setScheduleType("transshipment");

        List<TransportLeg> legs = new ArrayList<>();
        TransportLeg leg1 = new TransportLeg();
        duration = SCHEdULE_4.leg1;
        leg1.setSequence(1);
        leg1.setServiceName("ISL-DA5C9");
        leg1.setTransportType("Ocean Vessel");
        leg1.setTransportName("Vessel - 4DE1840");
        leg1.setConveyanceNumber("184S");
        leg1.setTransportID("9660126");
        leg1.setDepartureUnloc(origin.getUnLocode());
        leg1.setDepartureCityName(origin.getLocationName());
        leg1.setDepartureSubdivision(origin.getSubdivisionName());
        leg1.setDepartureCountry(origin.getCountryName());
        leg1.setDepartureTerminal("PORT-F43");
        leg1.setDepartureDate(startDate);
        leg1.setArrivalUnloc("CNYTN");
        leg1.setArrivalCityName("YANTIAN");
        leg1.setArrivalSubdivision("GUANGDONG");
        leg1.setArrivalCountry("CHINA");
        leg1.setArrivalTerminal("PORT-B94");
        leg1.setArrivalDate(startDate.plusDays(duration - 1));
        leg1.setTransshipmentIndicator(true);
        leg1.setTransitDuration(duration);
        legs.add(leg1);

        duration = SCHEdULE_4.leg2;
        TransportLeg leg2 = new TransportLeg();
        leg2.setSequence(2);
        leg2.setServiceName("ISL-82015876");
        leg2.setTransportName("Vessel - 08B0D94");
        leg2.setConveyanceNumber("204S");
        leg2.setTransportID("9161211");
        leg2.setDepartureUnloc(leg1.getArrivalUnloc());
        leg2.setDepartureCityName(leg1.getArrivalCityName());
        leg2.setDepartureCountry(leg1.getArrivalCountry());
        leg2.setDepartureSubdivision(leg1.getArrivalSubdivision());
        leg2.setDepartureTerminal(leg1.getArrivalTerminal());
        leg2.setDepartureDate(leg1.getArrivalDate());
        leg2.setArrivalUnloc("CNWUH");
        leg2.setArrivalCityName("WUHAN");
        leg2.setArrivalSubdivision("HUBEI");
        leg2.setArrivalCountry("CHINA");
        leg2.setArrivalTerminal("PORT-FB7");
        leg2.setArrivalDate(leg1.getDepartureDate().plusDays(duration - 1));
        leg2.setTransitDuration(duration);
        legs.add(leg2);

        duration = SCHEdULE_4.leg3;
        TransportLeg leg3 = new TransportLeg();
        leg3.setSequence(3);
        leg3.setServiceName("ISL-917283");
        leg3.setTransportName("Vessel - KADSAKH");
        leg3.setConveyanceNumber("204S");
        leg3.setTransportID("9901237");
        leg3.setDepartureUnloc(leg2.getArrivalUnloc());
        leg3.setDepartureCityName(leg2.getArrivalCityName());
        leg3.setDepartureCountry(leg2.getArrivalCountry());
        leg3.setDepartureSubdivision(leg2.getArrivalSubdivision());
        leg3.setDepartureTerminal(leg2.getArrivalTerminal());
        leg3.setDepartureDate(leg2.getArrivalDate());
        leg3.setArrivalUnloc(destination.getUnLocode());
        leg3.setArrivalCityName(destination.getLocationName());
        leg3.setArrivalSubdivision(destination.getSubdivisionName());
        leg3.setArrivalCountry(destination.getCountryName());
        leg3.setArrivalTerminal("PORT-D3B");
        leg3.setArrivalDate(endDate);
        leg3.setTransitDuration(duration);
        legs.add(leg3);

        sched.setLegs(legs);
        return sched;
    }

    private Schedule getScheduleFive(Geography origin, Geography destination, ZonedDateTime startDate, ZonedDateTime endDate) {
        Schedule sched = new Schedule();
        sched.setScac("CA20");
        sched.setCarrierName("Imperial Shipping Lines Inc.");
        sched.setServiceName("ISL-33ACB");
        sched.setVesselName("Vessel - 60EF93D");
        sched.setVoyageNumber("655E");
        sched.setImoNumber("9264334");
        sched.setOriginUnloc(origin.getUnLocode());
        sched.setOriginCityName(origin.getLocationName());
        sched.setOriginSubdivision(origin.getSubdivisionName());
        sched.setOriginCountry(origin.getCountryName());
        sched.setOriginTerminal("PORT-578");

        sched.setDestinationUnloc(destination.getUnLocode());
        sched.setDestinationCityName(destination.getLocationName());
        sched.setDestinationSubdivision(destination.getSubdivisionName());
        sched.setDestinationCountry(destination.getCountryName());
        sched.setDestinationTerminal("PORT-C97");

        int duration = SCHEdULE_5.total;
        if (startDate == null) {
            startDate = endDate.minusDays(duration - 1);
        } else if (endDate == null) {
            endDate = startDate.plusDays(duration - 1);
        }

        sched.setOriginDepartureDate(startDate);
        sched.setDestinationArrivalDate(endDate);
        sched.setTerminalCutoff(startDate.minusDays(4));
        sched.setBkCutoff(startDate.minusDays(12));
        sched.setSiCutoff(startDate.minusDays(4));
        sched.setHazBkCutoff(startDate.minusDays(13));
        sched.setVgmCutoff(startDate.minusDays(5));
        sched.setReeferCutoff(startDate.minusDays(3));
        sched.setTotalDuration(duration);
        sched.setScheduleType("direct");
        return sched;
    }

    public String getDefaultResult() {
        return result;
    }
}
