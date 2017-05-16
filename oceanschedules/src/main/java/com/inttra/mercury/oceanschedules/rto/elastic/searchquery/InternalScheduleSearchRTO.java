package com.inttra.mercury.oceanschedules.rto.elastic.searchquery;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * restful contract object for holding json search query payload for inttra
 * schedules
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InternalScheduleSearchRTO {

    private int from;
    private int size;
    private ScheduleQuery query;
}
