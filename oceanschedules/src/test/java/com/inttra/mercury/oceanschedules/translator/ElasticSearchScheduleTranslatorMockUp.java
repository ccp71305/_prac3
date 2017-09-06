package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.MockUpBase;

/**
 * handles initialization of mock objects for ScheduleTranslator implementations
 *
 */
public class ElasticSearchScheduleTranslatorMockUp extends MockUpBase {

    private final String elasticPayloadHitJsonFilePath = "src/test/resources/elastic-payload-hit.json";
    private final String elasticPayloadInvalidDatesFilePath = "src/test/resources/elastic-payload-invalid-dates.json";
    private final String elasticPayloadNullDatesFilePath = "src/test/resources/elastic-payload-null-dates.json";
    private final String elasticPayloadLeapYearFilePath = "src/test/resources/elastic-payload-leap-year.json";
    private final String elasticPayloadLongDateFilePath = "src/test/resources/elastic-payload-long-date-range.json";

    public String getElasticPayloadHitJsonFilePath() {
        return elasticPayloadHitJsonFilePath;
    }

    public String getElasticPayloadInvalidDatesFilePath() {
        return elasticPayloadInvalidDatesFilePath;
    }

    public String getElasticPayloadNullDatesFilePath() {
        return elasticPayloadNullDatesFilePath;
    }

    public String getElasticPayloadLeapYearFilePath() {
        return elasticPayloadLeapYearFilePath;
    }

    public String getElasticPayloadLongDateFilePath() {
        return elasticPayloadLongDateFilePath;
    }
}
