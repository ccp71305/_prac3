package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.MockUpBase;


/**
 * handles initialization of mock objects for ScheduleTranslator implementations
 *
 */
public class ScheduleTranslatorMockUp extends MockUpBase {

    private final String elasticPayloadHitJsonFilePath = "src/test/resources/elastic-payload-hit.json";
    
    public ScheduleTranslatorMockUp() {
    }

    public String getElasticPayloadHitJsonFilePath() {
        return elasticPayloadHitJsonFilePath;
    }

}
