package com.inttra.mercury.oceanschedules.config;

import lombok.Data;

/**
 * configuration class holding specific behavior for each api
 *
 */
@Data
public class ApiBehavior {

    private int maxScheduleQueryResultSize;
    private int restClientRetryCount;

}
