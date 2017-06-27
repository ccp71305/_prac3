package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.MockUpBase;


/**
 * handles initialization of mock objects for ScheduleTranslator implementations
 *
 */
public class ScheduleTranslatorMockUp extends MockUpBase {

    private final String elasticPayloadHitJsonFilePath = "src/test/resources/elastic-payload-hit.json";
    private final String elasticPayloadBadDataFilePath = "src/test/resources/elastic-payload-bad-data.json";

    public ScheduleTranslatorMockUp() {
    }

    public String getElasticPayloadHitJsonFilePath() {
        return elasticPayloadHitJsonFilePath;
    }

    public String getSlasticPayloadBadDataFilePath() {
        return elasticPayloadBadDataFilePath;
    }
}
