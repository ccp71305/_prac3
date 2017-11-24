package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslatorFunction;
import mockit.Mock;
import mockit.MockUp;

import java.net.URL;
import java.util.List;
import java.util.Map;

/**
 * handles initialization of mock objects for TranslatorService methods
 *
 */
public class TranslatorServiceMockUp extends MockUpBase {

    private final String elasticPayloadExampleJsonFilePath =
            "elastic-payload-sample.json";

    public void initializeTranslateCarrierSchedulesSuccessMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            List<Schedule> translate(List<Map> scheduleDataHits) {
                return getDummyScheduleList();
            }
        };
        new MockUp<TranslatorService>() {
            @Mock
            List<Map> extractDefaultCarrierScheduleResultHits(Map scheduleData) {
                return getDummyElasticScheduleList();
            }
        };
    }

    public void initializeTranslateCarrierSchedulesNullApplyMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            List<Schedule> translate(List<Map> scheduleDataHits) {
                return null;
            }
        };
        new MockUp<TranslatorService>() {
            @Mock
            List<Map> extractDefaultCarrierScheduleResultHits(Map scheduleData) {
                return getDummyElasticScheduleList();
            }
        };
    }

    public void initializeTranslateCarrierSchedulesNullExtractMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            List<Schedule> translate(List<Map> scheduleDataHits) {
                return getDummyScheduleList();
            }
        };
        new MockUp<TranslatorService>() {
            @Mock
            List<Map> extractDefaultCarrierScheduleResultHits(Map scheduleData) {
                return null;
            }
        };
    }

    public void initializeTranslateCarrierSchedulesExceptionExtractMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            List<Schedule> translate(List<Map> scheduleDataHits) {
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.DATE_CONVERSION_EXCEPTION);
            }
        };
        new MockUp<TranslatorService>() {
            @Mock
            List<Map> extractDefaultCarrierScheduleResultHits(Map scheduleData) {
                return getDummyElasticScheduleList();
            }
        };
    }

    public String getElasticPayloadExampleJsonFilePath() {
        return getRelativePath(elasticPayloadExampleJsonFilePath);
    }

    private String getRelativePath(String fileName) {
        ClassLoader classLoader = getClass().getClassLoader();
        URL resource = classLoader.getResource(fileName);
        if (resource == null) {
            throw new RuntimeException(String.format("Can't find resource '%s' in directory '%s'", fileName, classLoader.getResource(".")));
        }
        return resource.getPath();
    }

}
