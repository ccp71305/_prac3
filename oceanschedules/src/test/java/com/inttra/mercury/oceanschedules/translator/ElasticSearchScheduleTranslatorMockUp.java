package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.MockUpBase;

import java.net.URL;

/**
 * handles initialization of mock objects for ScheduleTranslator implementations
 *
 */
public class ElasticSearchScheduleTranslatorMockUp extends MockUpBase {

    private final String elasticPayloadHitJsonFilePath = "elastic-payload-hit.json";
    private final String elasticPayloadInvalidDatesFilePath = "elastic-payload-invalid-dates.json";
    private final String elasticPayloadNullDatesFilePath = "elastic-payload-null-dates.json";
    private final String elasticPayloadLeapYearFilePath = "elastic-payload-leap-year.json";
    private final String elasticPayloadLongDateFilePath = "elastic-payload-long-date-range.json";

    public String getElasticPayloadHitJsonFilePath() {
        return getRelativePath(elasticPayloadHitJsonFilePath);
    }

    public String getElasticPayloadInvalidDatesFilePath() {
        return getRelativePath(elasticPayloadInvalidDatesFilePath);
    }

    public String getElasticPayloadNullDatesFilePath() {
        return getRelativePath(elasticPayloadNullDatesFilePath);
    }

    public String getElasticPayloadLeapYearFilePath() {
        return getRelativePath(elasticPayloadLeapYearFilePath);
    }

    public String getElasticPayloadLongDateFilePath() {
        return getRelativePath(elasticPayloadLongDateFilePath);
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
